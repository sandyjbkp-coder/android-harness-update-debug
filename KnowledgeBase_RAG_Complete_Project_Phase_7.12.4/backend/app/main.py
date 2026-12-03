"""FastAPI application entry point"""
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from app.database import engine, Base
from app.routers import documents, auth, query, chat, threads

# Create database tables (for development; use Alembic migrations in production)
Base.metadata.create_all(bind=engine)

app = FastAPI(title="Knowledge Base API", version="0.1.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(auth.router, prefix="/auth", tags=["auth"])
app.include_router(documents.router, prefix="/documents", tags=["documents"])
app.include_router(query.router, prefix="/query", tags=["query"])
app.include_router(chat.router, prefix="/chat", tags=["chat"])
app.include_router(threads.router, prefix="/threads", tags=["threads"])


@app.get("/")
async def root():
    return {"message": "Knowledge Base API is running"}


@app.get("/health")
async def health():
    return {"status": "healthy"}
