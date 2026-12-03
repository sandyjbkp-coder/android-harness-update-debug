# Vector Databases and RAG

**Source**: *Foundations of Vector Retrieval* (Facebook AI Research); pgvector Documentation; Pinecone Documentation; Weaviate Documentation; *Vector Search with OpenSearch*; *Building LLM Applications with Vector Databases* (Pinecone)  
**Official URL**: https://github.com/pgvector/pgvector, https://docs.pinecone.io/, https://weaviate.io/developers/weaviate  
**Applicable Version**: pgvector 0.7+, Pinecone Serverless, Weaviate 1.24+, Qdrant 1.8+, Milvus 2.4+  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- Vector Database — Vector DB, Vector Search Engine
- Embedding — Vector Embedding, Dense Vector, Dense Representation
- Similarity Search — Vector Search, Nearest Neighbor Search, ANN
- ANN — Approximate Nearest Neighbor
- HNSW — Hierarchical Navigable Small World
- IVF — Inverted File Index
- PQ — Product Quantization
- SQ — Scalar Quantization
- RAG — Retrieval-Augmented Generation
- Embedding Model — Embedding Model, Encoder, Bi-encoder
- Cross-encoder — Cross-encoder, Re-ranker
- Chunking — Text Chunking, Document Chunking
- Reranking — Re-ranking, Cross-encoder Reranking
- Hybrid Search — Hybrid Search, Sparse + Dense
- BM25 — BM25, Okapi BM25
- Hybrid Retrieval — Hybrid Retrieval, Sparse-Dense Fusion
- MMR — Maximal Marginal Relevance
- Reciprocal Rank Fusion — RRF

## Definitions and Core Concepts

### Vector Embeddings

**Vector embeddings** map discrete data (text, images, audio) to dense vectors in high-dimensional space (typically 384-4096 dimensions) where semantic similarity corresponds to geometric proximity.

**Key properties**:
- Semantic similarity ≈ Cosine similarity / Dot product / Euclidean distance
- Dense representation (vs sparse one-hot/BM25)
- Learned from data (contrastive learning, masked language modeling)

### Similarity Metrics

| Metric | Formula | Use Case |
|--------|---------|----------|
| **Cosine Similarity** | (A·B) / (||A|| ||B||) | Text similarity, normalized vectors |
| **Dot Product** | A·B | When vectors normalized (same as cosine) |
| **Euclidean (L2)** | \|A-B\|₂ | Absolute distance, magnitude matters |
| **Manhattan (L1)** | Σ\|aᵢ-bᵢ\| | Sparse vectors, taxicab geometry |
| **Inner Product** | A·B | When magnitude encodes relevance |

**Recommendation**: Normalize vectors → use dot product (fastest, equivalent to cosine).

---

## Vector Index Structures

### HNSW (Hierarchical Navigable Small World)

**Algorithm**: Multi-layer graph where each layer is a navigable small world graph. Upper layers sparse, lower layers dense.

```
Layer 2 (sparse):  o ----- o
                       |
Layer 1 (dense): o - o - o - o - o
                       |
Layer 0 (dense): o - o - o - o - o - o - o
```

**Parameters**:
- `M`: Max connections per node (typically 16-64)
- `efConstruction`: Build-time search width (higher = better recall, slower build)
- `efSearch`: Query-time search width (higher = better recall, slower query)

**Complexity**: O(log n) search, O(n log n) build

```sql
-- pgvector HNSW
CREATE INDEX ON documents USING hnsw (embedding vector_cosine_ops)
WITH (m = 16, ef_construction = 64);

-- Query with ef_search
SET hnsw.ef_search = 100;
SELECT * FROM documents ORDER BY embedding <=> $1 LIMIT 10;
```

### IVF (Inverted File)

**Algorithm**: Partition space into Voronoi cells (k-means centroids), search only relevant cells.

**Parameters**:
- `nlist`: Number of centroids (cells)
- `nprobe`: Cells to probe at query time

```sql
-- pgvector IVF
CREATE INDEX ON documents USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);

-- Query with nprobe
SET ivfflat.probes = 10;
SELECT * FROM documents ORDER BY embedding <=> $1 LIMIT 10;
```

**Trade-off**: Faster build, lower memory, but lower recall than HNSW for same speed.

### PQ (Product Quantization)

**Algorithm**: Split vector into m sub-vectors, quantize each to k centroids (codebook).

```
Vector (768-d) → [sub1: 32-d] [sub2: 32-d] ... [sub24: 32-d]
                    ↓                    ↓               ↓
               Codebook 1            Codebook 2       Codebook 24
               (256 centroids)       (256 centroids)  (256 centroids)
```

**Compression**: 32x (768 float32 → 24 bytes with 8-bit codes)
**Trade-off**: Compression vs recall loss

