"""Document processing: chunking and local TF-IDF embeddings (zero external ML deps)"""
import re
import math
import json
from typing import List, Dict
from collections import Counter


def _tokenize(text: str) -> List[str]:
    """Simple word tokenizer"""
    text = text.lower()
    tokens = re.findall(r'\b\w+\b', text)
    return tokens


class TfIdfEmbedder:
    """Lightweight TF-IDF embedder — pure Python, no external dependencies."""

    def __init__(self):
        self.vocabulary: Dict[str, int] = {}
        self.idf: Dict[str, float] = {}
        self._fitted = False
        self._doc_lengths: Dict[int, int] = {}  # doc_idx -> token count
        self._avg_doc_length: float = 0.0

    def fit(self, texts: List[str]):
        """Build vocabulary and IDF from a corpus of texts."""
        doc_count = len(texts)
        if doc_count == 0:
            self._fitted = True
            return

        # Term frequency per document
        doc_token_sets = []
        all_tokens = set()
        total_tokens = 0

        for doc_idx, text in enumerate(texts):
            tokens = _tokenize(text)
            token_set = set(tokens)
            doc_token_sets.append(token_set)
            all_tokens.update(token_set)
            self._doc_lengths[doc_idx] = len(tokens)
            total_tokens += len(tokens)

        self._avg_doc_length = total_tokens / doc_count if doc_count > 0 else 0.0

        # Build vocabulary index
        self.vocabulary = {token: idx for idx, token in enumerate(sorted(all_tokens))}

        # Compute IDF: log((N - df + 0.5) / (df + 0.5)) + 1  (BM25-style smoothing)
        for token in all_tokens:
            df = sum(1 for ts in doc_token_sets if token in ts)
            self.idf[token] = math.log((doc_count - df + 0.5) / (df + 0.5)) + 1.0

        self._fitted = True

    def embed(self, text: str, doc_idx: int = None) -> List[float]:
        """Convert text to a TF-IDF vector with BM25-style TF normalization."""
        if not self._fitted:
            return [0.0]

        tokens = _tokenize(text)
        if not tokens:
            return [0.0] * len(self.vocabulary)

        # Term frequency
        tf: Dict[str, int] = {}
        for token in tokens:
            tf[token] = tf.get(token, 0) + 1

        doc_len = len(tokens)
        avg_len = self._avg_doc_length if self._avg_doc_length > 0 else doc_len

        # BM25-style TF normalization: (k1 + 1) * tf / (tf + k1 * (1 - b + b * doc_len / avg_len))
        # Using k1=1.2, b=0.75 (standard BM25 defaults)
        k1 = 1.2
        b = 0.75

        vector = [0.0] * len(self.vocabulary)
        for token, count in tf.items():
            if token in self.vocabulary:
                idx = self.vocabulary[token]
                idf = self.idf.get(token, 1.0)
                # BM25 TF component
                tf_bm25 = ((k1 + 1) * count) / (count + k1 * (1 - b + b * doc_len / avg_len))
                vector[idx] = tf_bm25 * idf

        # L2 normalize
        norm = math.sqrt(sum(v * v for v in vector))
        if norm > 0:
            vector = [v / norm for v in vector]

        return vector

    def embed_batch(self, texts: List[str]) -> List[List[float]]:
        """Embed multiple texts."""
        return [self.embed(t, idx) for idx, t in enumerate(texts)]

    def save(self, path: str):
        """Save embedder state to JSON."""
        data = {
            "vocabulary": self.vocabulary,
            "idf": self.idf,
            "_fitted": self._fitted,
            "_doc_lengths": self._doc_lengths,
            "_avg_doc_length": self._avg_doc_length,
        }
        with open(path, "w", encoding="utf-8") as f:
            json.dump(data, f)

    @classmethod
    def load(cls, path: str) -> "TfIdfEmbedder":
        """Load embedder state from JSON."""
        with open(path, "r", encoding="utf-8") as f:
            data = json.load(f)
        embedder = cls()
        embedder.vocabulary = data.get("vocabulary", {})
        embedder.idf = {k: float(v) for k, v in data.get("idf", {}).items()}
        embedder._fitted = data.get("_fitted", False)
        embedder._doc_lengths = data.get("_doc_lengths", {})
        embedder._avg_doc_length = data.get("_avg_doc_length", 0.0)
        return embedder


# Global embedder instance (lazy-loaded) + corpus-fingerprint cache
_embedder: TfIdfEmbedder | None = None
_embedding_dim = 384  # Keep compatible dimension for future pgvector migration
_cached_corpus_hash: str | None = None
_cached_embedder: TfIdfEmbedder | None = None


def get_embedder() -> TfIdfEmbedder:
    global _embedder
    if _embedder is None:
        _embedder = TfIdfEmbedder()
    return _embedder


def get_fitted_embedder(texts: List[str]) -> TfIdfEmbedder:
    """Return a fitted embedder, reusing cached state when corpus is unchanged.

    This stabilizes BM25 vocabulary across requests: when the set of chunk
    contents (corpus fingerprint) is identical to the last request, the already
    fitted embedder is reused instead of rebuilding vocabulary from scratch.
    """
    global _cached_corpus_hash, _cached_embedder
    import hashlib
    corpus_hash = hashlib.sha256("\n".join(sorted(texts)).encode("utf-8")).hexdigest()
    if _cached_embedder is not None and _cached_corpus_hash == corpus_hash:
        return _cached_embedder
    embedder = TfIdfEmbedder()
    embedder.fit(texts)
    _cached_corpus_hash = corpus_hash
    _cached_embedder = embedder
    return embedder


def generate_embeddings_from_embedder(text: str, embedder: TfIdfEmbedder) -> list:
    """Generate embedding for a single text string using a fitted embedder."""
    if not embedder._fitted:
        return [0.0]
    return embedder.embed(text)


def chunk_text(text: str, chunk_size: int = 500, overlap: int = 50) -> List[str]:
    """Split text into overlapping chunks by word count."""
    if not text:
        return []

    words = text.split()
    chunks = []
    i = 0
    while i < len(words):
        chunk = " ".join(words[i : i + chunk_size])
        chunks.append(chunk)
        i += chunk_size - overlap
        if i <= 0:
            i = chunk_size

    return chunks


def generate_embedding(text: str) -> List[float]:
    """Generate embedding for a single text string."""
    embedder = get_embedder()
    return embedder.embed(text)


def generate_embeddings(texts: List[str]) -> List[List[float]]:
    """Generate embeddings for multiple texts, fitting the embedder first."""
    embedder = get_embedder()
    # Fit on the batch if not already fitted
    if not embedder._fitted:
        embedder.fit(texts)
    return embedder.embed_batch(texts)
