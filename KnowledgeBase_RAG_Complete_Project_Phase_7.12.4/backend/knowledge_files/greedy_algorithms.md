# Greedy Algorithms

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 16; CP-Algorithms: https://cp-algorithms.com/  
**Official URL**: https://cp-algorithms.com/  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

A **greedy algorithm** builds a solution incrementally by making the locally optimal choice at each step, hoping to find a global optimum. Greedy works when the problem has:

1. **Greedy-choice property**: A globally optimal solution can be arrived at by making locally optimal choices
2. **Optimal substructure**: Optimal solution to problem contains optimal solutions to subproblems

Greedy algorithms are typically faster and simpler than DP but don't guarantee optimality for all problems.

## When Greedy Works

| Problem Type | Greedy Strategy | Optimal? |
|--------------|----------------|----------|
| Activity Selection | Earliest finish time | Yes |
| Fractional Knapsack | Highest value/weight ratio | Yes |
| Huffman Coding | Merge lowest frequencies | Yes |
| MST (Kruskal/Prim) | Smallest safe edge | Yes |
| Dijkstra | Closest unvisited vertex | Yes (non-negative) |
| Coin Change (canonical) | Largest coin ≤ remaining | Yes* |
| Interval Scheduling | Earliest finish time | Yes |

*Only for canonical coin systems (e.g., US coins: 1, 5, 10, 25)

## Core Greedy Problems

### 1. Activity Selection

Select maximum number of non-overlapping intervals.

```python
def activity_selection(intervals):
    # intervals = [(start, finish), ...]
    intervals.sort(key=lambda x: x[1])  # by finish time
    selected = [intervals[0]]
    last_finish = intervals[0][1]
    for start, finish in intervals[1:]:
        if start >= last_finish:
            selected.append((start, finish))
            last_finish = finish
    return selected
```
Time: O(n log n) for sort; O(n) after.

### 2. Fractional Knapsack

```python
def fractional_knapsack(weights, values, capacity):
    items = sorted(zip(values, weights), key=lambda x: x[0]/x[1], reverse=True)
    total_value = 0.0
    for value, weight in items:
        if capacity == 0: break
        take = min(weight, capacity)
        total_value += (take / weight) * value
        capacity -= take
    return total_value
```

### 3. Huffman Coding

```python
import heapq

def huffman(frequencies):
    # frequencies = [(char, freq), ...]
    heap = [(freq, (char,)) for char, freq in frequencies]
    heapq.heapify(heap)
    while len(heap) > 1:
        f1, t1 = heapq.heappop(heap)
        f2, t2 = heapq.heappop(heap)
        heapq.heappush(heap, (f1 + f2, (t1, t2)))
    return heap[0]  # tree
```
Time: O(n log n) for n symbols.

### 4. Minimum Spanning Tree (Kruskal)

```python
def kruskal_mst(vertices, edges):
    # edges = [(u, v, weight), ...]
    edges.sort(key=lambda x: x[2])  # by weight
    uf = UnionFind(vertices)
    mst = []
    for u, v, w in edges:
        if uf.find(u) != uf.find(v):
            uf.union(u, v)
            mst.append((u, v, w))
            if len(mst) == len(vertices) - 1:
                break
    return mst
```
Time: O(E log E) for sort + O(E α(V)) for Union-Find.

### 5. Dijkstra Shortest Path

```python
import heapq

def dijkstra(graph, source):
    dist = {v: float('inf') for v in graph}
    dist[source] = 0
    pq = [(0, source)]
    while pq:
        d, u = heapq.heappop(pq)
        if d > dist[u]: continue
        for v, w in graph[u]:
            if dist[u] + w < dist[v]:
                dist[v] = dist[u] + w
                heapq.heappush(pq, (dist[v], v))
    return dist
```

## When Greedy Fails

| Problem | Greedy Attempt | Counterexample |
|---------|----------------|----------------|
| 0/1 Knapsack | Highest value/weight | Weights [10, 9], values [60, 55], capacity 10 → greedy takes 60, optimal is 55+... |
| Coin Change (arbitrary) | Largest coin | Coins [1, 3, 4], amount 6 → greedy: 4+1+1=3 coins, optimal: 3+3=2 coins |
| Traveling Salesman | Nearest neighbor | Can produce arbitrarily bad tours |
| Graph Coloring | Largest degree | Can use more colors than chromatic number |

## Greedy vs Dynamic Programming

| Aspect | Greedy | DP |
|--------|--------|----|
| **Time** | Often O(n log n) or O(n) | O(polynomial) |
| **Space** | O(1) or O(n) | O(n) to O(n²) |
| **Correctness proof** | Greedy-choice + optimal substructure | Optimal substructure + overlapping |
| **Optimality** | Only for specific problems | Guaranteed (if correctly formulated) |
| **Flexibility** | Rigid | Can handle constraints, variants |

## Common Greedy Patterns

| Pattern | Description | Example |
|---------|-------------|---------|
| **Sort by criteria** | Sort by key, process in order | Activity selection, Kruskal |
| **Priority queue** | Always pick best available | Prim, Dijkstra, Huffman |
| **Two pointers** | Move pointers based on comparison | Container with most water |
| **Stack/Monotonic** | Maintain order for next greater/lesser | Largest rectangle in histogram |

## Common Edge Cases

- **Empty input**: Handle gracefully
- **Ties in sorting**: Stable sort or secondary criteria
- **Infinite weights/values**: Check for infinity/overflow
- **Negative weights**: Greedy typically assumes non-negative
- **Disconnected graphs**: MST/shortest path may not exist
- **Integer vs fractional**: Fractional knapsack allows splitting; 0/1 doesn't

## Pseudocode Examples

### Minimum Number of Platforms (Train Station)

```
MIN_PLATFORMS(arrivals, departures):
    sort arrivals
    sort departures
    platform = 1
    max_platforms = 1
    i = 1  // arrival index
    j = 0  // departure index
    while i < n and j < n:
        if arrivals[i] <= departures[j]:
            platform += 1
            i += 1
            max_platforms = max(max_platforms, platform)
        else:
            platform -= 1
            j += 1
    return max_platforms
```

### Job Sequencing with Deadlines

```
JOB_SEQUENCING(jobs):
    // jobs = [(id, deadline, profit), ...]
    sort jobs by profit descending
    slots = array of size max_deadline, initialized false
    for each job in jobs:
        for t = min(deadline, n) down to 1:
            if not slots[t]:
                slots[t] = true
                add job to schedule
                break
    return scheduled jobs
```

## Practical Use Cases

- **Scheduling**: CPU scheduling, interval partitioning, job sequencing
- **Compression**: Huffman coding, LZW
- **Networks**: MST for cable layout, OSPF routing
- **Resource allocation**: Task assignment, bandwidth allocation
- **Approximation algorithms**: Set cover, vertex cover (greedy gives log n approx)

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 16
2. CP-Algorithms — Greedy Algorithms: https://cp-algorithms.com/ (accessed 2026-11-25)
3. CLRS Ch. 23 (MST), Ch. 24 (Shortest Paths)