### HNSW + PQ (Hybrid)

Combines graph navigation with compressed vectors for memory efficiency.

---

## Vector Database Comparison

| Database | Index Types | Deployment | Scaling | Best For |
|----------|-------------|------------|---------|----------|
| **pgvector** (PostgreSQL) | HNSW, IVF | Extension | Vertical + Read Replicas | PostgreSQL apps, RAG |
| **Pinecone** | HNSW (managed) | Serverless | Automatic | Managed RAG, quick start |
| **Weaviate** | HNSW (native) | K8s, Cloud | Horizontal | Graph + Vector hybrid |
| **Qdrant** | HNSW | K8s, Binary, Cloud | Horizontal | High-perf RAG, filtering |
| **Milvus** | HNSW, IVF, PQ, DiskANN | K8s, Helm | Horizontal | Large-scale, multi-tenancy |
| **pgvector (pgvectorscale)** | HNSW, DiskANN | Extension | Horizontal (pgvectorscale) | Postgres-native scale |
| **Redis Vector** | HNSW (Redis 7.2+) | Redis Stack | Redis Cluster | Redis ecosystem |
| **Elasticsearch** | HNSW (kNN) | Elasticsearch | Horizontal | Search + Vector hybrid |
| **OpenSearch** | k-NN (HNSW, IVF) | OpenSearch | Horizontal | OpenSearch ecosystem |

---

## Embedding Models

### Model Selection

| Model | Dimensions | Max Tokens | Languages | Best For |
|-------|------------|------------|-----------|----------|
| **text-embedding-3-small** | 1536 | 8191 | 100+ | General purpose, cost-effective |
| **text-embedding-3-large** | 3072 | 8191 | 100+ | High accuracy |
| **text-embedding-ada-002** | 1536 | 8191 | 100+ | Legacy, compatible |
| **bge-large-en-v1.5** | 1024 | 512 | English | Open-source, strong |
| **bge-m3** | 1024 | 8192 | 100+ | Multilingual, dense+sparse |
| **e5-large-v2** | 1024 | 512 | 100+ | Strong retrieval |
| **gte-large** | 1024 | 512 | English | Strong general |
| **Instructor-XL** | 768 | 512 | English | Instruction-tuned |

### Embedding Generation

```python
# OpenAI
from openai import OpenAI
client = OpenAI()
response = client.embeddings.create(
    model="text-embedding-3-small",
    input="Your text here",
    encoding_format="float"
)
embedding = response.data[0].embedding

# Sentence Transformers (local)
from sentence_transformers import SentenceTransformer
model = SentenceTransformer('sentence-transformers/all-MiniLM-L6-v2')
embedding = model.encode("Your text here")

# Hugging Face Inference API
import requests
response = requests.post(
    "https://api-inference.huggingface.co/models/sentence-transformers/all-MiniLM-L6-v2",
    headers={"Authorization": f"Bearer {HF_TOKEN}"},
    json={"inputs": "Your text here"}
)
```

---

## RAG (Retrieval-Augmented Generation) Pipeline

### Basic RAG Pipeline

```
Query → Embedding → Vector Search → Context Retrieval → LLM Generation → Answer
```

```python
# Basic RAG Pipeline
class RAGPipeline:
    def __init__(self, embedder, vector_db, llm):
        self.embedder = embedder
        self.vector_db = vector_db
        self.llm = llm
    
    def query(self, question, top_k=5):
        # 1. Embed query
        query_emb = self.embedder.embed(question)
        
        # 2. Vector search
        results = self.vector_db.search(query_emb, top_k=5)
        
        # 3. Build context
        context = "\n\n".join([r.content for r in results])
        
        # 4. Generate answer
        prompt = f"""Answer based on context:
Context:
{context}

Question: {question}
Answer:"""
        
        return self.llm.generate(prompt)
```

### Advanced RAG Patterns

#### 1. Hybrid Search (Dense + Sparse)

```python
def hybrid_search(query, top_k=10, alpha=0.5):
    # Dense retrieval
    dense_results = vector_db.search(query_emb, top_k=20)
    
    # Sparse (BM25)
    sparse_results = bm25_search(query, top_k=20)
    
    # Reciprocal Rank Fusion
    fused = reciprocal_rank_fusion(dense_results, sparse_results, k=60)
    return fused[:10]
```

#### 2. Reranking with Cross-Encoder

```python
from sentence_transformers import CrossEncoder

reranker = CrossEncoder('cross-encoder/ms-marco-MiniLM-L-6-v2')

def rerank(query, candidates, top_k=5):
    pairs = [(query, doc.content) for doc in candidates]
    scores = reranker.predict(pairs)
    ranked = sorted(zip(candidates, scores), key=lambda x: x[1], reverse=True)
    return [doc for doc, _ in ranked[:top_k]]
```

