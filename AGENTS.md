AGENTS.md — Knowledge Base RAG Project
This document is the permanent project instruction file for the AndroidHarness Knowledge Base RAG system. Any AI coding agent working on this project MUST read this file first before making any changes.
1. PROJECT OVERVIEW
Purpose and Capabilities
The Knowledge Base RAG system is a FastAPI-based backend that provides Retrieval-Augmented Generation (RAG) over uploaded knowledge documents. It uses local TF-IDF embeddings (zero external ML dependencies) with cosine similarity ranking and content verification to ground answers in retrieved document chunks.
Core Capabilities
Authenticated document upload with duplicate-content detection
Read-only semantic retrieval via POST /query/
Stateful RAG chat via POST /chat/ with persistent thread/message storage
Owner-level document isolation (multi-tenant)
Negative-query fallback: returns "verified source available nahi" when no relevant source is found
SQLite database with Alembic migration support
Normal Chat and Retrieval Workflow
User authenticates via POST /auth/token (JWT Bearer token)
User sends message via POST /chat/ with optional thread_id
Backend fetches all chunks owned by current_user.id
TF-IDF embedder is fitted on query + all user chunks
Cosine similarity computed between query and each chunk
Results filtered by MIN_SIMILARITY_THRESHOLD = 0.08
Content verification via _chunk_supports_query()
Answer built from verified supporting chunks
Sources cited with document name, chunk ID, similarity score, snippet
Message saved to thread with grounding status
Active FastAPI Backend vs. Standalone mba-rag/rag.js
Aspect
FastAPI Backend (/storage/emulated/0/Download/knowledge-base-app/backend/)
Standalone mba-rag/rag.js
Runtime
Python FastAPI + uvicorn on http://127.0.0.1:8000
Node.js / browser
Storage
SQLite (document_chunks with owner_id)
JSON files in mba-rag/kb/
Authentication
JWT Bearer via /auth/token
None
Owner Isolation
Enforced at router level
Not applicable
Persistent Threads
Yes (chat_threads, chat_messages tables)
No
Retrieval
TF-IDF cosine similarity + content verification
TF-IDF cosine similarity only
Endpoints
/query/, /chat/, /documents/, /auth/, /threads/
Local search only
Production Status
NOT PRODUCTION-READY (see Section 9)
Reference implementation
Do not confuse the two. The active production RAG pipeline is the FastAPI backend. The mba-rag/ directory is a reference/MBA dataset implementation.
2. PROJECT STRUCTURE
Project Root
/storage/emulated/0/Download/knowledge-base-app/
├── backend/                    # FastAPI RAG backend (active project)
├── knowledge/                  # Local knowledge documents (mba-rag)
├── knowledge_files/            # Uploaded document copies (legacy)
├── staging/                    # Archive staging directory
├── backend_backup_20261121_143729/
├── backend_backup_20261121_153601/
├── .gitignore
├── .test_env
├── .tmp_test_email.txt
├── .tmp_test_hash.txt
├── .tmp_test_pass.txt
├── docker-compose.yml
├── README.md
├── final_e2e.py
├── final_e2e_v2.py
├── final_e2e_v3.py
├── final_verification_report.md
├── kb_client.py
├── kb_e2e.py
├── kb_full_e2e.py
├── openapi_schema.json
├── register_response.json
├── run_mba_kb.py
├── simple_e2e.py
├── summary_report.md
├── test_e2e.py
├── test_refund.txt
├── token.txt
└── upload_jio_prospectus*.py
Backend Directory
/storage/emulated/0/Download/knowledge-base-app/backend/
├── AGENTS.md                    # This file (create if missing)
├── .env                         # REAL secrets — NEVER commit or share
├── .env.example                 # Template with placeholder values only
├── .gitignore
├── alembic.ini                  # Alembic migration configuration
├── knowledge_base.db            # LIVE SQLite database (do not modify manually)
├── knowledge_base_backup_20261121_154446.db  # Historical backup (pre-migration)
├── knowledge_base_backup_20261121_155102.db  # Historical backup (pre-migration)
├── backups/
│   ├── knowledge_base.db.backup_20261126_112229   # 55 docs / 172 chunks
│   └── knowledge_base.db.backup_20261126_120000   # 68 docs / 218 chunks
├── knowledge_files/             # Uploaded document copies (55+ markdown/text files)
├── local.properties             # Android SDK local properties
├── requirements.txt             # Python dependencies
├── token.json                   # JWT token store (do not share)
├── token.txt                    # Raw token (do not share)
├── uvicorn.log                  # Server logs
├── uvicorn_e2e.log
├── uvicorn_server.log
├── uvicorn_test.log
└── app/                         # FastAPI application source
    ├── __init__.py
    ├── main.py                  # FastAPI entry point, route registration
    ├── database.py              # SQLAlchemy engine, session, Base, get_db()
    ├── models.py                # User, Document, DocumentChunk, ChatThread, ChatMessage
    ├── schemas.py               # Pydantic request/response schemas
    ├── routers/
    │   ├── __init__.py
    │   ├── auth.py              # /auth/token, /auth/register, /auth/me
    │   ├── documents.py         # /documents/upload, list, get, delete
    │   ├── query.py             # /query/ — read-only RAG retrieval
    │   ├── chat.py              # /chat/ — stateful RAG chat with threads
    │   ├── query.py.bak         # Backup of query.py before tenant isolation fix
    │   └── threads.py           # /threads/ — thread CRUD operations
    ├── services/
    │   └── document_processor.py  # TF-IDF embedder, chunking, cosine similarity
    └── repositories/
        ├── __init__.py
        └── chat_repository.py   # ChatThreadRepository, ChatMessageRepository
