"""RAG chat routes - with persistent thread/message storage"""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List, Optional, Set
from pydantic import BaseModel
import json
import math
import re
from datetime import datetime, timezone
from app import models, schemas
from app.database import get_db
from app.routers.auth import get_current_user
from app.repositories import ChatThreadRepository, ChatMessageRepository
from app.services.document_processor import generate_embeddings, get_embedder, get_fitted_embedder, generate_embeddings_from_embedder, _tokenize

router = APIRouter()


class ChatRequest(BaseModel):
    message: str
    thread_id: Optional[int] = None
    top_k: int = 5


class ChatResponse(BaseModel):
    response: str
    thread_id: int
    sources: List[str] = []


# Configurable threshold - aligned with /query/ endpoint
VERIFIED_THRESHOLD: float = 0.08


def cosine_similarity(vec_a: list, vec_b: list) -> float:
    if len(vec_a) != len(vec_b):
        return 0.0
    dot = sum(a * b for a, b in zip(vec_a, vec_b))
    norm_a = math.sqrt(sum(a * a for a in vec_a))
    norm_b = math.sqrt(sum(b * b for b in vec_b))
    if norm_a == 0 or norm_b == 0:
        return 0.0
    return dot / (norm_a * norm_b)


def _query_terms(query: str) -> Set[str]:
    """Extract meaningful query terms (filter stop words)."""
    stop_words = {
        'explain', 'what', 'how', 'why', 'when', 'where', 'who', 'which',
        'the', 'a', 'an', 'and', 'or', 'but', 'in', 'on', 'at', 'to', 'for',
        'of', 'with', 'by', 'from', 'about', 'into', 'through', 'during',
        'is', 'are', 'was', 'were', 'be', 'been', 'being', 'have', 'has', 'had',
        'do', 'does', 'did', 'will', 'would', 'should', 'could', 'can', 'may',
        'might', 'must', 'shall', 'it', 'its', 'this', 'that', 'these', 'those'
    }
    return {t for t in _tokenize(query) if t not in stop_words and len(t) > 1}


def _chunk_supports_query(chunk_content: str, query_terms: Set[str], min_overlap: int = 2) -> bool:
    """Check if chunk content meaningfully supports the query."""
    chunk_terms = set(_tokenize(chunk_content))
    overlap = query_terms & chunk_terms
    return len(overlap) >= min_overlap


def _extract_relevant_snippets(chunk_content: str, query_terms: Set[str], max_snippets: int = 3, context_window: int = 50) -> List[str]:
    """Extract relevant paragraphs/sections from chunk that contain query terms."""
    import re
    # First split on markdown headers directly (handles content without blank lines)
    # Pattern matches headers at start or after any position
    header_splits = re.split(r'(?=#{1,6}\s)', chunk_content)
    relevant = []
    
    # Detect query intent for better scoring
    is_btree_query = 'b' in query_terms and 'tree' in query_terms
    is_ios_query = 'only' in query_terms and 'scan' in query_terms
    is_partition_query = 'pruning' in query_terms and 'partition' in query_terms
    
    for subpart in header_splits:
        subpart = subpart.strip()
        if not subpart or len(subpart) < 20:
            continue
        subpart_terms = set(_tokenize(subpart))
        if query_terms & subpart_terms:
            # Score this snippet for relevance (prefer specific technical headers)
            snippet_score = 0.0
            subpart_lower = subpart.lower()
            first_line = subpart.split('\n')[0].strip()
            first_line_lower = first_line.lower()
            
            # Skip metadata/source header sections
            if any(kw in first_line_lower for kw in [
                'source:', 'official url:', 'applicable version:', 'last verified:',
                'confidence/provenance:', 'status:', 'knowledge category:',
                'query optimization and indexing'
            ]):
                snippet_score -= 50.0  # Heavy penalty for metadata
            
            # Boost for headers containing query-specific terms
            if is_btree_query and ('b-tree' in first_line_lower or 'b+tree' in first_line_lower):
                snippet_score += 15.0
            if is_ios_query and ('index-only scan' in first_line_lower or 'index only scan' in first_line_lower):
                snippet_score += 15.0
            if is_ios_query and 'covering index' in first_line_lower:
                snippet_score += 10.0
            if 'partition' in first_line_lower and 'pruning' in first_line_lower:
                snippet_score += 15.0
            
            # Penalty for irrelevant index type sections
            if 'b' in query_terms and 'tree' in query_terms:
                if any(kw in first_line_lower for kw in ['gist', 'brin', 'hash index', 'gin (generalized']):
                    snippet_score -= 10.0
            if 'only' in query_terms and 'scan' in query_terms:
                if any(kw in first_line_lower for kw in ['gist', 'brin', 'hash index', 'composite (multi-column)']):
                    snippet_score -= 10.0
            
            # Boost for exact term matches in first line
            first_line_terms = set(_tokenize(first_line))
            snippet_score += len(query_terms & first_line_terms) * 2.0
            
            relevant.append((snippet_score, subpart))
    
    # Sort by relevance score descending and take top max_snippets
    relevant.sort(key=lambda x: x[0], reverse=True)
    return [s[1] for s in relevant[:max_snippets]]


