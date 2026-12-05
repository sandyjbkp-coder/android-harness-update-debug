# Computational Complexity

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 34; Sipser — *Introduction to the Theory of Computation*, 3rd ed.; Arora & Barak — *Computational Complexity: A Modern Approach*  
**Official URL**: https://mitpress.mit.edu/books/introduction-algorithms, https://www.cs.princeton.edu/~arora/  
**Applicable Version**: CLRS 4th ed. (2022), Sipser 3rd ed. (2012)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Science Fundamentals

## Terminology and Search Aliases

- P — Polynomial time, deterministic polynomial time
- NP — Nondeterministic polynomial time
- NP-hard — Nondeterministic polynomial-time hard
- NP-complete — Nondeterministic polynomial-time complete
- P vs NP — P versus NP problem
- co-NP — Complement of NP
- EXPTIME — Exponential time
- PSPACE — Polynomial space
- BPP — Bounded-error probabilistic polynomial time
- NP vs co-NP — NP versus co-NP
- PH — Polynomial hierarchy

## Definitions and Fundamental Principles

**Time Complexity**: Measures the number of basic operations as a function of input size n. Common classes:

- **O(1)** — constant
- **O(log n)** — logarithmic
- **O(n)** — linear
- **O(n log n)** — linearithmic
- **O(n²)** — quadratic
- **O(2ⁿ)** — exponential

**P (Polynomial Time)**: Decision problems solvable by a deterministic Turing machine in O(nᵏ) time for some constant k.

**NP (Nondeterministic Polynomial Time)**: Decision problems where a "yes" instance has a certificate verifiable in polynomial time by a deterministic Turing machine.

**NP-complete**: A problem L is NP-complete if:
1. L ∈ NP
2. Every problem in NP reduces to L in polynomial time (NP-hard)

**NP-hard**: At least as hard as the hardest problems in NP; may not be in NP.

**Reduction**: Problem A reduces to problem B (A ≤ₚ B) if an instance of A can be transformed to an instance of B in polynomial time such that the answer is preserved.

## Key Complexity Classes

| Class | Definition | Example Problems |
|-------|------------|------------------|
| **P** | Deterministic polynomial time | Sorting, shortest path, linear programming |
| **NP** | Nondeterministic polynomial time | SAT, Hamiltonian cycle, clique, vertex cover |
| **co-NP** | Complements of NP problems | Tautology (complement of SAT) |
| **NP-complete** | NP-hard ∩ NP | 3-SAT, traveling salesman (decision), subset sum |
| **NP-hard** | At least as hard as NP-complete | Halting problem, TSP optimization |
| **PSPACE** | Polynomial space | QBF, generalized geography |
| **EXPTIME** | Exponential time | Chess, checkers (generalized) |

## P vs NP Problem

The central open question in theoretical computer science: **Does P = NP?**

- If P = NP: Every problem whose solution can be verified quickly can also be solved quickly
- If P ≠ NP: Some problems are inherently hard to solve but easy to verify
- **Millennium Prize Problem**: $1M prize for resolution
- Most computer scientists believe P ≠ NP

## Polynomial Hierarchy (PH)

```
PH = ⋃ᵢ Σᵢᴾ = Σ₀ᴾ ∪ Σ₁ᴾ ∪ Σ₂ᴾ ∪ ...
Σ₀ᴾ = P
Σ₁ᴾ = NP
Σ₂ᴾ = NP^NP (NP with NP oracle)
...
```

If P = NP, then PH collapses to P.

## Space Complexity

**Savitch's Theorem**: NSPACE(f(n)) ⊆ DSPACE(f(n)²) for f(n) ≥ log n

**PSPACE = NPSPACE** (Savitch, 1970)

**PSPACE-complete**: QBF (Quantified Boolean Formula), generalized geography

## Common Complexity Classes Summary

| Class | Time/Space | Complete Problems |
|-------|------------|-------------------|
| L | log space | Graph reachability (undirected) |
| NL | nondet. log space | ST-connectivity |
| P | poly time | Linear programming |
| NP | nondet. poly time | 3-SAT, Hamiltonian path |
| co-NP | complement of NP | Tautology |
| PSPACE | poly space | QBF, Geography |
| EXP | exponential time | Chess (generalized) |
| NEXP | nondet. exp time | Succinct circuit SAT |

## Reductions and Completeness Proofs

To prove L is NP-complete:
1. Show L ∈ NP
2. Pick known NP-complete problem L'
3. Construct polynomial-time reduction L' ≤ₚ L
3. Prove correctness of reduction

**Cook-Levin Theorem** (1971): SAT is NP-complete.

**Karp's 21 NP-complete problems** (1972): 3-SAT, clique, vertex cover, Hamiltonian cycle, partition, etc.

## Practical Implications

- **NP-complete problems**: No known polynomial-time algorithm; use approximation, heuristics, or exact exponential algorithms
- **Approximation algorithms**: PTAS, FPTAS for some NP-hard problems
- **Parameterized complexity**: Fixed-parameter tractable (FPT) algorithms
- **Average-case vs worst-case**: Some NP-complete problems easy on random instances

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 34
2. Sipser — *Introduction to the Theory of Computation*, 3rd ed., Cengage, 2012
3. Arora, Barak — *Computational Complexity: A Modern Approach*, Cambridge University Press, 2009
4. Garey, Johnson — *Computers and Intractability*, Freeman, 1979
