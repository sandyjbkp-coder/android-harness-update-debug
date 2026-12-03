# String Algorithms

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 32; CP-Algorithms: https://cp-algorithms.com/string/  
**Official URL**: https://cp-algorithms.com/string/  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

String algorithms process sequences of characters to find patterns, compute similarities, compress data, and transform text. Core operations: matching, searching, comparing, and preprocessing.

## Core Algorithms

### 1. Naive String Matching

Check pattern at every position in text.

```python
def naive_match(text, pattern):
    n, m = len(text), len(pattern)
    matches = []
    for i in range(n - m + 1):
        if text[i:i+m] == pattern:
            matches.append(i)
    return matches
```
Time: O(nm) worst. Space: O(1).

### 2. Knuth-Morris-Pratt (KMP)

Preprocess pattern to build failure function (prefix function) π where π[i] = length of longest proper prefix of pattern[0:i] that is also suffix.

```python
def kmp_preprocess(pattern):
    m = len(pattern)
    pi = [0] * m
    k = 0
    for q in range(1, m):
        while k > 0 and pattern[k] != pattern[q]:
            k = pi[k - 1]
        if pattern[k] == pattern[q]:
            k += 1
        pi[q] = k
    return pi

def kmp_search(text, pattern):
    n, m = len(text), len(pattern)
    pi = kmp_preprocess(pattern)
    q = 0
    matches = []
    for i in range(n):
        while q > 0 and pattern[q] != text[i]:
            q = pi[q - 1]
        if pattern[q] == text[i]:
            q += 1
        if q == m:
            matches.append(i - m + 1)
            q = pi[q - 1]
    return matches
```
Time: O(n + m). Space: O(m).

### 3. Z-Algorithm

Computes Z-array where Z[i] = length of longest substring starting at i that is also a prefix.

```python
def z_algorithm(s):
    n = len(s)
    Z = [0] * n
    l = r = 0
    for i in range(1, n):
        if i <= r:
            Z[i] = min(r - i + 1, Z[i - l])
        while i + Z[i] < n and s[Z[i]] == s[i + Z[i]]:
            Z[i] += 1
        if i + Z[i] - 1 > r:
            l, r = i, i + Z[i] - 1
    Z[0] = n
    return Z
```
Time: O(n). Can be used for pattern matching (concatenate pattern + '$' + text).

### 4. Rabin-Karp (Rolling Hash)

```python
def rabin_karp(text, pattern, base=256, mod=10**9+7):
    n, m = len(text), len(pattern)
    if m > n: return []
    
    # Precompute base^m % mod
    power = 1
    for _ in range(m - 1):
        power = (power * base) % mod
    
    # Initial hash
    p_hash = 0
    t_hash = 0
    for i in range(m):
        p_hash = (p_hash * base + ord(pattern[i])) % mod
        t_hash = (t_hash * base + ord(text[i])) % mod
    
    matches = []
    for i in range(n - m + 1):
        if p_hash == t_hash and text[i:i+m] == pattern:
            matches.append(i)
        if i < n - m:
            t_hash = (t_hash - ord(text[i]) * power) % mod
            t_hash = (t_hash * base + ord(text[i + m])) % mod
            t_hash = (t_hash + mod) % mod
    return matches
```
Time: O(n + m) average, O(nm) worst (hash collisions). Space: O(1).

### 5. Suffix Array

Array of all suffixes sorted lexicographically.

```python
def suffix_array(s):
    suffixes = [(s[i:], i) for i in range(len(s))]
    suffixes.sort()
    return [idx for _, idx in suffixes]

# O(n log² n) with doubling algorithm
# O(n) with SA-IS (complex)
```

### 6. Suffix Automaton (SAM)

Minimal DFA recognizing all substrings. O(n) construction.

### 6. Aho-Corasick (Multiple Pattern Matching)

Trie + failure links for simultaneous search of multiple patterns.

```python
class AhoNode:
    def __init__(self):
        self.children = {}
        self.fail = None
        self.output = []

def build_aho(patterns):
    root = AhoNode()
    for pattern in patterns:
        node = root
        for char in pattern:
            if char not in node.children:
                node.children[char] = AhoNode()
            node = node.children[char]
        node.output.append(pattern)
    
    # Build failure links (BFS)
    queue = []
    for char, child in root.children.items():
        child.fail = root
        queue.append(child)
    
    while queue:
        current = queue.pop(0)
        for char, child in current.children.items():
            fail = current.fail
            while fail and char not in fail.children:
                fail = fail.fail
            child.fail = fail.children.get(char, root)
            child.output += child.fail.output
            queue.append(child)
    return root
```
Time: O(n + m + z) where z = total matches.

## String Distance/Similarity

### Edit Distance (Levenshtein) - DP

```python
def levenshtein(s1, s2):
    m, n = len(s1), len(s2)
    dp = [[0] * (n + 1) for _ in range(m + 1)]
    for i in range(m + 1): dp[i][0] = i
    for j in range(n + 1): dp[0][j] = j
    for i in range(1, m + 1):
        for j in range(1, n + 1):
            if s1[i-1] == s2[j-1]:
                dp[i][j] = dp[i-1][j-1]
            else:
                dp[i][j] = 1 + min(dp[i-1][j], dp[i][j-1], dp[i-1][j-1])
    return dp[m][n]
```
Time: O(mn), Space: O(mn) (reducible to O(min(m,n))).

### Longest Common Subsequence (LCS)

```python
def lcs(s1, s2):
    m, n = len(s1), len(s2)
    dp = [[0] * (n + 1) for _ in range(m + 1)]
    for i in range(1, m + 1):
        for j in range(1, n + 1):
            if s1[i-1] == s2[j-1]:
                dp[i][j] = dp[i-1][j-1] + 1
            else:
                dp[i][j] = max(dp[i-1][j], dp[i][j-1])
    return dp[m][n]
```

## Time/Space Complexity Summary

| Algorithm | Time | Space | Best For |
|-----------|------|-------|----------|
| Naive | O(nm) | O(1) | Short patterns, simple |
| KMP | O(n + m) | O(m) | Single pattern, guaranteed linear |
| Z-Algorithm | O(n + m) | O(n) | Pattern matching, periodicity |
| Rabin-Karp | O(n + m) avg | O(1) | Multiple patterns, rolling hash |
| Aho-Corasick | O(n + m + z) | O(m) | Multiple patterns simultaneous |
| Suffix Array | O(n log n) | O(n) | All substrings, LCP queries |
| Suffix Automaton | O(n) | O(n) | All substrings, online |
| Edit Distance | O(mn) | O(mn) | Similarity, diff |
| LCS | O(mn) | O(mn) | Common subsequence |

## Practical Use Cases

- **Text editors**: Find/replace (KMP/naive), autocomplete (trie/suffix array)
- **Bioinformatics**: DNA alignment (edit distance, LCS), motif finding
- **Search engines**: Inverted index, suffix arrays
- **Compilers**: Lexical analysis (Aho-Corasick), keyword recognition
- **Plagiarism detection**: LCS, fingerprinting (Rabin-Karp)
- **Data compression**: LZ77/LZ78 (suffix structures)
- **Intrusion detection**: Multiple pattern matching (Aho-Corasick)

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 32
2. CP-Algorithms — String Algorithms: https://cp-algorithms.com/string/ (accessed 2026-11-25)
3. Gusfield — *Algorithms on Strings, Trees, and Sequences*, Cambridge University Press, 1997
