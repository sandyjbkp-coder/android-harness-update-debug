# Computer Arithmetic

**Source**: *Computer Systems: A Programmer's Perspective* (CS:APP, 3rd ed.), Ch. 2; IEEE 754-2019 Standard for Floating-Point Arithmetic; Patterson & Hennessy — *Computer Organization and Design* (RISC-V ed.)  
**Official URL**: https://csapp.cs.cmu.edu/, https://ieeexplore.ieee.org/document/8766229  
**Applicable Version**: CS:APP 3rd ed. (2015), IEEE 754-2019  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Science Fundamentals

## Terminology and Search Aliases

- IEEE 754 — IEEE 754-2019, floating-point standard, floating-point arithmetic
- FP — floating-point
- FP16 — half precision (16-bit)
- FP32 — single precision (32-bit)
- FP64 — double precision (64-bit)
- BF16 — bfloat16 (brain floating point)
- NaN — Not a Number
- Inf — Infinity
- ULP — Unit in the Last Place
- Rounding modes — Round to nearest even, toward zero, toward +∞, toward -∞
- Denormal — subnormal number
- Two's complement — 2's complement
- Signed integer — int, signed
- Unsigned integer — uint, unsigned
- Overflow — integer overflow, signed overflow, unsigned overflow

## Definitions and Fundamental Principles

### Integer Representation

**Unsigned Integer**: n-bit value representing 0 to 2ⁿ - 1.

**Signed Integer (Two's Complement)**: n-bit value representing -2ⁿ⁻¹ to 2ⁿ⁻¹ - 1.
- Most significant bit (MSB) is sign bit (0 = positive, 1 = negative)
- Negation: ~x + 1 (bitwise complement plus one)
- Range for n=8: -128 to 127
- Range for n=32: -2,147,483,648 to 2,147,483,647
- Range for n=64: -9,223,372,036,854,775,808 to 9,223,372,036,854,775,807

### IEEE 754 Floating-Point Format

A floating-point number is represented as:
```
value = (-1)ˢ × 1.f × 2ᵉ⁻ᵇⁱᵃˢ
```
Where:
- s = sign bit (0 = positive, 1 = negative)
- f = fraction (significand/mantissa)
- e = biased exponent
- bias = 2ᵏ⁻¹ - 1 where k = exponent bits

| Format | Total Bits | Sign | Exponent | Fraction | Bias |
|--------|------------|------|----------|----------|------|
| **FP16 (half)** | 16 | 1 | 5 | 10 | 15 |
| **BF16** | 16 | 1 | 8 | 7 | 127 |
| **FP32 (single)** | 32 | 1 | 8 | 23 | 127 |
| **FP64 (double)** | 64 | 1 | 11 | 52 | 1023 |
| **FP80 (extended)** | 80 | 1 | 15 | 64 | 16383 |

### Special Values

| Exponent | Fraction | Value |
|----------|----------|-------|
| 0 | 0 | ±0 (signed zero) |
| 0 | ≠ 0 | Subnormal (denormal): (-1)ˢ × 0.f × 2¹⁻ᵇⁱᵃˢ |
| 1 to 2ᵏ⁻² | any | Normal: (-1)ˢ × 1.f × 2ᵉ⁻ᵇⁱᵃˢ |
| 2ᵏ⁻¹ | 0 | ±∞ |
| 2ᵏ⁻¹ | ≠ 0 | NaN (signaling or quiet) |

### Rounding Modes (IEEE 754-2019)

1. **Round to nearest, ties to even (default)**: Round to nearest; ties round to even LSB
2. **Round toward 0**: Truncate
3. **Round toward +∞**: Round up
4. **Round toward -∞**: Round down
5. **Round to nearest, ties away from zero**: Optional

## Integer Arithmetic

### Addition/Subtraction
- Unsigned: modulo 2ⁿ arithmetic (wrap-around)
- Signed: two's complement, overflow if signs of operands same but result sign differs

### Multiplication
- n-bit × n-bit → 2n-bit result
- Signed: sign-extend operands
- Unsigned: zero-extend
- Hardware: Booth's algorithm, Wallace tree, Dadda multiplier

### Division
- Integer division truncates toward zero (C, Java) or toward -∞ (Python)
- Hardware: restoring, non-restoring, SRT division

### Overflow Detection
- Signed addition: (a > 0 ∧ b > 0 ∧ a+b < 0) ∨ (a < 0 ∧ b < 0 ∧ a+b > 0)
- Unsigned addition: (a + b) < a (or < b)

## Floating-Point Arithmetic

### Operations
- **Addition/Subtraction**: Align exponents, add/subtract significands, normalize, round
- **Multiplication**: Multiply significands, add exponents, normalize, round
- **Division**: Subtract exponents, divide significands, normalize, round
- **Square Root**: Iterative methods (Newton-Raphson, Goldschmidt)

### Rounding
- Guard, round, sticky bits for correct rounding
- Round to nearest even minimizes statistical bias

### Exception Flags (IEEE 754)
1. **Invalid operation**: 0/0, ∞-∞, sqrt(-1), NaN operand
2. **Division by zero**: x/0 (x ≠ 0)
3. **Overflow**: Result too large for format
4. **Underflow**: Result subnormal (and inexact)
5. **Inexact**: Rounded result differs from exact

### Special Cases
- NaN propagates through operations
- Comparisons with NaN always false (except !=)
- +0 == -0 is true
- +∞ > all finite > -∞

## Practical Implications

### Common Pitfalls
- **Integer overflow**: 32-bit signed: 2,147,483,647 + 1 = -2,147,483,648
- **Floating-point equality**: 0.1 + 0.2 ≠ 0.3
- **Subtraction of nearly equal values**: Catastrophic cancellation
- **Accumulation of rounding errors**: Summing many small values

### Best Practices
- Use integer arithmetic for exact computations
- Use `decimal` or `BigDecimal` for financial
- Use epsilon for floating-point comparison: `abs(a - b) < epsilon`
- Order summation: sum from smallest to largest
- Use `fma` (fused multiply-add) for accuracy

## Source References

1. CS:APP — *Computer Systems: A Programmer's Perspective*, 3rd ed., Pearson, 2015, Ch. 2
2. IEEE 754-2019 — IEEE Standard for Floating-Point Arithmetic
3. Patterson, Hennessy — *Computer Organization and Design*, RISC-V ed., 2020
4. Knuth — *The Art of Computer Programming*, Vol. 2, Ch. 4
