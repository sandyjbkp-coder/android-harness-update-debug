# Stacks and Queues

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 10.1-10.2; CP-Algorithms: https://cp-algorithms.com/data_structures/stack.html, https://cp-algorithms.com/data_structures/queue.html  
**Official URL**: https://cp-algorithms.com/data_structures/stack.html, https://cp-algorithms.com/data_structures/queue.html  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

**Stack**: Last-In-First-Out (LIFO) container. Only the top element is accessible. Fundamental for recursion, backtracking, expression evaluation, and call frames.

**Queue**: First-In-First-Out (FIFO) container. Elements enqueued at rear, dequeued from front. Fundamental for BFS, scheduling, buffering, and async processing.

## Core Operations and Implementation

### Stack

```python
class Stack:
    def __init__(self):
        self._data = []

    def push(self, value):
        self._data.append(value)      # O(1)

    def pop(self):
        if not self._data:
            raise IndexError("pop from empty stack")
        return self._data.pop()       # O(1)

    def top(self):
        if not self._data:
            raise IndexError("top of empty stack")
        return self._data[-1]         # O(1)

    def __len__(self):
        return len(self._data)
```

| Operation | Time | Space |
|-----------|------|-------|
| push | O(1) amortized | O(1) |
| pop | O(1) | O(1) |
| top/peek | O(1) | O(1) |
| is_empty | O(1) | O(1) |
| size | O(1) | O(1) |

### Queue

```python
from collections import deque

class Queue:
    def __init__(self):
        self._data = deque()

    def enqueue(self, value):
        self._data.append(value)      # O(1)

    def dequeue(self):
        if not self._data:
            raise IndexError("dequeue from empty queue")
        return self._data.popleft()   # O(1)

    def front(self):
        if not self._data:
            raise IndexError("front of empty queue")
        return self._data[0]          # O(1)

    def __len__(self):
        return len(self._data)
```

| Operation | Time | Space |
|-----------|------|-------|
| enqueue | O(1) | O(1) |
| dequeue | O(1) | O(1) |
| front/peek | O(1) | O(1) |
| is_empty | O(1) | O(1) |
| size | O(1) | O(1) |

### Variants

**Deque (Double-Ended Queue)**: Push/pop from both ends. O(1) both ends. `collections.deque` in Python, `std::deque` in C++.

**Priority Queue**: Elements have priority; highest/lowest priority dequeued first. Typically implemented with binary heap (O(log n) enqueue/dequeue).

**Circular Buffer (Ring Buffer)**: Fixed-size array with head/tail indices wrapping. O(1) all operations, fixed capacity. Used in streaming, embedded systems.

## Time/Space Complexity

| Operation | Stack | Queue (deque) | Priority Queue (heap) | Circular Buffer |
|-----------|-------|---------------|----------------------|-----------------|
| push/enqueue | O(1) | O(1) | O(log n) | O(1) |
| pop/dequeue | O(1) | O(1) | O(log n) | O(1) |
| peek | O(1) | O(1) | O(1) | O(1) |
| search | O(n) | O(n) | O(n) | O(n) |
| space | O(n) | O(n) | O(n) | O(capacity) |

## Advantages, Limitations, Trade-offs

| Structure | Advantages | Limitations |
|-----------|------------|-------------|
| **Stack** | Simple, O(1) all ops, minimal overhead, hardware support (call stack) | LIFO only; no random access; limited use cases |
| **Queue** | FIFO fairness, O(1) both ends (deque), ideal for BFS/pipelines | FIFO only; no priority |
| **Priority Queue** | Orders by priority, O(log n) insert/extract, heap-based | Slower than simple queue; no FIFO for equal priority |
| **Circular Buffer** | Fixed memory, O(1) all ops, cache-friendly | Fixed capacity; overwrites or blocks when full |

## Common Edge Cases

- **Empty structure**: pop/dequeue on empty → raise exception or return sentinel
- **Full capacity** (circular buffer): overwrite oldest or block
- **Concurrency**: Multi-threaded access requires synchronization (mutex, lock-free)
- **Iterator invalidation**: Not applicable (no random access iterators)

## Pseudocode Examples

### Stack: Balanced Parentheses Check

```
IS_BALANCED(string s)
    stack = empty
    for each char c in s:
        if c in '([{':
            stack.push(c)
        else if c in ')]}':
            if stack.is_empty(): return false
            top = stack.pop()
            if not MATCHES(top, c): return false
    return stack.is_empty()

MATCHES(open, close):
    return (open == '(' and close == ')') or
           (open == '[' and close == ']') or
           (open == '{' and close == '}')
```

### Queue: Level-Order Tree Traversal (BFS)

```
BFS(root):
    if root is null: return
    queue = empty
    queue.enqueue(root)
    while not queue.is_empty():
        node = queue.dequeue()
        visit(node)
        if node.left != null: queue.enqueue(node.left)
        if node.right != null: queue.enqueue(node.right)
```

### Circular Buffer: Producer-Consumer

```
circular_buffer[capacity]
head = 0  // next write position
tail = 0  // next read position
count = 0

ENQUEUE(value):
    if count == capacity: return OVERFLOW  // or overwrite
    circular_buffer[head] = value
    head = (head + 1) % capacity
    count += 1
    return OK

DEQUEUE():
    if count == 0: return EMPTY
    value = circular_buffer[tail]
    tail = (tail + 1) % capacity
    count -= 1
    return value
```

## Practical Use Cases

- **Stack**: Function call frames, expression evaluation (postfix), syntax parsing, backtracking (DFS, maze), undo/redo, browser history
- **Queue**: BFS graph traversal, task scheduling, message passing, print spooling, breadth-first search
- **Priority Queue**: Dijkstra/A* shortest path, Huffman coding, event simulation, task scheduling with deadlines
- **Circular Buffer**: Audio/video streaming, kernel logging, network packet buffering, sensor data

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 10.1-10.2
2. CP-Algorithms — Stack: https://cp-algorithms.com/data_structures/stack.html (accessed 2026-11-25)
3. CP-Algorithms — Queue: https://cp-algorithms.com/data_structures/queue.html (accessed 2026-11-25)
4. CP-Algorithms — Deque: https://cp-algorithms.com/data_structures/deque.html (accessed 2026-11-25)
