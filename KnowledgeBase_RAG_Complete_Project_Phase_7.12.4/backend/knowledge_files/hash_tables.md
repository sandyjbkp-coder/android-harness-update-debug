# Hash Tables

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 11; CP-Algorithms: https://cp-algorithms.com/data_structures/hash_table.html  
**Official URL**: https://cp-algorithms.com/data_structures/hash_table.html  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

A hash table (hash map) is a data structure that maps keys to values using a hash function. It provides average-case O(1) insertion, deletion, and lookup by transforming keys into array indices. Hash tables are the backbone of dictionaries, sets, caches, and database indexes.

## Core Operations and Implementation

### Hash Function

Maps keys to integer indices in `[0, m-1]` where `m` is table size. Properties:

- **Deterministic**: Same key → same index
- **Uniform distribution**: Keys spread evenly across buckets
- **Fast computation**: O(k) for key length k

Common hash functions:
- **Division method**: `h(k) = k mod m` (m prime, not power of 2)
- **Multiplication method**: `h(k) = floor(m * (k * A mod 1))` (A ≈ 0.618...)
- **Universal hashing**: Randomized family to prevent adversarial collisions
- **Cryptographic**: SHA-256, etc. (slow, for security not hash tables)

### Collision Resolution

Two main strategies:

**1. Chaining (Separate Chaining)**
Each bucket holds a linked list (or dynamic array, or tree) of entries.

```python
class HashTable:
    def __init__(self, capacity=16):
        self.buckets = [[] for _ in range(capacity)]
        self.size = 0

    def _hash(self, key):
        return hash(key) % len(self.buckets)

    def put(self, key, value):
        idx = self._hash(key)
        bucket = self.buckets[idx]
        for i, (k, v) in enumerate(bucket):
            if k == key:
                bucket[i] = (key, value)
                return
        bucket.append((key, value))
        self.size += 1
        if self.size / len(self.buckets) > 0.75:  # load factor
            self._resize()

    def get(self, key):
        idx = self._hash(key)
        for k, v in self.buckets[idx]:
            if k == key:
                return v
        raise KeyError(key)
```

**2. Open Addressing**
All entries stored directly in array. On collision, probe for next free slot.

- **Linear probing**: `h(k, i) = (h(k) + i) mod m`
- **Quadratic probing**: `h(k, i) = (h(k) + c1*i + c2*i^2) mod m`
- **Double hashing**: `h(k, i) = (h1(k) + i * h2(k)) mod m`

```python
def _probe(self, key, i):
    return (hash(key) + i * (1 + hash(key) % (self.capacity - 1))) % self.capacity

def put(self, key, value):
    for i in range(self.capacity):
        idx = self._probe(key, i)
        if self.table[idx] is None or self.table[idx] == DELETED:
            self.table[idx] = (key, value)
            return
    raise RuntimeError("table full")
```

### Load Factor and Resizing

Load factor `α = n / m` (elements / buckets). When `α > threshold` (typically 0.75), resize:
1. Allocate new array (usually 2x size)
2. Rehash all existing keys into new table
3. Amortized O(1) per operation

### Tree-ified Buckets (Java 8+ HashMap, Python 3.7+ dict)

When bucket size > threshold (e.g., 8), convert linked list to balanced tree (Red-Black Tree). Changes worst-case from O(n) to O(log n).

## Time/Space Complexity

| Operation | Average (α ≤ 0.75) | Worst (all collide) |
|-----------|-------------------|---------------------|
| Insert | O(1) | O(n) chaining, O(n) open addressing |
| Delete | O(1) | O(n) |
| Lookup | O(1) | O(n) |
| Space | O(n + m) | O(n + m) |

With tree-ified buckets: worst-case O(log n) for chaining.

## Advantages, Limitations, Trade-offs

| Aspect | Chaining | Open Addressing |
|--------|----------|-----------------|
| **Simplicity** | Simple | Slightly complex |
| **Cache locality** | Poor (pointer chasing) | Excellent (contiguous) |
| **Deletion** | Easy | Requires tombstone (DELETED marker) |
| **Clustering** | None | Primary/secondary clustering |
| **Memory overhead** | Higher (pointers) | Lower (just array) |
| **Resizing** | Straightforward | Rehash entire table |
| **Load factor limit** | Can exceed 1.0 | Must stay < 1.0 |

## Common Edge Cases

- **Empty keys**: Hash of empty string/zero must be handled
- **Collisions on resize**: Rehash all entries
- **Tombstones in open addressing**: Accumulate over time; trigger full rehash when too many
- **Adversarial inputs**: Universal hashing or keyed hash (SipHash) prevents DoS
- **Concurrency**: Lock-free (ConcurrentHashMap) or striped locks
- **Key mutation**: Mutable keys must not change after insertion

## Pseudocode Examples

### Chaining with Resize

```
PUT(key, value):
    idx = hash(key) % capacity
    for each (k, v) in buckets[idx]:
        if k == key: v = value; return
    buckets[idx].append((key, value))
    size += 1
    if size / capacity > 0.75: RESIZE()

RESIZE():
    new_capacity = capacity * 2
    new_buckets = array of new_capacity empty lists
    for each bucket in buckets:
        for each (k, v) in bucket:
            new_idx = hash(k) % new_capacity
            new_buckets[new_idx].append((k, v))
    buckets = new_buckets
    capacity = new_capacity
```

### Open Addressing with Linear Probing

```
PUT(key, value):
    i = 0
    while i < capacity:
        idx = (hash(key) + i) % capacity
        if table[idx] is EMPTY or table[idx] is DELETED:
            table[idx] = (key, value)
            size += 1
            if size / capacity > 0.75: RESIZE()
            return
        elif table[idx].key == key:
            table[idx].value = value
            return
        i += 1
    raise "table full"
```

### SipHash (Keyed Hash for Security)

```
SIPHASH(key, data):
    // 64-bit keyed hash function
    // Resistant to hash-flooding DoS attacks
    // Used in Python 3.3+, Rust HashMap, Go map
```

## Practical Use Cases

- **Dictionaries/Maps**: Python `dict`, Java `HashMap`, Go `map`, C++ `unordered_map`
- **Sets**: Key-only hash tables (`hash_set`, `HashSet`)
- **Caches**: LRU, LFU (hash + doubly linked list)
- **Database indexes**: Hash joins, hash partitioning
- **Symbol tables**: Compilers, interpreters
- **Counting frequencies**: `Counter` in Python, `HashMap<K, Integer>` in Java
- **Deduplication**: Bloom filters (probabilistic)

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 11
2. CP-Algorithms — Hash Table: https://cp-algorithms.com/data_structures/hash_table.html (accessed 2026-11-25)
3. Java HashMap Documentation: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html
4. Python dict implementation: https://github.com/python/cpython/blob/main/Objects/dictobject.c
