# Heaps and Priority Queues

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 6; CP-Algorithms: https://cp-algorithms.com/data_structures/heap.html  
**Official URL**: https://cp-algorithms.com/data_structures/heap.html  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

A **heap** is a complete binary tree satisfying the heap property:
- **Max-heap**: Parent key ≥ children keys
- **Min-heap**: Parent key ≤ children keys

A **priority queue** is an abstract data type where each element has a priority; the highest (or lowest) priority element is dequeued first. Heaps are the standard implementation.

## Core Operations and Implementation

### Binary Heap (Array Representation)

For 0-indexed array:
- Parent of i: `(i - 1) // 2`
- Left child of i: `2*i + 1`
- Right child of i: `2*i + 2`

```python
class MinHeap:
    def __init__(self):
        self.heap = []

    def _parent(self, i):
        return (i - 1) // 2

    def _left(self, i):
        return 2 * i + 1

    def _right(self, i):
        return 2 * i + 2

    def peek(self):
        if not self.heap: raise IndexError("empty heap")
        return self.heap[0]

    def push(self, value):
        self.heap.append(value)
        self._sift_up(len(self.heap) - 1)

    def pop(self):
        if not self.heap: raise IndexError("empty heap")
        min_val = self.heap[0]
        last = self.heap.pop()
        if self.heap:
            self.heap[0] = last
            self._sift_down(0)
        return min_val

    def _sift_up(self, i):
        while i > 0 and self.heap[i] < self.heap[self._parent(i)]:
            p = self._parent(i)
            self.heap[i], self.heap[p] = self.heap[p], self.heap[i]
            i = p

    def _sift_down(self, i):
        while True:
            smallest = i
            l, r = self._left(i), self._right(i)
            if l < len(self.heap) and self.heap[l] < self.heap[smallest]:
                smallest = l
            if r < len(self.heap) and self.heap[r] < self.heap[smallest]:
                smallest = r
            if smallest == i: break
            self.heap[i], self.heap[smallest] = self.heap[smallest], self.heap[i]
            i = smallest

    def __len__(self):
        return len(self.heap)
```

### Build Heap (Heapify)

Convert arbitrary array to heap in O(n) time:

```
BUILD_HEAP(A):
    for i = floor(n/2) down to 0:
        SIFT_DOWN(A, i, n)
```

### Priority Queue Operations

| Operation | Time |
|-----------|------|
| Insert (push) | O(log n) |
| Extract min/max (pop) | O(log n) |
| Peek (top) | O(1) |
| Decrease/increase key | O(log n) |
| Delete arbitrary | O(log n) with position map |
| Merge (meld) | O(n) for binary heap; O(log n) for binomial/fibonacci |

### Heap Variants

**d-ary Heap**: Each node has up to d children. Height = log_d(n). Faster insert (O(log_d n)), slower extract (O(d log_d n)). Optimal d ≈ 3-4 for cache.

**Fibonacci Heap**: Amortized O(1) insert/decrease-key, O(log n) extract-min. Complex; used in Dijkstra/Prim when many decrease-key ops.

**Binomial Heap**: Supports O(log n) merge. Collection of binomial trees.

**Pairing Heap**: Simpler alternative to Fibonacci; good practical performance.

## Time/Space Complexity

| Operation | Binary Heap | d-ary Heap | Fibonacci Heap |
|-----------|-------------|------------|----------------|
| Insert | O(log n) | O(log_d n) | O(1) amortized |
| Extract min | O(log n) | O(d log_d n) | O(log n) amortized |
| Decrease key | O(log n) | O(log_d n) | O(1) amortized |
| Peek | O(1) | O(1) | O(1) |
| Merge | O(n) | O(n) | O(1) |
| Space | O(n) | O(n) | O(n) |

## Advantages, Limitations, Trade-offs

| Aspect | Binary Heap | Fibonacci Heap |
|--------|-------------|----------------|
| **Simplicity** | Simple, array-based | Complex, pointer-based |
| **Insert** | O(log n) | O(1) amortized |
| **Extract min** | O(log n) | O(log n) amortized |
| **Decrease key** | O(log n) | O(1) amortized |
| **Merge** | O(n) | O(1) |
| **Constants** | Low, cache-friendly | High, pointer overhead |
| **Use case** | General purpose | Algorithms with many decrease-key (Dijkstra dense) |

## Common Edge Cases

- **Empty heap**: Pop/peek on empty → exception
- **Duplicate keys**: Heap property still holds; extraction order not guaranteed
- **Key updates**: Decrease/increase key requires position tracking
- **Integer overflow**: In `2*i+1` for large arrays (use size_t)
- **Memory**: Array doubling on capacity increase

## Pseudocode Examples

### Heap Sort (In-Place)

```
HEAP_SORT(A):
    BUILD_MAX_HEAP(A)
    for i = len(A) - 1 down to 1:
        swap A[0] with A[i]
        heap_size -= 1
        MAX_HEAPIFY(A, 0)
```

### Dijkstra with Priority Queue

```
DIJKSTRA(G, source):
    dist = map with default infinity
    dist[source] = 0
    pq = priority_queue with (0, source)
    while not pq.empty():
        d, u = pq.pop()
        if d > dist[u]: continue  // stale entry
        for each (v, weight) in G.adj[u]:
            if dist[u] + weight < dist[v]:
                dist[v] = dist[u] + weight
                pq.push((dist[v], v))
    return dist
```

### Huffman Coding (Min-Heap)

```
HUFFMAN(frequencies):
    pq = min-heap of (freq, char)
    while pq.size() > 1:
        a = pq.pop()
        b = pq.pop()
        merged = (a.freq + b.freq, internal_node(a, b))
        pq.push(merged)
    return pq.pop()  // root of Huffman tree
```

## Practical Use Cases

- **Priority Queue**: Task schedulers, Dijkstra/A*, Huffman coding, event simulation
- **Heap Sort**: In-place O(n log n) sort (not stable)
- **Selection Algorithms**: k-th smallest/largest (min-heap of size k, or quickselect)
- **Median Maintenance**: Two heaps (max-heap for lower half, min-heap for upper half)
- **K-way Merge**: Merge k sorted lists using min-heap of (value, list_id)
- **Graph Algorithms**: Prim's MST, Dijkstra shortest path

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 6
2. CP-Algorithms — Heap: https://cp-algorithms.com/data_structures/heap.html (accessed 2026-11-25)
3. Python heapq module: https://docs.python.org/3/library/heapq.html
