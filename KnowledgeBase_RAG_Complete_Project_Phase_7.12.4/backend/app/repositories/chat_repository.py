"""Chat thread and message repository - SQLAlchemy-based persistence"""
import json
from datetime import datetime, timezone
from typing import List, Optional, Dict, Any
from sqlalchemy.orm import Session

from app import models


class ChatThreadRepository:
    """Repository for chat thread operations."""

    def __init__(self, db: Session):
        self.db = db

    def create_thread(self, user_id: int, title: str = "New Chat") -> models.ChatThread:
        """Create a new chat thread for a user."""
        thread = models.ChatThread(
            user_id=user_id,
            title=title,
            created_at=datetime.now(timezone.utc),
            updated_at=datetime.now(timezone.utc),
        )
        self.db.add(thread)
        self.db.commit()
        self.db.refresh(thread)
        return thread

    def get_thread_by_id(self, thread_id: int, user_id: int) -> Optional[models.ChatThread]:
        """Get a thread by ID, enforcing user ownership."""
        return (
            self.db.query(models.ChatThread)
            .filter(
                models.ChatThread.id == thread_id,
                models.ChatThread.user_id == user_id,
            )
            .first()
        )

    def list_threads_for_user(self, user_id: int) -> List[models.ChatThread]:
        """List all threads for a specific user."""
        return (
            self.db.query(models.ChatThread)
            .filter(models.ChatThread.user_id == user_id)
            .order_by(models.ChatThread.updated_at.desc())
            .all()
        )

    def delete_thread(self, thread_id: int, user_id: int) -> bool:
        """Delete a thread and its messages (cascade). Returns True if deleted."""
        thread = self.get_thread_by_id(thread_id, user_id)
        if not thread:
            return False
        self.db.delete(thread)
        self.db.commit()
        return True

    def update_thread_timestamp(self, thread_id: int) -> None:
        """Update the thread's updated_at timestamp."""
        thread = self.db.query(models.ChatThread).filter(models.ChatThread.id == thread_id).first()
        if thread:
            thread.updated_at = datetime.now(timezone.utc)
            self.db.commit()


class ChatMessageRepository:
    """Repository for chat message operations."""

    def __init__(self, db: Session):
        self.db = db

    def create_message(
        self,
        thread_id: int,
        user_id: int,
        role: str,
        content: str,
        sources: Optional[List[Dict[str, Any]]] = None,
        grounding_status: Optional[str] = None,
    ) -> models.ChatMessage:
        """Create a new message in a thread."""
        sources_json = json.dumps(sources) if sources else None
        message = models.ChatMessage(
            thread_id=thread_id,
            user_id=user_id,
            role=role,
            content=content,
            sources_json=sources_json,
            grounding_status=grounding_status,
            created_at=datetime.now(timezone.utc),
        )
        self.db.add(message)
        self.db.commit()
        self.db.refresh(message)
        return message

    def get_messages_by_thread(self, thread_id: int, user_id: int) -> List[models.ChatMessage]:
        """Get all messages for a thread, enforcing user ownership."""
        thread = (
            self.db.query(models.ChatThread)
            .filter(models.ChatThread.id == thread_id, models.ChatThread.user_id == user_id)
            .first()
        )
        if not thread:
            return []
        return (
            self.db.query(models.ChatMessage)
            .filter(models.ChatMessage.thread_id == thread_id)
            .order_by(models.ChatMessage.created_at.asc())
            .all()
        )

    def get_messages_count(self, thread_id: int) -> int:
        """Get message count for a thread."""
        return (
            self.db.query(models.ChatMessage)
            .filter(models.ChatMessage.thread_id == thread_id)
            .count()
        )