Key Source Files and Their Responsibilities
File
Responsibility
app/main.py
FastAPI app creation, CORS middleware, router registration
app/database.py
SQLite engine, session factory, get_db() dependency
app/models.py
SQLAlchemy ORM models: User, Document, DocumentChunk, ChatThread, ChatMessage
app/schemas.py
Pydantic schemas for all request/response bodies
app/routers/auth.py
JWT authentication: login, register, get-current-user
app/routers/query.py
Read-only retrieval: /query/ endpoint, TF-IDF similarity, threshold filtering
app/routers/chat.py
Stateful chat: /chat/ endpoint, thread/message persistence, answer generation
app/routers/documents.py
Document CRUD: upload, list, get, delete, content hash dedup
app/routers/threads.py
Thread CRUD: create, list, get, delete threads and messages
app/services/document_processor.py
TF-IDF embedder, text chunking, cosine similarity, BM25-style IDF
app/repositories/chat_repository.py
Chat persistence layer with ownership enforcement
alembic/versions/
Database migration files (initial + owner_id migration)
Database Tables
Table
Purpose
Owner Enforcement
users
User accounts (email, hashed_password, is_active)
Primary key id
documents
Uploaded documents (owner_id, filename, content, content_hash)
owner_id → users.id
document_chunks
Document chunks (owner_id, document_id, chunk_index, content, embedding_json)
owner_id → users.id
chat_threads
Chat threads (user_id, title, created_at, updated_at)
user_id → users.id
chat_messages
Chat messages (thread_id, user_id, role, content, sources_json, grounding_status)
user_id → users.id
Foreign Keys
SQLite foreign keys are enabled via PRAGMA foreign_keys=ON in app/database.py. Foreign key relationships: documents.owner_id → users.id, document_chunks.owner_id → users.id, chat_threads.user_id → users.id, chat_messages.thread_id → chat_threads.id, chat_messages.user_id → users.id.
3. ENVIRONMENT SETUP
Python Environment
Python version: 3.14 (Android Linux environment)
Framework: FastAPI 0.x
Server: Uvicorn
ORM: SQLAlchemy
Authentication: python-jose (JWT), passlib-free PBKDF2-HMAC-SHA256
Embeddings: Pure Python TF-IDF (no sentence-transformers required)
PDF support: pypdf (optional, for PDF uploads)
DOCX support: python-docx (optional, for DOCX uploads)
Installation Instructions
Copy .env.example to .env and fill in values:
cp .env.example .env
Install Python dependencies:
pip install -r requirements.txt
Run the server:
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
Health check:
curl http://127.0.0.1:8000/health
Expected: {"status":"healthy"}
Configuration Requirements
Variable
Default
Required
Description
DATABASE_URL
sqlite:///./knowledge_base.db
No
SQLite path (local dev)
JWT_SECRET
None
YES
Change from default in production
ALGORITHM
HS256
No
JWT signing algorithm
ACCESS_TOKEN_EXPIRE_MINUTES
30
No
Token expiration
SIMILARITY_THRESHOLD
0.3
No
.env value (code uses 0.08)
TOP_K_RESULTS
5
No
Max results per query
UPLOAD_DIR
knowledge_files
No
Uploaded file storage directory
MAX_FILE_SIZE_MB
10
No
Max upload size
ALLOWED_EXTENSIONS
txt,pdf,docx,doc,md
No
Allowed file extensions
API_TITLE
Knowledge Base API
No

