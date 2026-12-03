# Instruction Set Architecture

**Source**: Patterson & Hennessy — *Computer Organization and Design* (RISC-V ed., 2020); ARM Architecture Reference Manual; Intel 64 and IA-32 Architectures Software Developer's Manual; RISC-V ISA Specification  
**Official URL**: https://riscv.org/specifications/, https://developer.arm.com/documentation, https://www.intel.com/content/www/us/en/developer/articles/technical/intel-sdm.html  
**Applicable Version**: RISC-V ISA Spec 20191213, ARMv8-A/ARMv9, Intel SDM 2023  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Science Fundamentals

## Terminology and Search Aliases

- ISA — Instruction Set Architecture
- RISC — Reduced Instruction Set Computer
- CISC — Complex Instruction Set Computer
- RISC-V — Open standard RISC ISA
- ARM — Advanced RISC Machine, AArch64, AArch32
- x86-64 — AMD64, Intel 64, x86_64
- ISA vs microarchitecture — ISA (what), microarchitecture (how)
- Instruction format — Opcode, operands, encoding
- Addressing mode — Immediate, register, memory, PC-relative
- Calling convention — ABI, register usage, stack frame
- SIMD — Single Instruction Multiple Data
- Vector extension — RVV, NEON, AVX/SSE
- Privilege modes — User, Supervisor, Machine, Hypervisor

## Definitions and Fundamental Principles

**Instruction Set Architecture (ISA)**: Abstract model of a computer that defines the interface between software and hardware. Includes:

- **Instruction set**: Operations, encoding, formats
- **Registers**: General-purpose, special-purpose, status
- **Memory model**: Addressing, alignment, endianness
- **Exception/interrupt model**: Traps, interrupts, privilege levels
- **I/O model**: Memory-mapped, port-mapped

## ISA Design Philosophies

### RISC (Reduced Instruction Set Computer)
- Fixed-length instructions (typically 32-bit)
- Load/store architecture (memory only via load/store)
- Large register file (32+ general-purpose registers)
- Simple addressing modes
- Single-cycle execution for most instructions
- Compiler-friendly, regular encoding
- Examples: RISC-V, ARM, MIPS, SPARC, PowerPC

### CISC (Complex Instruction Set Computer)
- Variable-length instructions (1-15 bytes for x86)
- Memory operands in ALU instructions
- Fewer registers (historically 8-16)
- Complex addressing modes
- Variable-length execution (microcode)
- Rich instruction set (string ops, decimal, etc.)
- Examples: x86/x86-64, VAX, Motorola 68k

## Major ISAs

| Feature | RISC-V | ARMv8-A (AArch64) | x86-64 |
|---------|--------|-------------------|--------|
| **Type** | RISC | RISC | CISC |
| **Instruction Length** | Fixed 32-bit (C ext: 16-bit) | Fixed 32-bit | Variable (1-15 bytes) |
| **GP Registers** | 32 (x0-x31) | 31 (x0-x30, x31=SP) | 16 (RAX-R15) |
| **Endianness** | Little (standard) | Little/Big (configurable) | Little |
| **Privilege Levels** | U/S/M (U/S/M/H optional) | EL0-EL3 | Ring 0-3 |
| **SIMD/Vector** | RVV (V extension) | NEON, SVE/SVE2 | AVX/SSE |
| **Licensing** | Open (royalty-free) | Licensed | Licensed |

## RISC-V Base ISA (RV32I / RV64I)

### Registers (RV64I)
- **x0**: hardwired zero
- **x1 (ra)**: return address
- **x2 (sp)**: stack pointer
- **x3 (gp)**: global pointer
- **x4 (tp)**: thread pointer
- **x5-7 (t0-t2)**: temporaries
- **x8 (s0/fp)**: saved register / frame pointer
- **x9 (s1)**: saved register
- **x10-11 (a0-a1)**: function arguments / return values
- **x12-17 (a2-a7)**: function arguments
- **x18-27 (s2-s11)**: saved registers
- **x28-31 (t3-t6)**: temporaries

### Instruction Formats (32-bit)

| Format | Opcode | Fields | Example |
|--------|--------|--------|---------|
| **R-type** | 7 | funct7, rs2, rs1, funct3, rd, opcode | ADD rd, rs1, rs2 |
| **I-type** | 7 | imm[11:0], rs1, funct3, rd, opcode | ADDI rd, rs1, imm |
| **S-type** | 7 | imm[11:5], rs2, rs1, funct3, imm[4:0], opcode | SW rs2, imm(rs1) |
| **B-type** | 7 | imm[12|10:5], rs2, rs1, funct3, imm[4:1|11], opcode | BEQ rs1, rs2, imm |
| **U-type** | 7 | imm[31:12], rd, opcode | LUI rd, imm |
| **J-type** | 7 | imm[20|10:1|11|19:12], rd, opcode | JAL rd, imm |

### Base Instruction Categories

