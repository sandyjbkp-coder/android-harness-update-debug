# Finite Automata and Regular Expressions

**Source**: Sipser — *Introduction to the Theory of Computation*, 3rd ed.; Hopcroft, Motwani, Ullman — *Introduction to Automata Theory, Languages, and Computation*, 3rd ed.; *Regular Expressions* (Friedl)  
**Official URL**: https://www.cs.princeton.edu/~arora/, https://www.cs.princeton.edu/~wayne/kleinberg-tardos/  
**Applicable Version**: Sipser 3rd ed. (2012), Hopcroft et al. 3rd ed. (2006)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Science Fundamentals

## Terminology and Search Aliases

- DFA — Deterministic Finite Automaton
- NFA — Nondeterministic Finite Automaton
- ε-NFA — Epsilon-NFA (NFA with epsilon transitions)
- RE — Regular Expression
- DFA vs NFA — Deterministic vs Nondeterministic Finite Automaton
- Regular language — Type-3 language in Chomsky hierarchy
- Minimal DFA — DFA with fewest states accepting same language
- ε — epsilon, empty string
- Σ — alphabet
- L(M) — language accepted by machine M
- Regular grammar — Type-3 grammar

## Definitions and Fundamental Principles

**Alphabet (Σ)**: Finite non-empty set of symbols.

**String**: Finite sequence of symbols from Σ. ε denotes empty string.

**Language**: Set of strings over Σ.

**Finite Automaton**: 5-tuple (Q, Σ, δ, q₀, F) where:
- Q: finite set of states
- Σ: input alphabet
- δ: transition function
- q₀ ∈ Q: start state
- F ⊆ Q: set of accept (final) states

## Deterministic Finite Automaton (DFA)

**Definition**: δ: Q × Σ → Q (deterministic, total function)

```
DFA = (Q, Σ, δ, q₀, F)
```

**Execution**: Start at q₀. For each input symbol, transition via δ. Accept if final state ∈ F.

**Example**: DFA accepting strings ending in "01"
```
States: q₀ (start), q₁ (saw 0), q₂ (accept: saw 01)
δ(q₀, 0) = q₁, δ(q₀, 1) = q₀
δ(q₁, 0) = q₁, δ(q₁, 1) = q₂
δ(q₂, 0) = q₁, δ(q₂, 1) = q₀
F = {q₂}
```

**DFA Minimization**: Hopcroft's algorithm O(n log n) finds minimal equivalent DFA by partition refinement.

## Nondeterministic Finite Automaton (NFA)

**Definition**: δ: Q × (Σ ∪ {ε}) → P(Q) (set of states, allows ε-transitions)

```
NFA = (Q, Σ, δ, q₀, F)
```

**Acceptance**: String accepted if ANY path reaches accept state.

**Subset Construction (NFA → DFA)**: Each DFA state = set of NFA states. Exponential blowup possible (2ⁿ states).

## Regular Expressions (RE)

**Syntax**:
- ε — empty string
- a ∈ Σ — literal symbol
- R₁ ∪ R₂ — alternation (R₁ or R₂)
- R₁R₂ — concatenation
- R* — Kleene star (zero or more repetitions)
- R⁺ — one or more (R* minus ε)
- R? — zero or one (optional)

**Operator Precedence**: * > concatenation > ∪

**Examples**:
- (a ∪ b)* — all strings over {a, b}
- a*b* — any number of a's followed by any number of b's
- (0 ∪ 1)*1(0 ∪ 1)* — strings containing at least one 1

## Equivalence Theorems

**Kleene's Theorem**: A language is regular iff it is accepted by some DFA iff it is accepted by some NFA iff it is described by some regular expression.

**Conversions**:
- RE → ε-NFA (Thompson's construction): O(|R|) states
- ε-NFA → NFA (remove ε-transitions)
- NFA → DFA (subset construction): up to 2ⁿ states
- DFA → Minimal DFA (Hopcroft): O(n log n)
- DFA → RE (state elimination): exponential in worst case

## Pumping Lemma for Regular Languages

If L is regular, ∃ pumping length p such that ∀ s ∈ L with |s| ≥ p, s can be split as s = xyz where:
1. |xy| ≤ p
2. |y| > 0
3. ∀ i ≥ 0, xyⁱz ∈ L

**Usage**: Prove non-regularity by contradiction. Example: L = {0ⁿ1ⁿ | n ≥ 0} is not regular.

## Closure Properties of Regular Languages

Regular languages are closed under:
- Union: L₁ ∪ L₂
- Intersection: L₁ ∩ L₂
- Complement: Σ* \ L
- Concatenation: L₁L₂
- Kleene star: L*
- Reverse: L^R
- Homomorphism, inverse homomorphism

## Regular Grammars (Type-3)

**Right-linear**: Productions A → aB or A → a (A, B nonterminals, a terminal)
**Left-linear**: Productions A → Ba or A → a
Equivalent to regular languages.

## Practical Applications

- **Lexical analysis**: Lexers use DFA from RE (flex, lex)
- **Pattern matching**: grep, sed, awk use NFA/DFA
- **Network protocols**: Protocol state machines
- **Text processing**: sed, awk, Perl regex
- **Model checking**: Finite-state verification

## Source References

1. Sipser — *Introduction to the Theory of Computation*, 3rd ed., Cengage, 2012, Ch. 1
2. Hopcroft, Motwani, Ullman — *Introduction to Automata Theory*, 3rd ed., Pearson, 2006
3. Friedl — *Mastering Regular Expressions*, 3rd ed., O'Reilly, 2006
4. Thompson — "Regular Expression Search Algorithm", CACM 1968