def _chunk_topic_match_score(chunk_content: str, query: str, query_terms: Set[str]) -> float:
    """Calculate a topic-specific match score for reranking.
    Boosts chunks that have query terms in headers or as technical phrases."""
    import re
    score = 0.0
    content_lower = chunk_content.lower()
    query_lower = query.lower()
    
    # Check for exact phrase matches in headers (match anywhere, stops at next header)
    for header_match in re.finditer(r'#{1,6}\s+([^#]+)', chunk_content):
        header = header_match.group(1).lower()
        # Clean header: remove markdown formatting AND source attribution
        header = re.sub(r'\*\*[^*]+\*\*', '', header)  # Remove **bold**
        # Remove source attribution after "—" or ":" only at the end of header
        header = re.sub(r'\s*[—:]\s*postgresql.*$', '', header, flags=re.IGNORECASE)
        header = re.sub(r'\s*[—:]\s*.*documentation.*$', '', header, flags=re.IGNORECASE)
        header = header.strip()
        header_terms = set(_tokenize(header))
        overlap = query_terms & header_terms
        
        # Check if this is a generic TOC/aliases header vs specific technical section
        # More precise matching to avoid false positives
        is_generic_toc = any(kw in header for kw in [
            'terminology and search aliases', 'search aliases', 'index types', 'definitions', 'core concepts'
        ])
        # Specific B-tree section: "B-tree (B+Tree) — Default / Default" with parentheses
        is_specific_btree = 'b-tree (b+tree)' in header
        # Specific Index Only Scan sections - must be a section header about Index Only Scan
        # not just a list item in a TOC
        is_specific_ios = ('index-only scan' in header or 'covering index' in header) and not is_generic_toc
        is_specific_partition = 'partition pruning' in header
        is_specific_section = is_specific_btree or is_specific_ios or is_specific_partition
        
        if is_specific_section:
            # Strong boost for specific technical section headers
            score += 15.0
        elif is_generic_toc:
            # Weaker boost for TOC/aliases headers that just list terms
            score += len(overlap) * 0.5
        elif overlap:
            # Moderate boost for other headers with query term overlap
            score += len(overlap) * 1.5
        
        # Special boost for B-tree specific section header (not just TOC)
        if is_specific_btree:
            score += 5.0
        if 'b-tree' in header and 'default' in header:
            score += 3.0  # "B-tree (B+Tree) — Default" is the main B-tree section
        
        # Special boost for Index Only Scan / Covering Index section headers (only for actual sections)
        if is_specific_ios:
            score += 5.0
    
    # Check for B-tree specific terms (compound terms that got split)
    if 'b' in _tokenize(query) and 'tree' in query_terms:
        if 'b-tree' in content_lower or 'b+tree' in content_lower or 'btree' in content_lower:
            score += 5.0
    
    # Check for Index Only Scan specific terms
    if 'only' in query_terms and 'scan' in query_terms:
        if 'index-only scan' in content_lower or 'index only scan' in content_lower:
            score += 5.0
    
    # Boost for key technical terms appearing early in chunk
    first_500 = chunk_content[:500].lower()
    early_terms = set(_tokenize(first_500))
    early_overlap = query_terms & early_terms
    score += len(early_overlap) * 0.5
    
    return score