**Integer Computation**: ADD, SUB, AND, OR, XOR, SLL, SRL, SRA, SLT, SLTU
**Immediate Variants**: ADDI, ANDI, ORI, XORI, SLLI, SRLI, SRAI, SLTI, SLTIU
**Control Transfer**: JAL, JALR, BEQ, BNE, BLT, BGE, BLTU, BGEU
**Memory**: LB, LH, LW, LD, LBU, LHU, LWU, SB, SH, SW, SD
**Upper Immediate**: LUI (load upper immediate), AUIPC (add upper immediate to PC)
**System**: ECALL, EBREAK, CSR instructions

### Compressed Extension (RV32C/RV64C)
16-bit instructions for common operations. Reduces code size 25-30%.

## ARMv8-A (AArch64)

### Registers
- **x0-x7**: arguments/results (x0-x7)
- **x8-x15**: caller-saved temporaries
- **x16-x17**: intra-procedure call temporaries (IP0, IP1)
- **x18**: platform register (reserved)
- **x19-x28**: callee-saved
- **x29 (fp)**: frame pointer
- **x30 (lr)**: link register
- **x31 (sp/zr)**: stack pointer / zero register

### Instruction Format
- Fixed 32-bit
- Consistent encoding: opcode in bits [31:24] or [27:21]
- Conditional execution (AArch32) / predication (AArch64 SVE)

### Key Features
- **NEON**: 128-bit SIMD
- **SVE/SVE2**: Scalable Vector Extension (variable length 128-2048 bits)
- **Pointer Authentication (PAC)**: Security feature
- **Branch Target Identification (BTI)**: Control-flow integrity

## x86-64 (AMD64 / Intel 64)

### Registers (16 GP + 16 XMM/YMM/ZMM)
- **RAX, RBX, RCX, RDX**: legacy
- **RSI, RDI**: source/dest index
- **RBP**: base pointer
- **RSP**: stack pointer
- **R8-R15**: additional GP registers
- **XMM0-15**: 128-bit SSE/AVX
- **YMM0-15**: 256-bit AVX2
- **ZMM0-31**: 512-bit AVX-512

### Instruction Encoding
- Variable length (1-15 bytes)
- Prefixes (REX, VEX, EVEX) extend encoding
- ModR/M byte for register/memory operands
- SIB byte for complex addressing

### Addressing Modes
```
[base + index*scale + disp]
```
Scale: 1, 2, 4, 8

### Key Extensions
- **SSE/SSE2/SSE3/SSSE3/SSE4**: 128-bit SIMD
- **AVX/AVX2**: 256-bit SIMD (VEX encoding)
- **AVX-512**: 512-bit SIMD (EVEX encoding)
- **BMI1/BMI2**: Bit manipulation
- **FMA**: Fused multiply-add
- **SHA/AES**: Cryptographic acceleration

## Calling Conventions

### RISC-V (RV64) / ARM64 / x86-64 Comparison

| Aspect | RISC-V | ARM64 | x86-64 (System V AMD64) |
|--------|--------|-------|-------------------------|
| **Arg registers** | a0-a7 (x10-x17) | x0-x7 | RDI, RSI, RDX, RCX, R8, R9 |
| **Return value** | a0-a1 (x10-x11) | x0-x1 | RAX, RDX |
| **Callee-saved** | s0-s11 (x8-x9, x18-x27) | x19-x28 | RBX, RBP, R12-R15 |
| **Stack alignment** | 16-byte | 16-byte | 16-byte |
| **Return address** | ra (x1) | lr (x30) | pushed on stack |

## Privilege Modes

### RISC-V
- **U-mode**: User applications
- **S-mode**: Supervisor (OS kernel)
- **M-mode**: Machine (firmware, highest)
- **H-mode**: Hypervisor (optional)

### ARMv8-A
- **EL0**: User
- **EL1**: OS Kernel
- **EL2**: Hypervisor
- **EL3**: Secure Monitor (TrustZone)

### x86-64
- **Ring 3**: User applications
- **Ring 0**: Kernel
- **Ring -1**: Hypervisor (VMX/SVM)
- **Ring -2**: SMM (System Management Mode)
- **Ring -3**: Intel ME / AMD PSP

## SIMD / Vector Extensions

| ISA | Extension | Register Width | Lanes |
|-----|-----------|----------------|-------|
| RISC-V | RVV (V) | Configurable (128-2048+) | Variable |
| ARM | NEON | 128-bit | 4×32, 8×16, 16×8 |
| ARM | SVE/SVE2 | 128-2048 bits | Variable |
| x86 | SSE | 128-bit | 4×32, 2×64 |
| x86 | AVX/AVX2 | 256-bit | 8×32, 4×64 |
| x86 | AVX-512 | 512-bit | 16×32, 8×64 |

## Source References

1. Patterson, Hennessy — *Computer Organization and Design*, RISC-V ed., 2020
2. ARM Architecture Reference Manual — ARMv8-A, ARMv9
3. Intel 64 and IA-32 Architectures Software Developer's Manual
4. RISC-V ISA Specification — https://riscv.org/specifications/
5. System V AMD64 ABI — https://github.com/hjl-tools/x86-psABI/wiki
