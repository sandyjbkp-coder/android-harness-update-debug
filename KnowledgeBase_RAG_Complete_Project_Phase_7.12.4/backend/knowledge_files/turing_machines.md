# Turing Machines

**Source**: Sipser — *Introduction to the Theory of Computation*, 3rd ed.; Hopcroft, Motwani, Ullman — *Introduction to Automata Theory*, 3rd ed.; Turing — "On Computable Numbers" (1936)  
**Official URL**: https://www.cs.princeton.edu/~arora/, https://www.turingarchive.org/  
**Applicable Version**: Sipser 3rd ed. (2012), Hopcroft et al. 3rd ed. (2006)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Science Fundamentals

## Terminology and Search Aliases

- TM — Turing Machine
- NDTM — Nondeterministic Turing Machine
- UTM — Universal Turing Machine
- TM vs NDTM — Deterministic vs Nondeterministic Turing Machine
- Halting problem — Entscheidungsproblem
- Church-Turing thesis — Computability thesis
- Decidable — Recursive language
- Recognizable — Recursively enumerable language
- R — Recursive languages
- RE — Recursively enumerable languages
- co-RE — Complement of RE
- Time complexity — Time-bounded Turing machine
- Space complexity — Space-bounded Turing machine

## Definitions and Fundamental Principles

**Turing Machine (TM)**: 7-tuple (Q, Σ, Γ, δ, q₀, q_accept, q_reject) where:
- Q: finite set of states
- Σ: input alphabet (does not contain blank symbol ␣)
- Γ: tape alphabet (Σ ⊆ Γ, ␣ ∈ Γ)
- δ: transition function Q × Γ → Q × Γ × {L, R}
- q₀ ∈ Q: start state
- q_accept ∈ Q: accept state
- q_reject ∈ Q: reject state (q_accept ≠ q_reject)

**Configuration**: (q, tape, head_position) — complete description of machine state

**Execution**: Start at q₀, head at leftmost input symbol. At each step:
1. Read symbol under head
2. Consult δ(current_state, symbol) → (new_state, write_symbol, move_direction)
3. Write symbol, move head L (left) or R (right)
4. Repeat until q_accept or q_reject

## Variants

**Multi-tape TM**: k tapes, k heads. Equivalent to single-tape (quadratic time overhead).

**Nondeterministic TM (NDTM)**: δ: Q × Γ → P(Q × Γ × {L, R}). Accepts if ANY path reaches q_accept.

**Universal Turing Machine (UTM)**: TM that simulates any other TM given its description and input as input. Proves existence of undecidable problems.

## Computability Classes

**Decidable (Recursive, R)**: Language L where a TM halts on ALL inputs and accepts exactly L.

**Recognizable (Recursively Enumerable, RE)**: Language L where a TM halts and accepts on inputs in L; may loop on inputs not in L.

**co-RE**: Complements of RE languages.

**Relationship**: R ⊆ RE, R = RE ∩ co-RE

## The Halting Problem

**HALT** = {⟨M, w⟩ | TM M halts on input w}

**Theorem (Turing, 1936)**: HALT is undecidable.

**Proof Sketch**: Assume H decides HALT. Construct D that on input ⟨M⟩:
1. Run H on ⟨M, ⟨M⟩⟩
2. If H accepts (M halts on itself), loop forever
3. If H rejects (M doesn't halt on itself), halt

Then D on ⟨D⟩ contradicts itself. Therefore H cannot exist.

## Reducibility and Undecidability

**Mapping Reducibility**: A ≤ₘ B if computable function f exists where x ∈ A ⟺ f(x) ∈ B.

If A ≤ₘ B and B decidable, then A decidable.
If A ≤ₘ B and A undecidable, then B undecidable.

**Rice's Theorem**: Any non-trivial semantic property of TM languages is undecidable.

## Time and Space Complexity

**Time Complexity**: T(n) = maximum steps on inputs of length n.

**Space Complexity**: S(n) = maximum tape cells used on inputs of length n.

**Complexity Classes**:
- **P** = ∪ₖ DTIME(nᵏ)
- **NP** = ∪ₖ NTIME(nᵏ)
- **PSPACE** = ∪ₖ DSPACE(nᵏ)
- **EXP** = ∪ₖ DTIME(2ⁿᵏ)
- **L** = DSPACE(log n)
- **NL** = NSPACE(log n)

**Hierarchy Theorems**:
- DTIME(o(f(n)/log f(n))) ⊊ DTIME(f(n))
- DSPACE(o(f(n))) ⊊ DSPACE(f(n))
- NTIME(g(n)) ⊊ NTIME(g(n) log g(n))

## Church-Turing Thesis

"Every effectively calculable function is computable by a Turing machine."

Not a theorem — a thesis about the nature of computation. All known models of computation (lambda calculus, register machines, cellular automata, quantum circuits) are equivalent to TM.

## Practical Implications

- **Compiler optimization**: Undecidable to determine if optimization preserves semantics perfectly
- **Static analysis**: Many properties undecidable (reachability, equivalence)
- **Program verification**: Halting problem limits automated verification
- **Cryptography**: One-way functions relate to P vs NP

## Source References

1. Sipser — *Introduction to the Theory of Computation*, 3rd ed., Cengage, 2012, Ch. 3-6
2. Hopcroft, Motwani, Ullman — *Introduction to Automata Theory*, 3rd ed., Pearson, 2006, Ch. 8-9
3. Turing — "On Computable Numbers, with an Application to the Entscheidungsproblem", 1936
4. Arora, Barak — *Computational Complexity: A Modern Approach*, Cambridge, 2009
