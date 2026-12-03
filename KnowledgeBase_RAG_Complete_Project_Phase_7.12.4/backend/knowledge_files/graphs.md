# Graphs

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 22-24; CP-Algorithms: https://cp-algorithms.com/graph/  
**Official URL**: https://cp-algorithms.com/graph/  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

A **graph** G = (V, E) consists of a set of vertices V and edges E ⊆ V × V. Graphs model relationships: networks, dependencies, paths, flows.

**Directed vs Undirected**: Edges have direction (u → v) or not (u — v).
**Weighted vs Unweighted**: Edges have costs/weights.
**Simple vs Multi-graph**: No parallel edges/self-loops vs allowed.

## Representation

### Adjacency List (Sparse Graphs)

```python
graph = {
    'A': [('B', 4), ('C', 2)],
    'B': [('A', 4), ('C', 1), ('D', 5)],
    'C': [('A', 2), ('B', 1), ('D', 8), ('E', 10)],
    'D': [('B', 5), ('C', 8), ('E', 2), ('Z', 6)],
    'E': [('C', 10), ('D', 2), ('Z', 2)],
    'Z': [('D', 6), ('E', 2)]
}
```

Space: O(V + E)

### Adjacency Matrix (Dense Graphs)

```
   A B C D E Z
A  0 4 2 0 0 0
B  4 0 1 5 0 0
C  2 1 0 8 10 0
D  0 5 8 0 2 6
E  0 0 10 2 0 2
Z  0 0 0 6 2 0
```

Space: O(V²)

## Core Graph Algorithms

### Depth-First Search (DFS)

```python
def dfs(graph, start, visited=None):
    if visited is None:
        visited = set()
    visited.add(start)
    for neighbor, weight in graph[start]:
        if neighbor not in visited:
            dfs(graph, neighbor, visited)
    return visited
```

- Time: O(V + E) (adjacency list)
- Space: O(V) recursion stack / visited set
- Applications: Cycle detection, topological sort, connected components, pathfinding

### Breadth-First Search (BFS)

```python
from collections import deque

def bfs(graph, start):
    visited = {start}
    queue = deque([start])
    parent = {start: None}
    while queue:
        u = queue.popleft()
        for v, _ in graph[u]:
            if v not in visited:
                visited.add(v)
                parent[v] = u
                queue.append(v)
    return parent  # shortest paths (unweighted)
```

- Time: O(V + E)
- Space: O(V)
- Applications: Shortest path (unweighted), level-order, bipartite check

### Shortest Path

**Dijkstra (Non-negative weights)**:
```
DIJKSTRA(G, source):
    dist = {v: inf for v in V}; dist[source] = 0
    pq = priority_queue with (0, source)
    while pq not empty:
        d, u = pq.pop()
        if d > dist[u]: continue
        for v, w in G.adj[u]:
            if dist[u] + w < dist[v]:
                dist[v] = dist[u] + w
                pq.push((dist[v], v))
    return dist
```
- Time: O((V + E) log V) with binary heap
- Fails with negative weights

**Bellman-Ford (Handles negative weights, detects negative cycles)**:
```
BELLMAN_FORD(G, source):
    dist = {v: inf for v in V}; dist[source] = 0
    for i = 1 to |V| - 1:
        for each edge (u, v, w):
            if dist[u] + w < dist[v]:
                dist[v] = dist[u] + w
    // Check negative cycles
    for each edge (u, v, w):
        if dist[u] + w < dist[v]:
            raise "negative cycle"
    return dist
```
- Time: O(V * E)
- Space: O(V)

**A* (Heuristic-guided)**:
Uses `f = g + h` where `g` = actual cost, `h` = admissible heuristic (never overestimates). Optimal if h is admissible.

### Minimum Spanning Tree (MST)

**Kruskal (Edge-based, Union-Find)**:
```
KRUSKAL(G):
    sort edges by weight ascending
    UF = UnionFind(V)
    mst = []
    for (u, v, w) in edges:
        if UF.find(u) != UF.find(v):
            UF.union(u, v)
            mst.append((u, v, w))
            if len(mst) == |V| - 1: break
    return mst
```
Time: O(E log E)

**Prim (Vertex-based, Priority Queue)**:
```
PRIM(G, start):
    visited = {start}
    pq = edges from start
    mst = []
    while pq not empty:
        w, u, v = pq.pop_min()
        if v not in visited:
            visited.add(v)
            mst.append((u, v, w))
            for each edge (v, x, w2):
                if x not in visited: pq.push((w2, v, x))
    return mst
```
Time: O(E log V)

### Topological Sort (DAG only)

```
TOPOLOGICAL_SORT(G):
    in_degree = {v: 0 for v in V}
    for u in V:
        for v in G.adj[u]: in_degree[v] += 1
    queue = [v for v in V if in_degree[v] == 0]
    order = []
    while queue:
        u = queue.pop()
        order.append(u)
        for v in G.adj[u]:
            in_degree[v] -= 1
            if in_degree[v] == 0: queue.append(v)
    if len(order) != |V|: raise "cycle detected"
    return order
```
Time: O(V + E)

### Strongly Connected Components (Kosaraju / Tarjan)

**Kosaraju**:
1. DFS on original graph, record finish times
2. Reverse all edges
3. DFS on reversed graph in decreasing finish time order
Each DFS tree = one SCC

Time: O(V + E)

## Time/Space Complexity Summary

| Algorithm | Time | Space | Notes |
|-----------|------|-------|-------|
| DFS | O(V + E) | O(V) | Recursion/stack |
| BFS | O(V + E) | O(V) | Queue |
| Dijkstra (binary heap) | O((V + E) log V) | O(V) | Non-negative weights |
| Bellman-Ford | O(V * E) | O(V) | Negative weights OK |
| A* | O(E) (best) | O(V) | Heuristic-dependent |
| Kruskal | O(E log E) | O(V) | Union-Find |
| Prim (binary heap) | O(E log V) | O(V) | |
| Topological Sort | O(V + E) | O(V) | DAG only |
| Kosaraju (SCC) | O(V + E) | O(V) | |

## Practical Use Cases

- **Social networks**: BFS for degrees of separation, SCC for communities
- **Routing**: Dijkstra/A* for GPS, OSPF (link-state)
- **Dependency resolution**: Topological sort for build systems, package managers
- **Network design**: MST for cable layout, clustering
- **Game AI**: A* pathfinding, minimax on game trees
- **Web crawling**: BFS/DFS for page discovery
- **Circuit design**: Topological sort for logic evaluation

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 22-24
2. CP-Algorithms — Graph Algorithms: https://cp-algorithms.com/graph/ (accessed 2026-11-25)
3. Stanford CS166 — Graphs: https://web.stanford.edu/class/cs166/ (accessed 2026-11-25)