API_VERSION
0.1.0
No

.env.example Usage
Never commit .env to version control. The .env.example file contains placeholder values:
JWT_SECRET=[redacted]
SIMILARITY_THRESHOLD=0.3
TOP_K_RESULTS=5
Copy to .env and replace [redacted] with a strong random string:
JWT_SECRET=your-long-random-secret-key-here
Server Startup and Health-Check Commands
# Start server
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000

# Health check
curl -s http://127.0.0.1:8000/health

# Authenticate (login)
curl -X POST http://127.0.0.1:8000/auth/token \
  -d "username=kb_agent@test.com&password=<password>"

# Query KB (requires Bearer token)
curl -X POST http://127.0.0.1:8000/query/ \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"query":"PATTERN-001","top_k":5}'

# Chat (requires Bearer token)
curl -X POST http://127.0.0.1:8000/chat/ \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"message":"Explain PATTERN-001","top_k":5}'
Android-Specific Environment Considerations
Database path: ./knowledge_base.db relative to backend directory
Upload directory: ./knowledge_files/ relative to backend directory
Runs on Android via uvicorn on http://127.0.0.1:8000
SQLite check_same_thread=False is set for multi-threaded access
No PostgreSQL/pgvector in local dev (SQLite only)
External services (pypdf, python-docx) are optional for PDF/DOCX uploads
4. RAG ARCHITECTURE
Endpoints
Endpoint
Method
Auth
Purpose
/auth/token
POST
No
Login, returns JWT Bearer token
/auth/register
POST
No
User registration
/auth/me
GET
Yes
Current user info
/query/
POST
Yes
Read-only retrieval (no thread state)
/chat/
POST
Yes
Stateful chat with thread/message persistence
/documents/upload
POST
Yes
Document upload with content hash dedup
/documents/
GET
Yes
List user's documents
/documents/{id}
GET
Yes
Get specific document
/documents/{id}
DELETE
Yes
Delete document (owner only)
/threads/
POST
Yes
Create chat thread
/threads/
GET
Yes
List user's threads
/threads/{id}
GET
Yes
Get thread details
/threads/{id}
DELETE
Yes
Delete thread
/threads/{id}/messages
POST
Yes
Add message to thread
/threads/{id}/messages
GET
Yes
List thread messages
/health
GET
No
Health check
/chat/ vs /query/
Aspect
/query/
/chat/
Purpose
Read-only retrieval
Stateful conversation
Thread storage
No
Yes (chat_threads, chat_messages)
Message history
No
Yes, persisted per thread
Answer format
JSON with results + grounding_status
Text response + sources list
Use case
Tool invocation by agents
User-facing conversation
Document and Chunk Retrieval
Authenticated user ID obtained from JWT via get_current_user()
All DocumentChunk rows filtered by owner_id == current_user.id
Only chunks with non-empty content and valid embedding_json are considered
TF-IDF embedder is fitted per request on [query] + [all chunk contents]
Cosine similarity computed between query embedding and each chunk embedding
Results with similarity <= 0.0 are excluded
Results below MIN_SIMILARITY_THRESHOLD = 0.08 are excluded
Content verification via _chunk_supports_query() — chunk must contain query terms
Final results sorted by similarity descending, limited to top_k
BM25 Implementation
The TfIdfEmbedder class in app/services/document_processor.py implements BM25-style IDF:
IDF formula: log((N - df + 0.5) / (df + 0.5)) + 1 where N = doc count, df = document frequency
Tokenization: Lowercase + re.findall(r'\b\w+\b', text)
Embedding: TF-IDF weighted vector with dimension = vocabulary size
Fitting: Vocabulary and IDF statistics are rebuilt per request on the combined corpus
Query Tokenization and Content Verification
_query_terms() extracts meaningful terms, filtering stop words (explain, what, how, the, and, etc.)
_chunk_supports_query(chunk_content, query_terms) verifies that chunk content contains query terms
Chunks failing verification are excluded even if they pass similarity threshold
Topic-Aware Reranking
Currently implemented as similarity-descending sort after threshold filtering. No separate topic-aware reranking layer exists beyond content verification.
Multi-Chunk Snippet Extraction
Chat endpoint extracts snippets: chunk.content[:200] per source
Sources include: document_id, document_name, chunk_id, score, snippet, grounding_status, retrieved_at
Multiple chunks can be combined into a single answer
Grounding Statuses
Status
Meaning
When Returned
"grounded"
Answer supported by retrieved chunks
At least one chunk passes threshold + content verification
"partial"
Answer partially supported
Currently not used in code (reserved)
"no_relevant_source"
No relevant chunks found
Zero chunks pass threshold or verification
Exact fallback message: "verified source available nahi" (returned when grounding_status is "no_relevant_source" or empty results).
5. DATABASE
SQLite Database Location
/storage/emulated/0/Download/knowledge-base-app/backend/knowledge_base.db
Current Baseline Inventory (Verified)
Metric
Value
Global documents
68
Global chunks
218
Owner 13 documents
60
Owner 13 chunks
182
Owner 8 documents
3
Owner 8 chunks
12
Owner 10 documents
2
Owner 10 chunks
11
Owner 11 documents
1
Owner 11 chunks
1
Owner 12 documents
2
Owner 12 chunks
12
Missing DocIDs
1 (intentionally missing from sequence)
Backup Files
Backup File
SHA-256
Integrity
Documents
Chunks
backups/knowledge_base.db.backup_20261126_112229
b9ea3c28a93a7959c6cdf7136e4622bcea9a89941fb3a9bd2ca9bd3657a03b3c
ok
55
172
backups/knowledge_base.db.backup_20261126_120000
572085db833141b9aaaf8e28ce570fa7223b55e91e10178f6870971a7e658e71
ok
68
218
Backup and Restore Procedures
Create consistent backup (SQLite online backup API):
import sqlite3
source = sqlite3.connect('knowledge_base.db')
backup = sqlite3.connect('backups/knowledge_base.db.backup_timestamp.db')
source.backup(backup)
backup.close()
source.close()
Verify integrity:
sqlite3 knowledge_base.db "PRAGMA integrity_check;"
# Expected: ok
Verify counts:
sqlite3 knowledge_base.db "SELECT COUNT(*) FROM documents;"
sqlite3 knowledge_base.db "SELECT COUNT(*) FROM document_chunks;"
sqlite3 knowledge_base.db "SELECT owner_id, COUNT(*) FROM documents GROUP BY owner_id;"
Restore from backup: Copy backup file over knowledge_base.db (server must be stopped first).
Document Ownership
Every document has owner_id referencing users.id
Every chunk has owner_id referencing users.id
Cross-owner access is prevented at the router level via owner_id == current_user.id filter
Owner 13 (kb_agent@test.com) owns all Batch 1–2E documents (DocIDs 10–69)
Owners 8, 10, 11, 12 own pre-existing documents (DocIDs 2–9)
6. SECURITY RULES
JWT Authentication is Mandatory
All /query/, /chat/, /documents/, /threads/ endpoints require Authorization: Bearer <token>
Token obtained via POST /auth/token with email/password
Token expires after ACCESS_TOKEN_EXPIRE_MINUTES (default 30)
Invalid/expired tokens return 401 Unauthorized
Strict Owner-Level Document Isolation
/query/ filters DocumentChunk.owner_id == current_user.id
/chat/ filters DocumentChunk.owner_id == current_user.id
/documents/ filters Document.owner_id == current_user.id
/threads/ filters ChatThread.user_id == current_user.id
/threads/{id}/messages enforces thread ownership before allowing message access
Thread Ownership Verification
ChatThreadRepository.get_thread_by_id(thread_id, user_id) enforces both thread ID and user ID
ChatMessageRepository.get_messages_by_thread(thread_id, user_id) verifies thread ownership first
Cross-user thread access returns empty results or 404
Prohibited Actions
Prohibited Action
Reason
Bypassing authentication
Would expose all users' documents
Using client-supplied owner_id for authorization
Authorization must come from JWT
Modifying another user's document ownership
Violates tenant isolation
Including credentials/tokens in logs or archives
Security leak
Hardcoding owner IDs in code
Must use current_user.id
Credential Handling
Never include real .env files, JWT secrets, passwords, or tokens in archives
Never log tokens or passwords
Always use .env.example with placeholder values
token.json and token.txt in backend root contain real tokens — do not share
7. DEVELOPMENT RULES
Before Editing
Read AGENTS.md completely
Inspect the actual source code and database state
State the planned change before making major modifications
Create appropriate backups before any change
Change Principles
Rule
Description
Minimal targeted changes
Do not rewrite working components unnecessarily
Preserve API compatibility
Do not break existing request/response schemas
No unauthorized schema changes
Do not modify database schema without an approved migration plan
Preserve AndroidHarness components
Do not modify unrelated AndroidHarness model routing, RootManager, or local memory
No silent replacement
Never silently replace the active RAG implementation
No production deployment without validation
Project is NOT PRODUCTION-READY
Code Style
Python 3.14 compatible
Type hints where practical
Docstrings for all public functions
Error handling with HTTPException for API errors
Logging via Python logging module
8. TESTING REQUIREMENTS
Test Categories
Category
Description
Unit tests
Test individual functions (cosine_similarity, _tokenize, chunking)
API tests
Test /chat/ and /query/ endpoints with authenticated requests
Cross-owner isolation
Verify user A cannot access user B's documents
Invalid JWT/unauthorized thread
Verify 401 responses for bad/missing tokens
Retrieval relevance
Verify relevant chunks are returned for known queries
Grounding verification
Verify grounding status matches retrieved content
Negative-query fallback
Verify "verified source available nahi" for unknown topics
Multi-document synthesis
Verify answers combine multiple chunks correctly
Regression testing
Rerun all tests after any retrieval change
Required Test Queries
Test
Query
Expected Result
Positive
"PATTERN-001"
grounded, DocID 10
Positive
"Python"
grounded, DocID 20
Positive
"P vs NP"
grounded, DocID 35
Positive
"relational model normalization 1NF to 5NF"
grounded, DocID 63
Positive
"SQL window functions with examples"
grounded, DocIDs 65, 66, 62
Positive
"vector database ANN indexing"
grounded, DocIDs 69, 63
Negative
"unicorn rainbow magic pizza"
no_relevant_source, 0 results
Cross-owner
Owner 13 queries Owner 8 Jio doc
no_relevant_source, 0 results
Cross-owner
Owner 8 queries Owner 13 Python doc
no_relevant_source, 0 results
Test Execution
No formal test runner is configured (no pytest.ini or setup.py)
Tests are run manually via curl or custom Python scripts
All tests must be non-destructive (no document deletion/modification)
9. KNOWN ISSUES — PHASE 7.12.3
The following issues are documented as unresolved:
Issue
Description
Impact
BM25 vocabulary rebuilt per request
TF-IDF embedder fits vocabulary on every query + all chunks, changing vector space per request
Inconsistent similarity scores across requests
Reranking weight favors similarity
Results sorted by similarity only; no separate topic-aware reranking layer
May surface less topically relevant results
B-tree and Index Only Scan retrieval-quality problems
SQLite B-tree index usage may affect retrieval quality for certain query patterns
Suboptimal chunk selection for some queries
Threshold calibration lacks independent validation dataset
MIN_SIMILARITY_THRESHOLD = 0.08 chosen empirically from limited tests
Threshold may be too strict or too lenient for new domains
Section-aware chunking remains improvement opportunity
Current chunking splits by word count (500 words, 50 overlap) without section awareness
May split related content across chunks
Production Readiness Status
NOT PRODUCTION-READY. Do not deploy to production until:
All blocking issues above are fixed
Independent retrieval evaluation dataset is built
Full regression and tenant-isolation tests pass
Production-readiness approval is obtained
10. NEXT DEVELOPMENT ROADMAP — PHASE 7.12.4
Planned Work (Do Not Implement While Creating AGENTS.md)
Stabilize BM25 vocabulary and corpus statistics (persist embedder across requests)
Improve topic-aware reranking (add topic similarity layer beyond cosine similarity)
Build an independent retrieval evaluation dataset
Improve Index Only Scan and B-tree retrieval quality
Run full regression and tenant-isolation tests
Obtain production-readiness approval before deployment
11. BACKUP AND RELEASE MANAGEMENT
Archive Policy
Preserve the Phase 7.12.3 archive: /storage/emulated/0/Download/KnowledgeBase_RAG_Full_Setup_Phase_7.12.3.tar.gz
Record its SHA-256: 1fbca754da4dc5e07a4caa10a0a31f3ff3456f9b7cc2d35f35f2f8dd4e87b736
Create new versioned archives for future accepted phases
Verify archive extraction and checksums after creation
Never overwrite recovery backups without approval
Release Readiness
Current phase: Phase 7.11 CLOSED (PASS)
Next phase: Phase 7.12.4 (roadmap above)
Production deployment: NOT AUTHORIZED until issues in Section 9 are resolved
12. AGENT EXECUTION PROTOCOL
Every coding agent working on this project MUST:
Read AGENTS.md before starting work
Inspect actual source and runtime state — do not rely on memory or previous conversation
State planned changes before major modifications
Create appropriate backups before any database or code change
Make only approved changes — targeted and minimal
Run relevant tests — query, chat, cross-owner isolation, negative fallback
Report exact modified files and SHA-256 hashes
Report PASS / FAIL / BLOCKED honestly — do not overstate results
Update project memory, README, and CHANGELOG after changes
Never claim production-ready without evidence
Completion Condition
This AGENTS.md is detailed enough that a fresh AI coding agent can understand the project, follow its safety rules, and perform setup/maintenance/debugging without relying on previous conversation history.
File Location: /storage/emulated/0/Download/knowledge-base-app/backend/AGENTS.md
Project Status: NOT PRODUCTION-READY — Phase 7.11 CLOSED, Phase 7.12.4 planned
Live Database: 68 documents / 218 chunks / Owner 13: 60 docs / 182 chunks — integrity ok