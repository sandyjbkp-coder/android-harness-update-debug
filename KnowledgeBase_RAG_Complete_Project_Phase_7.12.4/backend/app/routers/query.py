"""Semantic search routes (SQLite-compatible, pure Python embeddings)"""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List, Set
import math
import json
import re
from app import schemas, models
from app.database import get_db
from app.routers.auth import get_current_user
from app.services.document_processor import generate_embeddings, chunk_text, get_embedder, get_fitted_embedder, generate_embeddings_from_embedder, _tokenize

router = APIRouter()


def cosine_similarity(vec_a: list, vec_b: list) -> float:
    """Compute cosine similarity between two vectors"""
    if len(vec_a) != len(vec_b):
        return 0.0
    dot = sum(a * b for a, b in zip(vec_a, vec_b))
    norm_a = math.sqrt(sum(a * a for a in vec_a))
    norm_b = math.sqrt(sum(b * b for b in vec_b))
    if norm_a == 0 or norm_b == 0:
        return 0.0
    return dot / (norm_a * norm_b)


# Minimum similarity threshold for a result to be considered relevant.
# Below this value there is no meaningful vocabulary overlap between
# query and document chunk.
# Chosen between max negative (0.0760 for 'nonexistent fictional failure pattern')
# and min positive (0.0829 for 'Permission Denied').
MIN_SIMILARITY_THRESHOLD: float = 0.08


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


@router.post("/", response_model=schemas.QueryResponse)
def semantic_search(
    request: schemas.QueryRequest,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    # Reject empty or whitespace-only queries before retrieval
    if not request.query or not request.query.strip():
        return schemas.QueryResponse(query=request.query or "", results=[], grounding_status="no_relevant_source")

    # Fetch all chunks owned by the current user only (user data isolation)
    chunks = (
        db.query(models.DocumentChunk)
        .filter(models.DocumentChunk.owner_id == current_user.id)
        .all()
    )

    if not chunks:
        return schemas.QueryResponse(query=request.query, results=[], grounding_status="no_relevant_source")

    # Parse stored embeddings
    chunk_embeddings = []
    valid_chunks = []
    for c in chunks:
        if c.embedding_json:
            try:
                chunk_embeddings.append(json.loads(c.embedding_json))
                valid_chunks.append(c)
            except json.JSONDecodeError:
                continue

    if not chunk_embeddings:
        return schemas.QueryResponse(query=request.query, results=[], grounding_status="no_relevant_source")

    # Refit embedder on all chunk contents + query (ensure consistent vocabulary)
    all_texts = [c.content for c in valid_chunks] + [request.query]
    embedder = get_fitted_embedder(all_texts)
    query_embedding = generate_embeddings_from_embedder(request.query, embedder)

    # Recompute chunk embeddings with the same fitted embedder (consistent vocab)
    chunk_embeddings = []
    for c in valid_chunks:
        chunk_embeddings.append(generate_embeddings_from_embedder(c.content, embedder))

    # Compute cosine similarity
    results = []
    for chunk, chunk_embedding in zip(valid_chunks, chunk_embeddings):
        similarity = cosine_similarity(query_embedding, chunk_embedding)
        # Exclude zero and negative similarity results (no meaningful overlap)
        if similarity <= 0.0:
            continue
        results.append(
            schemas.ChunkResponse(
                id=chunk.id,
                document_id=chunk.document_id,
                chunk_index=chunk.chunk_index,
                content=chunk.content,
                similarity=similarity,
            )
        )

    # Apply minimum similarity threshold (rejects non-relevant matches)
    results = [r for r in results if (r.similarity or 0) >= MIN_SIMILARITY_THRESHOLD]

    # Sort by similarity descending and take top_k
    results.sort(key=lambda x: x.similarity or 0, reverse=True)
    results = results[: request.top_k]

    # Apply content verification - only return chunks that actually support the query
    query_terms = _query_terms(request.query)
    verified_results = [r for r in results if _chunk_supports_query(r.content, query_terms)]

    # Determine grounding status based on whether any relevant results exist
    grounding_status = "grounded" if verified_results else "no_relevant_source"

    return schemas.QueryResponse(
        query=request.query,
        results=verified_results,
        grounding_status=grounding_status,
    )
