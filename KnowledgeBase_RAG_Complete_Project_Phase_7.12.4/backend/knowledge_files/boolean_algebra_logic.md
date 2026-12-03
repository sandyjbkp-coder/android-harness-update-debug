# Boolean Algebra and Logic

**Source**: *Structure and Interpretation of Computer Programs* (SICP, 2nd ed.); *Computer Systems: A Programmer's Perspective* (CS:APP, 3rd ed.); *Digital Design* (Mano & Ciletti); IEEE 754-2019  
**Official URL**: https://mitpress.mit.edu/9780262510875/structure-and-interpretation-of-computer-programs/, https://csapp.cs.cmu.edu/  
**Applicable Version**: SICP 2nd ed. (1996), CS:APP 3rd ed. (2015)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Science Fundamentals

## Terminology and Search Aliases

- Boolean algebra — Boolean logic, propositional logic, sentential logic
- De Morgan's laws — De Morgan's theorems
- DNF — Disjunctive Normal Form, sum-of-products
- CNF — Conjunctive Normal Form, product-of-sums
- XOR — exclusive or, exclusive disjunction
- NAND — not and
- NOR — not or
- K-map — Karnaugh map
- SAT — Boolean satisfiability problem
- 3-SAT — 3-conjunctive normal form satisfiability

## Definitions and Fundamental Principles

**Boolean Algebra**: Algebraic structure (B, ∧, ∨, ¬, 0, 1) where B is a set of values {0, 1}, ∧ is conjunction (AND), ∨ is disjunction (OR), ¬ is negation (NOT), 0 is false, 1 is true.

**Variables**: Boolean variables take values 0 (false) or 1 (true).

**Operators** (by precedence):
1. ¬ — NOT (negation)
2. ∧ — AND (conjunction)
3. ∨ — OR (disjunction)
4. ⊕ — XOR (exclusive OR)
5. → — Implication
6. ↔ — Equivalence

## Fundamental Laws

**Identity**: A ∧ 1 = A, A ∨ 0 = A
**Domination**: A ∧ 0 = 0, A ∨ 1 = 1
**Idempotent**: A ∧ A = A, A ∨ A = A
**Complement**: A ∧ ¬A = 0, A ∨ ¬A = 1
**Double Negation**: ¬(¬A) = A
**Commutative**: A ∧ B = B ∧ A, A ∨ B = B ∨ A
**Associative**: (A ∧ B) ∧ C = A ∧ (B ∧ C), (A ∨ B) ∨ C = A ∨ (B ∨ C)
**Distributive**: A ∧ (B ∨ C) = (A ∧ B) ∨ (A ∧ C), A ∨ (B ∧ C) = (A ∨ B) ∧ (A ∨ C)
**Absorption**: A ∧ (A ∨ B) = A, A ∨ (A ∧ B) = A

**De Morgan's Laws**:
- ¬(A ∧ B) = ¬A ∨ ¬B
- ¬(A ∨ B) = ¬A ∧ ¬B

**Implication**: A → B ≡ ¬A ∨ B
**Equivalence**: A ↔ B ≡ (A ∧ B) ∨ (¬A ∧ ¬B)
**XOR**: A ⊕ B ≡ (A ∧ ¬B) ∨ (¬A ∧ B) ≡ (A ∨ B) ∧ ¬(A ∧ B)

## Normal Forms

**Disjunctive Normal Form (DNF)**: OR of AND clauses (sum of products)
Example: (A ∧ B) ∨ (¬A ∧ C)

**Conjunctive Normal Form (CNF)**: AND of OR clauses (product of sums)
Example: (A ∨ B) ∧ (¬A ∨ C)

Every Boolean formula can be converted to equivalent DNF and CNF.

## Karnaugh Maps (K-maps)

Graphical method for minimizing Boolean expressions.

```
       AB
CD  00  01  11  10
00 | 1 | 0 | 1 | 0
01 | 0 | 1 | 1 | 0
11 | 1 | 1 | 0 | 1
10 | 0 | 0 | 1 | 1
```

Groups of 1s in powers of 2 (1, 2, 4, 8...) that wrap around edges.

## Boolean Satisfiability (SAT)

**SAT Problem**: Given a Boolean formula in CNF, determine if there exists an assignment making it true.

**3-SAT**: CNF where each clause has exactly 3 literals. NP-complete (Cook-Levin).

**2-SAT**: Each clause has 2 literals. Solvable in polynomial time (implication graph + SCC).

## Circuit Representation

**Gates**: AND, OR, NOT, NAND, NOR, XOR, XNOR
**Combinational Logic**: Output depends only on current inputs
**Sequential Logic**: Output depends on current inputs and previous state (flip-flops)

**Universal Gates**: NAND and NOR alone can implement any Boolean function.

## Applications

- Digital circuit design
- Compiler optimization (constant folding, dead code elimination)
- Database query optimization
- Formal verification
- Cryptography (Boolean functions in S-boxes)
- SAT solvers for planning, scheduling, verification

## Source References

1. SICP — *Structure and Interpretation of Computer Programs*, 2nd ed., MIT Press, 1996, Ch. 3-4
2. CS:APP — *Computer Systems: A Programmer's Perspective*, 3rd ed., Pearson, 2015, Ch. 4
3. Mano, Ciletti — *Digital Design*, 6th ed., Pearson, 2017
4. Knuth — *The Art of Computer Programming*, Vol. 4A, Ch. 7.1.1