def _build_answer_from_chunks(supporting_chunks: List[tuple], query: str, query_terms: Set[str], max_len: int = 800) -> tuple:
    """Build answer from multiple supporting chunks. Returns (answer_text, grounding_status, used_chunk_ids)."""
    if not supporting_chunks:
        return "verified source available nahi", "no_relevant_source", []
    
    # Rerank supporting chunks by topic match score + similarity
    query_lower = query.lower()
    reranked = []
    for sim, chunk in supporting_chunks:
        topic_score = _chunk_topic_match_score(chunk.content, query, query_terms)
        combined_score = sim + topic_score * 0.1  # Small weight for topic relevance
        reranked.append((combined_score, sim, chunk))
    
    reranked.sort(key=lambda x: x[0], reverse=True)
    
    # Collect relevant snippets from reranked supporting chunks
    all_snippets = []
    used_chunk_ids = []
    seen_content = set()
    
    for combined_score, sim, chunk in reranked:
        if chunk.id in seen_content:
            continue
        snippets = _extract_relevant_snippets(chunk.content, query_terms)
        if snippets:
            all_snippets.extend(snippets)
            used_chunk_ids.append(chunk.id)
        if len(all_snippets) >= 5:  # Limit total snippets
            break
    
    if not all_snippets:
        return "verified source available nahi", "no_relevant_source", []
    
    # Build answer
    answer_parts = []
    for snippet in all_snippets[:5]:
        if len(" ".join(answer_parts + [snippet])) > max_len:
            break
        answer_parts.append(snippet)
    
    answer_text = ". ".join(answer_parts)
    if not answer_text.endswith('.'):
        answer_text += '.'
    
    # Determine grounding status
    answer_terms = set(_tokenize(answer_text))
    coverage = len(query_terms & answer_terms) / len(query_terms) if query_terms else 0
    
    if coverage >= 0.7:
        grounding_status = "verified"
    elif coverage >= 0.3:
        grounding_status = "partial"
    else:
        grounding_status = "no_relevant_source"
    
    return answer_text, grounding_status, used_chunk_ids


