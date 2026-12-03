"""Document routes"""
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form
from fastapi import status as http_status
from sqlalchemy.orm import Session
from typing import List, Optional
import os
import shutil
import json
import hashlib
from datetime import datetime
from app import schemas, models
from app.database import get_db
from app.routers.auth import get_current_user
from app.services.document_processor import chunk_text, generate_embeddings

router = APIRouter()

UPLOAD_DIR = "knowledge_files"
os.makedirs(UPLOAD_DIR, exist_ok=True)


@router.post("/upload", response_model=schemas.DocumentResponse, status_code=http_status.HTTP_201_CREATED)
async def upload_document(
    file: UploadFile = File(...),
    title: Optional[str] = Form(None),
    category: Optional[str] = Form(None),
    document_type: Optional[str] = Form(None),
    version: Optional[str] = Form("v1"),
    doc_status: Optional[str] = Form("published"),
    sensitivity: Optional[str] = Form("internal"),
    effective_date: Optional[str] = Form(None),
    review_date: Optional[str] = Form(None),
    tags: Optional[str] = Form(None),
    language: Optional[str] = Form("hi-en"),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    file_path = os.path.join(UPLOAD_DIR, file.filename)
    with open(file_path, "wb") as buffer:
        shutil.copyfileobj(file.file, buffer)

    # Compute SHA-256 content hash
    sha256_hash = hashlib.sha256()
    with open(file_path, "rb") as f:
        for chunk in iter(lambda: f.read(8192), b""):
            sha256_hash.update(chunk)
    content_hash = sha256_hash.hexdigest()

    # Check for duplicate content hash for this owner
    existing = (
        db.query(models.Document)
        .filter(models.Document.owner_id == current_user.id, models.Document.content_hash == content_hash)
        .first()
    )
    if existing:
        raise HTTPException(
            status_code=http_status.HTTP_409_CONFLICT,
            detail="Document with same content already uploaded",
        )

    # Extract text based on file type
    content = extract_text(file_path, file.filename)

    # Parse effective_date and review_date
    eff_date = None
    if effective_date:
        try:
            eff_date = datetime.strptime(effective_date, "%Y-%m-%d")
        except ValueError:
            raise HTTPException(status_code=400, detail="effective_date must be YYYY-MM-DD")

    rev_date = None
    if review_date:
        try:
            rev_date = datetime.strptime(review_date, "%Y-%m-%d")
        except ValueError:
            raise HTTPException(status_code=400, detail="review_date must be YYYY-MM-DD")

    # Parse tags
    tags_list = []
    if tags:
        tags_list = [t.strip() for t in tags.split(",") if t.strip()]

    db_document = models.Document(
        filename=file.filename,
        title=title,
        category=category,
        document_type=document_type,
        content=content,
        file_type=file.filename.rsplit(".", 1)[-1].lower() if "." in file.filename else "unknown",
        file_size=os.path.getsize(file_path),
        content_hash=content_hash,
        version=version,
        status=doc_status,
        sensitivity=sensitivity,
        effective_date=eff_date,
        review_date=rev_date,
        tags_json=json.dumps(tags_list),
        language=language,
        owner_id=current_user.id,
        processing_status="pending",
    )
    db.add(db_document)
    db.commit()
    db.refresh(db_document)

    # Chunk the document and generate embeddings
    chunks = chunk_text(content)
    if chunks:
        embeddings = generate_embeddings(chunks)
        for idx, (chunk_text_str, embedding) in enumerate(zip(chunks, embeddings)):
            db_chunk = models.DocumentChunk(
                document_id=db_document.id,
                owner_id=current_user.id,
                chunk_index=idx,
                content=chunk_text_str,
                embedding_json=json.dumps(embedding),
                language=language,
            )
            db.add(db_chunk)

        db_document.chunk_count = len(chunks)
        db_document.processing_status = "indexed"
        db_document.indexed_at = datetime.utcnow()
        db.commit()

    db.refresh(db_document)
    return db_document


@router.get("/", response_model=List[schemas.DocumentResponse])
def list_documents(
    skip: int = 0,
    limit: int = 100,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    return (
        db.query(models.Document)
        .filter(models.Document.owner_id == current_user.id)
        .offset(skip)
        .limit(limit)
        .all()
    )


@router.get("/{document_id}", response_model=schemas.DocumentResponse)
def get_document(
    document_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    document = (
        db.query(models.Document)
        .filter(
            models.Document.id == document_id,
            models.Document.owner_id == current_user.id,
        )
        .first()
    )
    if not document:
        raise HTTPException(status_code=404, detail="Document not found")
    return document


@router.delete("/{document_id}", status_code=http_status.HTTP_204_NO_CONTENT)
def delete_document(
    document_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    document = (
        db.query(models.Document)
        .filter(
            models.Document.id == document_id,
            models.Document.owner_id == current_user.id,
        )
        .first()
    )
    if not document:
        raise HTTPException(status_code=404, detail="Document not found")

    file_path = os.path.join(UPLOAD_DIR, document.filename)
    if os.path.exists(file_path):
        os.remove(file_path)

    db.delete(document)
    db.commit()
    return None


def extract_text(file_path: str, filename: str) -> str:
    """Extract text content from uploaded files"""
    ext = filename.rsplit(".", 1)[-1].lower() if "." in filename else ""

    if ext == "pdf":
        from pypdf import PdfReader
        reader = PdfReader(file_path)
        text = "\n".join(page.extract_text() or "" for page in reader.pages)
        return text

    if ext in ("docx", "doc"):
        from docx import Document as DocxDocument
        doc = DocxDocument(file_path)
        text = "\n".join(paragraph.text for paragraph in doc.paragraphs)
        return text

    if ext in ("txt", "md", "py", "js", "ts", "json", "yaml", "yml"):
        with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
            return f.read()

    # Fallback: try reading as text
    try:
        with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
            return f.read()
    except Exception:
        return ""