#### 3. Multi-Query / Query Expansion

```python
def multi_query_rag(question, n_queries=3):
    # Generate diverse queries
    sub_queries = generate_sub_queries(question, n=3)
    
    all_results = []
    for q in [question] + sub_queries:
        results = vector_db.search(embedder.embed(q), top_k=5)
        all_results.extend(results)
    
    # Deduplicate by doc_id
    seen = set()
    unique = []
    for r in all_results:
        if r.doc_id not in seen:
            seen.add(r.doc_id)
            unique.append(r)
    return unique[:10]
```

#### 4. Hierarchical / Parent-Child Chunking

```python
# Parent chunks (large context) + Child chunks (precise retrieval)
parent_chunks = chunk_document(doc, size=1000, overlap=200)
for parent in parent_chunks:
    children = chunk_document(parent.content, size=200, overlap=50)
    for child in children:
        child.metadata['parent_id'] = parent.id
        vector_db.upsert(child)

# Retrieval: retrieve children, return parent context
def retrieve_with_context(query, top_k=5):
    children = vector_db.search(query_emb, top_k=20)
    parent_ids = set(c.metadata['parent_id'] for c in children)
    parents = fetch_parents(parent_ids)
    return parents[:5]
```

---

## Hybrid Search (Sparse + Dense)

### BM25 + Dense Fusion

```python
from rank_bm25 import BM25Okapi

class HybridRetriever:
    def __init__(self, dense_embedder, bm25, vector_db):
        self.dense = dense_embedder
        self.bm25 = bm25
        self.vector_db = vector_db
    
    def search(self, query, top_k=10, alpha=0.5):
        # Dense retrieval
        dense_results = self.vector_db.search(self.dense.embed(query), top_k=50)
        
        # Sparse (BM25) retrieval
        sparse_results = self.bm25.get_top_k(query, k=50)
        
        # Reciprocal Rank Fusion
        fused = self._rrf_fusion(dense_results, sparse_results, k=60)
        return fused[:10]
    
    def _rrf_fusion(self, dense, sparse, k=60):
        scores = {}
        for rank, doc in enumerate(dense):
            scores[doc.id] = scores.get(doc.id, 0) + 1/(k + rank + 1)
        for rank, doc in enumerate(sparse):
            scores[doc.id] = scores.get(doc.id, 0) + 1/(k + rank + 1)
        
        return sorted(scores.items(), key=lambda x: x[1], reverse=True)
```

---

## Chunking Strategies

| Strategy | Chunk Size | Overlap | Best For |
|----------|------------|---------|----------|
| **Fixed-size** | 512 tokens | 50-100 | General |
| **Sentence-based** | ~200 tokens | 1 sentence | Narrative text |
| **Paragraph-based** | Variable | 1 paragraph | Structured docs |
| **Semantic** | Variable | Variable | Technical docs |
| **Parent-Child** | Parent: 1000, Child: 200 | 20% | Hierarchical retrieval |
| **Sliding Window** | 256 tokens | 50% | High recall |

```python
def semantic_chunking(text, max_chunk_size=512, min_chunk_size=100):
    """Split by semantic boundaries (sentences/paragraphs)"""
    paragraphs = text.split('\n\n')
    chunks = []
    current = ""
    
    for para in paragraphs:
        if len(current) + len(para) > 512 and len(current) >= 100:
            chunks.append(current.strip())
            current = para
        else:
            current += "\n\n" + para if current else para
    
    if current:
        chunks.append(current.strip())
    
    return chunks
```

---

## Evaluation Metrics

| Metric | Formula | Use Case |
|--------|---------|----------|
| **Recall@K** | Relevant@K / Total Relevant | Retrieval coverage |
| **Precision@K** | Relevant@K / K | Result quality |
| **MRR** | 1/rank of first relevant | First relevant rank |
| **nDCG** | Discounted cumulative gain | Ranking quality |
| **Recall@K** | Fraction of relevant found | Coverage |

---

## Source References

1. *Foundations of Vector Retrieval* — Facebook AI Research
2. pgvector Documentation — https://github.com/pgvector/pgvector
3. Pinecone Documentation — https://docs.pinecone.io/
3. Weaviate Documentation — https://weaviate.io/developers/weaviate
4. Qdrant Documentation — https://qdrant.tech/documentation/
5. *Vector Search with OpenSearch* — OpenSearch Documentation
6. *Building LLM Applications with Vector Databases* — Pinecone
6. *Dense Passage Retrieval* (Karpukhin et al., 2020)
7. *Efficient Passage Retrieval with Hybrid Search* (Gao et al., 2023)
