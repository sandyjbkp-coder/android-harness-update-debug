"""Chat thread routes - SQLAlchemy persisted"""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from pydantic import BaseModel
from typing import List, Optional
from datetime import datetime
from app import models
from app.database import get_db
from app.routers.auth import get_current_user
from app.repositories import ChatThreadRepository, ChatMessageRepository

router = APIRouter()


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


@router.post("/", response_model=ThreadResponse)
def create_thread(
    thread: ThreadCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    repo = ChatThreadRepository(db)
    new_thread = repo.create_thread(user_id=current_user.id, title=thread.title)
    return new_thread


@router.get("/", response_model=List[ThreadResponse])
def list_threads(
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    repo = ChatThreadRepository(db)
    threads = repo.list_threads_for_user(user_id=current_user.id)
    return threads


@router.get("/{thread_id}", response_model=ThreadResponse)
def get_thread(
    thread_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    repo = ChatThreadRepository(db)
    thread = repo.get_thread_by_id(thread_id=thread_id, user_id=current_user.id)
    if not thread:
        raise HTTPException(status_code=404, detail="Thread not found")
    return thread


@router.delete("/{thread_id}", status_code=204)
def delete_thread(
    thread_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    repo = ChatThreadRepository(db)
    deleted = repo.delete_thread(thread_id=thread_id, user_id=current_user.id)
    if not deleted:
        raise HTTPException(status_code=404, detail="Thread not found")
    return None


@router.post("/{thread_id}/messages", response_model=MessageResponse)
def add_message(
    thread_id: int,
    message: MessageCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    thread_repo = ChatThreadRepository(db)
    thread = thread_repo.get_thread_by_id(thread_id=thread_id, user_id=current_user.id)
    if not thread:
        raise HTTPException(status_code=404, detail="Thread not found")

    msg_repo = ChatMessageRepository(db)
    new_msg = msg_repo.create_message(
        thread_id=thread_id,
        user_id=current_user.id,
        role=message.role,
        content=message.content,
    )
    thread_repo.update_thread_timestamp(thread_id)
    return new_msg


@router.get("/{thread_id}/messages", response_model=List[MessageResponse])
def list_messages(
    thread_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user),
):
    thread_repo = ChatThreadRepository(db)
    thread = thread_repo.get_thread_by_id(thread_id=thread_id, user_id=current_user.id)
    if not thread:
        raise HTTPException(status_code=404, detail="Thread not found")

    msg_repo = ChatMessageRepository(db)
    messages = msg_repo.get_messages_by_thread(thread_id=thread_id, user_id=current_user.id)
    return messages
