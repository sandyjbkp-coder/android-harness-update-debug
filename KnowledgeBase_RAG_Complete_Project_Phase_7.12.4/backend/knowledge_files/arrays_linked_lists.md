# Arrays and Linked Lists

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 10; CP-Algorithms: https://cp-algorithms.com/data_structures/  
**Official URL**: https://cp-algorithms.com/data_structures/array.html, https://cp-algorithms.com/data_structures/linked_list.html  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified — standard textbook and curated algorithm reference  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

**Array**: A contiguous block of memory storing elements of the same type at fixed offsets. Provides O(1) random access by index. Fixed size at allocation (static array) or requires reallocation for growth (dynamic array).

**Linked List**: A sequence of nodes where each node contains a value and a pointer/reference to the next node. Dynamic size, no contiguous memory requirement. No random access — traversal is sequential.

## Core Operations and Implementation

### Dynamic Array (Vector / ArrayList)

```python
# Dynamic array expansion strategy
def push(arr, value):
    if len(arr) == capacity:
        # Double capacity (amortized O(1))
        new_capacity = max(1, capacity * 2)
        new_arr = [None] * new_capacity
        for i in range(len(arr)):
            new_arr[i] = arr[i]
        arr = new_arr
        capacity = new_capacity
    arr[size] = value
    size += 1
```

- **Append**: Amortized O(1) (doubling strategy)
- **Random access**: O(1)
- **Insert/Delete at index**: O(n) — shifts elements
- **Search (unsorted)**: O(n)
- **Memory**: Contiguous; capacity ≥ size

### Singly Linked List

```python
class Node:
    def __init__(self, value):
        self.value = value
        self.next = None

class LinkedList:
    def __init__(self):
        self.head = None
        self.tail = None
        self.size = 0

    def append(self, value):
        node = Node(value)
        if not self.head:
            self.head = self.tail = node
        else:
            self.tail.next = node
            self.tail = node
        self.size += 1
```

- **Append/Prepend**: O(1) with tail pointer
- **Insert/Delete at known position**: O(1) pointer updates (after O(n) traversal)
- **Random access**: O(n) — must traverse from head
- **Search**: O(n)
- **Memory**: Per-node overhead (pointer + allocation)

### Doubly Linked List

Each node has `prev` and `next` pointers. Enables O(1) removal given node reference, reverse traversal.

## Time/Space Complexity

| Operation | Dynamic Array | Singly Linked List | Doubly Linked List |
|-----------|---------------|-------------------|-------------------|
| Access by index | O(1) | O(n) | O(n) |
| Search (unsorted) | O(n) | O(n) | O(n) |
| Insert at end | O(1) amortized | O(1)* | O(1)* |
| Insert at front | O(n) | O(1) | O(1) |
| Insert at middle | O(n) | O(n) traversal + O(1) | O(n) traversal + O(1) |
| Delete at end | O(1) | O(n)** | O(1) |
| Delete at front | O(n) | O(1) | O(1) |
| Delete at middle | O(n) | O(n) traversal + O(1) | O(n) traversal + O(1) |
| Space overhead | Low (contiguous) | Medium (1 pointer/node) | High (2 pointers/node) |

*With tail pointer. **Without tail pointer; O(1) with tail + doubly linked.

## Advantages, Limitations, Trade-offs

| Structure | Advantages | Limitations |
|-----------|------------|-------------|
| **Dynamic Array** | Cache-friendly (contiguous memory), O(1) access, low per-element overhead | Insert/delete at front/middle O(n), resizing cost spikes, memory fragmentation on growth |
| **Singly Linked List** | O(1) prepend/append (with tail), no resizing, flexible size | No random access, poor cache locality, extra pointer overhead, no backward traversal |
| **Doubly Linked List** | O(1) insert/delete at both ends, bidirectional traversal, O(1) removal given node | Higher memory overhead (2 pointers), more complex implementation |

## Common Edge Cases

- **Empty structure**: Head/tail null checks; size = 0
- **Single element**: Head == tail; pointer updates must handle both
- **Out-of-bounds index**: Validate before access/insert/delete
- **Memory allocation failure**: Handle gracefully (return error/null)
- **Iterator invalidation**: In arrays, reallocation invalidates pointers/iterators; in linked lists, only deletion of current node invalidates

## Pseudocode Examples

### Array Insert at Index

```
INSERT(array A, index i, value v)
    if i < 0 or i > A.size: error "index out of bounds"
    if A.size == A.capacity:
        new_capacity = max(1, 2 * A.capacity)
        B = allocate_array(new_capacity)
        for j = 0 to i-1: B[j] = A[j]
        B[i] = v
        for j = i to A.size-1: B[j+1] = A[j]
        A = B
        A.capacity = new_capacity
    else:
        for j = A.size down to i+1: A[j] = A[j-1]
        A[i] = v
    A.size = A.size + 1
```

### Linked List Delete by Value

```
DELETE_BY_VALUE(head, value)
    if head is null: return null
    if head.value == value: return head.next
    current = head
    while current.next != null:
        if current.next.value == value:
            current.next = current.next.next
            return head
        current = current.next
    return head  // value not found
```

### Reverse Linked List (Iterative)

```
REVERSE(head)
    prev = null
    current = head
    while current != null:
        next_temp = current.next
        current.next = prev
        prev = current
        current = next_temp
    return prev  // new head
```

## Practical Use Cases

- **Dynamic Array**: Default general-purpose sequence; buffers, stacks, ring buffers, GPU vertex arrays
- **Singly Linked List**: Queue implementations, forward-only traversal, memory-constrained append-heavy workloads
- **Doubly Linked List**: LRU caches (move-to-front), text editors (cursor navigation), undo stacks, browser history

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 10
2. CP-Algorithms — Array: https://cp-algorithms.com/data_structures/array.html (accessed 2026-11-25)
3. CP-Algorithms — Linked List: https://cp-algorithms.com/data_structures/linked_list.html (accessed 2026-11-25)
4. Stanford CS166 — Data Structures: https://web.stanford.edu/class/cs166/ (accessed 2026-11-25)