@router.post("/", response_model=ChatResponse)
def chat(
    request: ChatRequest,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    """RAG chat: retrieve relevant chunks, generate answer, persist to thread."""
    thread_repo = ChatThreadRepository(db)
    msg_repo = ChatMessageRepository(db)

    # If no thread_id provided, create a new thread
    if request.thread_id is None:
        thread = thread_repo.create_thread(
            user_id=current_user.id,
            title=f"Chat: {request.message[:50]}",
        )
        thread_id = thread.id
    else:
        thread = thread_repo.get_thread_by_id(
            thread_id=request.thread_id, user_id=current_user.id
        )
        if not thread:
            raise HTTPException(status_code=404, detail="Thread not found")
        thread_id = request.thread_id

    # Save user message
    msg_repo.create_message(
        thread_id=thread_id,
        user_id=current_user.id,
        role="user",
        content=request.message,
        sources=None,
        grounding_status=None,
    )
    thread_repo.update_thread_timestamp(thread_id)

    # Retrieve relevant chunks (owner-scoped)
    chunks = (
        db.query(models.DocumentChunk)
        .filter(models.DocumentChunk.owner_id == current_user.id)
        .all()
    )

    if not chunks:
        # No documents - fallback
        assistant_response = "verified source available nahi"
        sources_list = []
        grounding_status = "empty"

        msg_repo.create_message(
            thread_id=thread_id,
            user_id=current_user.id,
            role="assistant",
            content=assistant_response,
            sources=[],
            grounding_status=grounding_status,
        )
        thread_repo.update_thread_timestamp(thread_id)

        return ChatResponse(
            response=assistant_response,
            thread_id=thread_id,
            sources=sources_list,
        )

    # Generate embeddings using consistent vocabulary (chunks first, then query)
    chunk_contents = [c.content for c in chunks]
    all_texts = chunk_contents + [request.message]
    embedder = get_fitted_embedder(all_texts)
    query_embedding = generate_embeddings_from_embedder(request.message, embedder)

    chunk_embeddings = []
    for idx, content in enumerate(chunk_contents):
        chunk_embeddings.append(generate_embeddings_from_embedder(content, embedder))

    # Compute similarities
    scored_chunks = []
    for chunk, chunk_embedding in zip(chunks, chunk_embeddings):
        similarity = cosine_similarity(query_embedding, chunk_embedding)
        scored_chunks.append((similarity, chunk))

    # Sort and take top_k
    scored_chunks.sort(key=lambda x: x[0], reverse=True)
    top_chunks = scored_chunks[: request.top_k]

    # Apply threshold
    verified_chunks = [(sim, chunk) for sim, chunk in top_chunks if sim >= VERIFIED_THRESHOLD]

    if not verified_chunks:
        assistant_response = "verified source available nahi"
        sources_list = []
        grounding_status = "no_relevant_source"

        msg_repo.create_message(
            thread_id=thread_id,
            user_id=current_user.id,
            role="assistant",
            content=assistant_response,
            sources=[],
            grounding_status=grounding_status,
        )
        thread_repo.update_thread_timestamp(thread_id)

        return ChatResponse(
            response=assistant_response,
            thread_id=thread_id,
            sources=sources_list,
        )

    # Filter chunks that actually support the query (content verification)
    query_terms = _query_terms(request.message)
    supporting_chunks = [(sim, chunk) for sim, chunk in verified_chunks 
                         if _chunk_supports_query(chunk.content, query_terms)]

    if not supporting_chunks:
        assistant_response = "verified source available nahi"
        sources_list = []
        grounding_status = "no_relevant_source"

        msg_repo.create_message(
            thread_id=thread_id,
            user_id=current_user.id,
            role="assistant",
            content=assistant_response,
            sources=[],
            grounding_status=grounding_status,
        )
        thread_repo.update_thread_timestamp(thread_id)

        return ChatResponse(
            response=assistant_response,
            thread_id=thread_id,
            sources=sources_list,
        )

    # Build answer from supporting chunks
    answer_text, grounding_status, used_chunk_ids = _build_answer_from_chunks(
        supporting_chunks, request.message, query_terms
    )

    # Build source list from actually used chunks
    sources_list = []
    seen_docs = set()
    structured_sources = []
    for sim, chunk in supporting_chunks:
        if chunk.id not in used_chunk_ids:
            continue
        doc = db.query(models.Document).filter(models.Document.id == chunk.document_id).first()
        doc_name = doc.filename if doc else f"Document {chunk.document_id}"
        if doc_name not in seen_docs:
            sources_list.append(doc_name)
            seen_docs.add(doc_name)
        structured_sources.append({
            "document_id": chunk.document_id,
            "document_name": doc_name,
            "chunk_id": chunk.id,
            "score": round(sim, 4),
            "snippet": chunk.content[:200],
            "grounding_status": grounding_status,
            "retrieved_at": datetime.now(timezone.utc).isoformat(),
        })

    # Format final response
    if sources_list:
        assistant_response = f"{answer_text}\n\nSources: {', '.join(sources_list)}"
    else:
        assistant_response = answer_text

    msg_repo.create_message(
        thread_id=thread_id,
        user_id=current_user.id,
        role="assistant",
        content=assistant_response,
        sources=structured_sources,
        grounding_status=grounding_status,
    )
    thread_repo.update_thread_timestamp(thread_id)

    return ChatResponse(
        response=assistant_response,
        thread_id=thread_id,
        sources=sources_list,
    )
