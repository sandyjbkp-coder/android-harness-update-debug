# Dynamic Programming

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 15; CP-Algorithms: https://cp-algorithms.com/dynamic_programming/  
**Official URL**: https://cp-algorithms.com/dynamic_programming/  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

Dynamic Programming (DP) solves problems by breaking them into overlapping subproblems, solving each once, and storing results. Applicable when the problem has:

1. **Optimal substructure**: Optimal solution contains optimal solutions to subproblems
2. **Overlapping subproblems**: Same subproblems solved repeatedly

DP trades space for time: O(exponential) → O(polynomial).

## Core Techniques

### Memoization (Top-Down)

Recursive function with cache:

```python
def fib_memo(n, memo={}):
    if n <= 1: return n
    if n not in memo:
        memo[n] = fib_memo(n - 1) + fib_memo(n - 2)
    return memo[n]
```

Time: O(n), Space: O(n) (call stack + cache)

### Tabulation (Bottom-Up)

Iterative table filling:

```python
def fib_tab(n):
    if n <= 1: return n
    dp = [0] * (n + 1)
    dp[1] = 1
    for i in range(2, n + 1):
        dp[i] = dp[i - 1] + dp[i - 2]
    return dp[n]
```

Time: O(n), Space: O(n) (or O(1) with two variables)

## Classic DP Problems

### 1. Longest Common Subsequence (LCS)

```python
def lcs(X, Y):
    m, n = len(X), len(Y)
    dp = [[0] * (n + 1) for _ in range(m + 1)]
    for i in range(1, m + 1):
        for j in range(1, n + 1):
            if X[i - 1] == Y[j - 1]:
                dp[i][j] = dp[i - 1][j - 1] + 1
            else:
                dp[i][j] = max(dp[i - 1][j], dp[i][j - 1])
    return dp[m][n]
```
Time: O(mn), Space: O(mn) (reducible to O(min(m,n)))

### 2. Edit Distance (Levenshtein)

```python
def edit_distance(s1, s2):
    m, n = len(s1), len(s2)
    dp = [[0] * (n + 1) for _ in range(m + 1)]
    for i in range(m + 1): dp[i][0] = i
    for j in range(n + 1): dp[0][j] = j
    for i in range(1, m + 1):
        for j in range(1, n + 1):
            if s1[i - 1] == s2[j - 1]:
                dp[i][j] = dp[i - 1][j - 1]
            else:
                dp[i][j] = 1 + min(dp[i - 1][j],      # delete
                                   dp[i][j - 1],      # insert
                                   dp[i - 1][j - 1])  # replace
    return dp[m][n]
```

### 3. 0/1 Knapsack

```python
def knapsack(weights, values, capacity):
    n = len(weights)
    dp = [[0] * (capacity + 1) for _ in range(n + 1)]
    for i in range(1, n + 1):
        for w in range(capacity + 1):
            if weights[i - 1] <= w:
                dp[i][w] = max(values[i - 1] + dp[i - 1][w - weights[i - 1]],
                               dp[i - 1][w])
            else:
                dp[i][w] = dp[i - 1][w]
    return dp[n][capacity]
```
Time: O(nW), Space: O(nW) (reducible to O(W))

### 4. Longest Increasing Subsequence (LIS)

```python
def lis(arr):
    if not arr: return 0
    dp = [1] * len(arr)
    for i in range(1, len(arr)):
        for j in range(i):
            if arr[j] < arr[i]:
                dp[i] = max(dp[i], dp[j] + 1)
    return max(dp)
```
Time: O(n²), Space: O(n). O(n log n) variant with binary search.

### 5. Matrix Chain Multiplication

```python
def matrix_chain_order(p):
    n = len(p) - 1
    dp = [[0] * n for _ in range(n)]
    for length in range(2, n + 1):
        for i in range(n - length + 1):
            j = i + length - 1
            dp[i][j] = float('inf')
            for k in range(i, j):
                cost = dp[i][k] + dp[k + 1][j] + p[i] * p[k + 1] * p[j + 1]
                dp[i][j] = min(dp[i][j], cost)
    return dp[0][n - 1]
```
Time: O(n³), Space: O(n²)

## DP Patterns

| Pattern | Recurrence | Example |
|---------|------------|---------|
| **1D prefix** | dp[i] = f(dp[i-1], dp[i-2], ...) | Fibonacci, LIS, coin change |
| **2D grid** | dp[i][j] = f(dp[i-1][j], dp[i][j-1], dp[i-1][j-1]) | LCS, edit distance, unique paths |
| **Interval** | dp[i][j] = min/max(dp[i][k] + dp[k+1][j] + cost) | Matrix chain, optimal BST |
| **Knapsack** | dp[i][w] = max(v_i + dp[i-1][w-w_i], dp[i-1][w]) | 0/1 knapsack, unbounded knapsack |
| **Subsequence** | dp[i][j] = match ? 1+dp[i-1][j-1] : max(...) | LCS, edit distance |

## Space Optimization

- **1D rolling array**: When dp[i] depends only on dp[i-1], use single array backwards/forwards
- **Two variables**: When dp[i] depends on dp[i-1] and dp[i-2] (Fibonacci)
- **In-place**: Modify input array if allowed

## Common Edge Cases

- **Empty input**: Return base case
- **Negative values**: Check if problem allows (knapsack typically non-negative)
- **Large capacity**: 0/1 knapsack O(nW) becomes pseudo-polynomial; consider meet-in-the-middle
- **Integer overflow**: Use 64-bit integers for large counts
- **Reconstruction**: Store choices or backtrack from dp table

## Pseudocode Examples

### Coin Change (Minimum Coins)

```
MIN_COINS(coins, amount):
    dp = array of size amount + 1 filled with infinity
    dp[0] = 0
    for i = 1 to amount:
        for each coin in coins:
            if coin <= i:
                dp[i] = min(dp[i], 1 + dp[i - coin])
    return dp[amount] if dp[amount] != infinity else -1
```

### Word Break

```
WORD_BREAK(s, wordDict):
    n = len(s)
    dp = array of size n + 1, all false
    dp[0] = true
    for i = 1 to n:
        for j = 0 to i - 1:
            if dp[j] and s[j:i] in wordDict:
                dp[i] = true
                break
    return dp[n]
```

## Practical Use Cases

- **String algorithms**: LCS, edit distance, word break, regex matching
- **Optimization**: Knapsack, resource allocation, scheduling
- **Bioinformatics**: Sequence alignment, RNA folding
- **Compiler optimization**: Optimal register allocation, instruction scheduling
- **Game theory**: Optimal play in impartial games (Grundy numbers)

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 15
2. CP-Algorithms — Dynamic Programming: https://cp-algorithms.com/dynamic_programming/ (accessed 2026-11-25)
3. MIT 6.006 — Dynamic Programming: https://ocw.mit.edu/courses/6-006/ (accessed 2026-11-25)
