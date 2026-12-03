"""Pydantic schemas"""
from pydantic import BaseModel, EmailStr
from typing import List, Optional
from datetime import datetime


class DocumentBase(BaseModel):
    filename: str
    file_type: str
    file_size: int
    title: Optional[str] = None
    category: Optional[str] = None
    document_type: Optional[str] = None
    version: Optional[str] = "v1"
    status: Optional[str] = "published"
    sensitivity: Optional[str] = "internal"
    effective_date: Optional[datetime] = None
    review_date: Optional[datetime] = None
    tags: Optional[List[str]] = []
    language: Optional[str] = "hi-en"


class DocumentCreate(DocumentBase):
    content: str


class DocumentResponse(DocumentBase):
    id: int
    content: str
    created_at: datetime
    updated_at: datetime

    class Config:
        orm_mode = True


class ChunkResponse(BaseModel):
    id: int
    document_id: int
    chunk_index: int
    content: str
    similarity: Optional[float] = None


class QueryRequest(BaseModel):
    query: str
    top_k: int = 5


class QueryResponse(BaseModel):
    query: str
    results: List[ChunkResponse]
    grounding_status: Optional[str] = None


class UserBase(BaseModel):
    email: EmailStr


class UserCreate(UserBase):
    password: str


class UserResponse(UserBase):
    id: int
    is_active: bool
    created_at: datetime

    class Config:
        orm_mode = True


class Token(BaseModel):
    access_token: str
    token_type: str


class ChatRequest(BaseModel):
    message: str
    thread_id: Optional[int] = None
    top_k: int = 5


class ChatResponse(BaseModel):
    response: str
    thread_id: int
    sources: List[str] = []


class ThreadCreate(BaseModel):
    title: str = "New Chat"


class ThreadResponse(BaseModel):
    id: int
    title: str
    user_id: int
    created_at: datetime
    updated_at: Optional[datetime] = None

    class Config:
        orm_mode = True


class MessageCreate(BaseModel):
    role: str
    content: str


class MessageResponse(BaseModel):
    id: int
    thread_id: int
    role: str
    content: str
    sources: Optional[List[str]] = None
    grounding_status: Optional[str] = None
    created_at: datetime

    class Config:
        orm_mode = True


class SourceCitation(BaseModel):
    document_id: int
    document_name: str
    chunk_id: int
    similarity: float
    snippet: str
    grounding_status: str
    retrieved_at: datetime
