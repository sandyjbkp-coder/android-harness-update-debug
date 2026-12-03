# Knowledge Base App

Local-first RAG (Retrieval-Augmented Generation) knowledge base with FastAPI backend, SQLite/PostgreSQL storage, and local embeddings.

## Architecture

```
knowledge-base-app/
├── backend/              # FastAPI backend
│   ├── app/
│   │   ├── __init__.py
│   │   ├── main.py               # FastAPI app entry point
│   │   ├── database.py           # SQLAlchemy engine & session
│   │   ├── models.py             # DB models (Document, DocumentChunk, User)
│   │   ├── schemas.py            # Pydantic request/response schemas
│   │   ├── services/
│   │   │   └── document_processor.py  # Chunking + TF-IDF embeddings
│   │   └── routers/
│   │       ├── __init__.py
│   │       ├── auth.py           # /auth (register, login, me)
│   │       ├── documents.py      # /documents (upload, list, get, delete)
│   │       ├── query.py          # /query (semantic search)
│   │       ├── chat.py           # /chat (RAG with citations)
│   │       └── threads.py        # /threads (chat threads + messages)
│   ├── alembic/                  # Database migrations
│   ├── alembic.ini               # Alembic config
│   ├── .env                      # Local secrets (gitignored)
│   ├── .env.example              # Template for .env
│   ├── knowledge_files/          # Local file uploads
│   └── requirements.txt          # Python dependencies
├── android/              # Kotlin + Jetpack Compose UI (placeholder)
├── docker-compose.yml    # PostgreSQL 16 + pgvector (Docker host only)
└── README.md
```

## Environment Diagnostic

This project was developed on **Android 15** (aarch64) inside AndroidHarness.

| Component | Status | Notes |
|-----------|--------|-------|
| OS | Android 15 | Linux 6.6.127, aarch64 |
| RAM | 7.2 Gi total | ~118 Mi free (tight for ML models) |
| Disk | 105 Gi | 34 Gi available |
| Python | 3.14.10 | Too new for prebuilt ML wheels |
| Node.js | 26.13.1 | Installed |
| Java | 17 | Binary present, linking issues |
| Docker | ❌ Cannot run | No daemon, `noexec` mount on Android |
| Port 5432 | Free | Available |
| Port 8000 | Free | Available |

**Important:** Docker and Docker Compose are installed as CLI tools but **cannot execute** on Android (no Docker daemon, `noexec` mount). The project uses **SQLite with local TF-IDF embeddings** as a zero-dependency fallback. When you have a Docker-capable host, switch to PostgreSQL + pgvector.

## Quick Start

### 1. Install Python dependencies

```bash
cd knowledge-base-app/backend
pip install -r requirements.txt
```

### 2. Configure environment

```bash
cp .env.example .env
# Edit .env with your settings (DATABASE_URL, JWT_SECRET, etc.)
```

### 3. Run database migrations

```bash
python3 -m alembic upgrade head
```

### 4. Start the server

```bash
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

Server runs at `http://localhost:8000`.

### 5. Test the API

```bash
# Health check
curl http://localhost:8000/health

# Register a user
curl -X POST http://localhost:8000/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'

# Login
TOKEN=$(curl -s -X POST http://localhost:8000/auth/token \
  -d "username=user@example.com&password=password123" \
  -H "Content-Type: application/x-www-form-urlencoded" | python3 -c "import sys,json;print(json.load(sys.stdin)['access_token'])")

# Upload a document
echo "Your knowledge content here" > test.txt
curl -X POST http://localhost:8000/documents/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@test.txt"

# Ask a RAG question
curl -X POST http://localhost:8000/chat/ \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"message":"Your question here","top_k":5}'
```

## API Endpoints

### Authentication (`/auth`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/auth/register` | Register new user | No |
| POST | `/auth/token` | Login (OAuth2 password flow) | No |
| GET | `/auth/me` | Get current user | Yes |

### Documents (`/documents`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/documents/upload` | Upload & process document | Yes |
| GET | `/documents/` | List all documents | Yes |
| GET | `/documents/{id}` | Get document by ID | Yes |
| DELETE | `/documents/{id}` | Delete document | Yes |

### Semantic Search (`/query`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/query/` | Semantic similarity search | Yes |

### RAG Chat (`/chat`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/chat/` | RAG chat with citations | Yes |

Response: `"verified source available nahi"` when no relevant context found.

### Threads (`/threads`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/threads/` | Create new chat thread | Yes |
| GET | `/threads/` | List user's threads | Yes |
| GET | `/threads/{id}` | Get thread by ID | Yes |
| DELETE | `/threads/{id}` | Delete thread | Yes |
| POST | `/threads/{id}/messages` | Add message to thread | Yes |
| GET | `/threads/{id}/messages` | List thread messages | Yes |

### Health (`/health`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/health` | Health check | No |

### Root

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | API info |

## RAG Behavior

- **With verified sources**: Returns answer with source citations from uploaded documents.
- **Without verified sources**: Returns `"verified source available nahi"` (Hindi for "verified source not available") with empty sources list.
- Similarity threshold is configurable via `SIMILARITY_THRESHOLD` in `.env` (default: `0.3`).

## Database Migrations

Alembic is configured for database migrations:

```bash
# Create a new migration
python3 -m alembic revision --autogenerate -m "description"

# Apply migrations
python3 -m alembic upgrade head

# Rollback
python3 -m alembic downgrade -1

# Check current revision
python3 -m alembic current
```

## Docker (for non-Android hosts)

On a Docker-capable machine (Linux x86_64, macOS, Windows):

```bash
# Start PostgreSQL 16 + pgvector
docker compose up -d

# Update .env to use PostgreSQL:
# DATABASE_URL=postgresql+psycopg://app_user:local_dev_password@localhost:5432/knowledge_base

# Run migrations against PostgreSQL
python3 -m alembic upgrade head

# Start the API
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```

## Error Handling

- All API endpoints return standard HTTP status codes.
- 400: Bad request (e.g., duplicate email)
- 401: Unauthorized (invalid/missing token)
- 404: Resource not found
- 422: Validation error
- 500: Server error (with detail message)
- RAG returns `"verified source available nahi"` when no relevant document chunks are found.

## Security Notes

- `.env` contains secrets and should **never** be committed to version control.
- JWT_SECRET must be changed in production.
- Passwords are hashed with PBKDF2-HMAC-SHA256 (100,000 iterations).
- File uploads are stored locally in `knowledge_files/`.

## Android UI (Planned)

The `android/` directory is reserved for a Kotlin + Jetpack Compose mobile app with:
- Document upload
- Document list
- RAG chat with citations
- Authentication screens

## License

MIT
