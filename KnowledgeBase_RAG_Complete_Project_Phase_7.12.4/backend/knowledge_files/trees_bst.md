# Trees and Binary Search Trees

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 12-13; CP-Algorithms: https://cp-algorithms.com/data_structures/  
**Official URL**: https://cp-algorithms.com/data_structures/binary_search_tree.html, https://cp-algorithms.com/data_structures/avl_tree.html, https://cp-algorithms.com/data_structures/red_black_tree.html  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

**Tree**: Hierarchical data structure with nodes connected by edges. One root node; each node has zero or more children; no cycles.

**Binary Tree**: Each node has at most two children (left, right).

**Binary Search Tree (BST)**: Binary tree with ordering property: for every node, all keys in left subtree < node.key < all keys in right subtree. Enables O(log n) average-case search, insert, delete.

**Self-Balancing BST**: Maintains O(log n) height guarantee via rotations:
- **AVL Tree**: Height-balanced (height difference ≤ 1)
- **Red-Black Tree**: Color properties (every path has same black-height)
- **Treap**: Randomized BST (priority heap + BST)

## Core Operations and Implementation

### BST Node

```python
class Node:
    def __init__(self, key, value=None):
        self.key = key
        self.value = value
        self.left = None
        self.right = None
        self.parent = None  # optional, useful for deletion
```

### BST Search (Iterative)

```python
def search(root, key):
    current = root
    while current is not None:
        if key == current.key:
            return current
        elif key < current.key:
            current = current.left
        else:
            current = current.right
    return None  # not found
```

### BST Insert

```python
def insert(root, key, value=None):
    if root is None:
        return Node(key, value)
    if key < root.key:
        root.left = insert(root.left, key, value)
    elif key > root.key:
        root.right = insert(root.right, key, value)
    else:
        root.value = value  # update existing
    return root
```

### BST Delete (Three Cases)

```
DELETE(node, key):
    if node is null: return null
    if key < node.key: node.left = DELETE(node.left, key)
    elif key > node.key: node.right = DELETE(node.right, key)
    else:  // found
        if node.left is null: return node.right
        elif node.right is null: return node.left
        else:
            // two children: find inorder successor (min of right subtree)
            successor = MIN(node.right)
            node.key = successor.key
            node.value = successor.value
            node.right = DELETE(node.right, successor.key)
    return node
```

### BST Traversals

- **Inorder** (Left, Root, Right): Yields sorted order for BST
- **Preorder** (Root, Left, Right): Serialize tree
- **Postorder** (Left, Right, Root): Delete tree, evaluate expressions
- **Level-order** (BFS): By depth

## Time/Space Complexity

| Operation | BST (Average) | BST (Worst) | AVL / Red-Black | Treap (Expected) |
|-----------|---------------|-------------|-----------------|------------------|
| Search | O(log n) | O(n) | O(log n) | O(log n) |
| Insert | O(log n) | O(n) | O(log n) | O(log n) |
| Delete | O(log n) | O(n) | O(log n) | O(log n) |
| Min/Max | O(log n) | O(n) | O(log n) | O(log n) |
| Successor/Predecessor | O(log n) | O(n) | O(log n) | O(log n) |
| Traversal | O(n) | O(n) | O(n) | O(n) |
| Space | O(n) | O(n) | O(n) | O(n) |

## Self-Balancing Variants

### AVL Tree (Adelson-Velsky & Landis, 1962)

- **Balance factor**: `height(left) - height(right)` ∈ {-1, 0, 1}
- **Rebalancing**: Single/double rotations after insert/delete
- **Rotations**: LL (right), RR (left), LR (left-right), RL (right-left)
- **Height guarantee**: < 1.44 * log₂(n+2)

```python
def get_balance(node):
    if node is None: return 0
    return height(node.left) - height(node.right)

def rotate_right(y):
    x = y.left
    y.left = x.right
    x.right = y
    return x

def rotate_left(x):
    y = x.right
    x.right = y.left
    y.left = x
    return y
```

### Red-Black Tree (Bayer, 1972; Guibas & Sedgewick, 1978)

- **Properties**:
  1. Every node is Red or Black
  2. Root is Black
  3. All leaves (NIL) are Black
  4. Red nodes have Black children
  5. All paths from node to descendant NIL have same black-height
- **Rebalancing**: Color flips + rotations (max 2 rotations per insert)
- **Height guarantee**: ≤ 2 * log₂(n+1)
- **Used in**: Java `TreeMap`, C++ `std::map`, Linux kernel

### Treap (Tree + Heap, Seidel & Aragon, 1996)

- Each node has `key` (BST) and `priority` (random, heap property)
- Expected O(log n) without explicit balance tracking
- Simpler implementation than AVL/RB

## Advantages, Limitations, Trade-offs

| Variant | Advantages | Limitations |
|---------|------------|-------------|
| **BST** | Simple, in-order = sorted | O(n) worst case if unbalanced |
| **AVL** | Strictly balanced, fastest lookup | More rotations on insert/delete |
| **Red-Black** | Good balance, fewer rotations, cache-friendly | Slightly looser balance than AVL |
| **Treap** | Simple, randomized, expected O(log n) | Random priority needs RNG; not strictly bounded |
| **Splay** | Self-adjusting, amortized O(log n) | No strict guarantee; amortized only |

## Common Edge Cases

- **Duplicate keys**: BST property violated; store count or allow duplicates in right subtree
- **Empty tree**: Root is None
- **Single node**: Root with no children
- **Skewed insertion**: Sorted input → linked list (BST); auto-balanced in AVL/RB
- **Memory**: Parent pointers double memory for pointers

## Practical Use Cases

- **BST**: Symbol tables, ordered maps/sets, database indexes (B-tree variant)
- **AVL**: Read-heavy workloads where lookup speed critical
- **Red-Black**: General-purpose ordered maps (Java `TreeMap`, C++ `std::map`)
- **Treap**: When simplicity + expected O(log n) sufficient
- **B-tree/B+ tree**: Disk-based storage, databases, filesystems

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 12-13
2. CP-Algorithms — Binary Search Tree: https://cp-algorithms.com/data_structures/binary_search_tree.html (accessed 2026-11-25)
3. CP-Algorithms — AVL Tree: https://cp-algorithms.com/data_structures/avl_tree.html (accessed 2026-11-25)
4. CP-Algorithms — Red-Black Tree: https://cp-algorithms.com/data_structures/red_black_tree.html (accessed 2026-11-25)
