"""Database models - Documents, Chunks, Users, Chat Threads, Chat Messages"""
from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, Index, Boolean, UniqueConstraint
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func

from .database import Base


class User(Base):
    """Registered application user."""
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String(255), unique=True, index=True, nullable=False)
    hashed_password = Column(String(255), nullable=False)
    is_active = Column(Boolean, default=True, nullable=False)
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    documents = relationship("Document", back_populates="owner", cascade="all, delete-orphan")
    document_chunks = relationship("DocumentChunk", back_populates="owner", cascade="all, delete-orphan")
    chat_threads = relationship("ChatThread", back_populates="user", cascade="all, delete-orphan")


class Document(Base):
    """Represents an uploaded document with ownership and metadata."""
    __tablename__ = "documents"

    id = Column(Integer, primary_key=True, index=True)
    owner_id = Column(Integer, ForeignKey("users.id", ondelete="CASCADE"), nullable=False, index=True)
    filename = Column(String(255), nullable=False)
    title = Column(String(255), nullable=True)
    category = Column(String(100), nullable=True)
    document_type = Column(String(100), nullable=True)
    content = Column(Text, nullable=False)
    file_type = Column(String(50), nullable=False)
    file_size = Column(Integer, nullable=False)
    content_hash = Column(String(64), nullable=True, index=True)
    version = Column(String(50), nullable=True, default="v1")
    status = Column(String(50), nullable=False, default="published")
    sensitivity = Column(String(50), nullable=False, default="internal")
    effective_date = Column(DateTime(timezone=True), nullable=True)
    review_date = Column(DateTime(timezone=True), nullable=True)
    tags_json = Column(Text, nullable=True)
    language = Column(String(10), nullable=True, default="hi-en")
    chunk_count = Column(Integer, nullable=False, default=0)
    indexed_at = Column(DateTime(timezone=True), nullable=True)
    processing_status = Column(String(50), nullable=False, default="pending")
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), server_default=func.now(), onupdate=func.now())

    owner = relationship("User", back_populates="documents")
    chunks = relationship("DocumentChunk", back_populates="document", cascade="all, delete-orphan")

    __table_args__ = (
        Index("ix_documents_owner_created", "owner_id", "created_at"),
        Index("ix_documents_owner_status", "owner_id", "status"),
        UniqueConstraint("owner_id", "content_hash", name="uq_owner_content_hash"),
    )


class DocumentChunk(Base):
    """Represents a text chunk of a document with its embedding."""
    __tablename__ = "document_chunks"

    id = Column(Integer, primary_key=True, index=True)
    document_id = Column(Integer, ForeignKey("documents.id", ondelete="CASCADE"), nullable=False, index=True)
    owner_id = Column(Integer, ForeignKey("users.id", ondelete="CASCADE"), nullable=False, index=True)
    chunk_index = Column(Integer, nullable=False)
    content = Column(Text, nullable=False)
    embedding_json = Column(Text, nullable=True)
    embedding_model = Column(String(100), nullable=True)
    chunk_hash = Column(String(64), nullable=True, index=True)
    page_number = Column(Integer, nullable=True)
    section_path = Column(String(255), nullable=True)
    language = Column(String(10), nullable=True, default="hi-en")
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    document = relationship("Document", back_populates="chunks")
    owner = relationship("User", back_populates="document_chunks")

    __table_args__ = (
        Index("ix_chunks_owner_document", "owner_id", "document_id"),
    )


class ChatThread(Base):
    """Represents a chat thread for a user."""
    __tablename__ = "chat_threads"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id", ondelete="CASCADE"), nullable=False, index=True)
    title = Column(String(255), nullable=False, default="New Chat")
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), server_default=func.now(), onupdate=func.now())

    user = relationship("User", back_populates="chat_threads")
    messages = relationship("ChatMessage", back_populates="thread", cascade="all, delete-orphan")

    __table_args__ = (
        Index("ix_chat_threads_user_updated", "user_id", "updated_at"),
    )


class ChatMessage(Base):
    """Represents a single message in a chat thread."""
    __tablename__ = "chat_messages"

    id = Column(Integer, primary_key=True, index=True)
    thread_id = Column(Integer, ForeignKey("chat_threads.id", ondelete="CASCADE"), nullable=False, index=True)
    user_id = Column(Integer, ForeignKey("users.id", ondelete="CASCADE"), nullable=False, index=True)
    role = Column(String(50), nullable=False)
    content = Column(Text, nullable=False)
    sources_json = Column(Text, nullable=True)
    grounding_status = Column(String(50), nullable=True)
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    thread = relationship("ChatThread", back_populates="messages")
    user = relationship("User")

    __table_args__ = (
        Index("ix_chat_messages_thread_created", "thread_id", "created_at"),
    )
