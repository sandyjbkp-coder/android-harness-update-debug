# Memory Hierarchy

**Source**: *Computer Systems: A Programmer's Perspective* (CS:APP, 3rd ed.), Ch. 6; Patterson & Hennessy — *Computer Organization and Design*; Intel/AMD Optimization Manuals  
**Official URL**: https://csapp.cs.cmu.edu/, https://www.intel.com/content/www/us/en/developer/articles/technical/intel-sdm.html  
**Applicable Version**: CS:APP 3rd ed. (2015)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Science Fundamentals

## Terminology and Search Aliases

- Cache — CPU cache, L1, L2, L3 cache
- L1 cache — Level 1 cache, L1I (instruction), L1D (data)
- L2 cache — Level 2 cache, mid-level cache
- L3 cache — Level 3 cache, last-level cache, LLC
- TLB — Translation Lookaside Buffer, page table cache
- Page table — Virtual to physical address mapping
- Virtual memory — Address translation, paging
- Page fault — Major fault, minor fault
- Cache line — Cache block, typically 64 bytes
- Cache hit — Data found in cache
- Cache miss — Data not in cache (compulsory, capacity, conflict)
- Write-through — Write to cache and memory
- Write-back — Write to cache only, dirty bit
- Write-allocate — Load on write miss
- No-write-allocate — Write around cache
- Spatial locality — Nearby memory accessed
- Temporal locality — Same memory accessed repeatedly
- Working set — Active memory pages
- Cache associativity — Direct-mapped, set-associative, fully-associative
- Cache eviction — LRU, pseudo-LRU, random, FIFO

## Definitions and Fundamental Principles

**Memory Hierarchy**: Multi-level storage system exploiting locality to bridge CPU speed and main memory latency.

**Locality Principle**: Programs access a small portion of memory at any time.
- **Temporal locality**: Recently accessed items likely accessed again soon
- **Spatial locality**: Items near recently accessed items likely accessed soon

## Memory Hierarchy Levels

| Level | Technology | Access Time | Capacity | Cost/Byte |
|-------|------------|-------------|----------|-----------|
| Registers | SRAM (flip-flops) | 0 cycles | < 1 KB | Highest |
| L1 Cache | SRAM | 1-4 cycles | 32-128 KB | High |
| L2 Cache | SRAM | 10-20 cycles | 256 KB - 2 MB | Medium |
| L3 Cache | SRAM | 30-50 cycles | 2-64 MB | Lower |
| Main Memory | DRAM | 100-300 cycles | 4-256 GB | Low |
| Storage | SSD/HDD | 10⁴-10⁷ cycles | TB-PB | Lowest |

## Cache Organization

### Address Partitioning

For a cache with C bytes, block size B bytes, associativity A ways:
- Number of sets: S = C / (B × A)
- Address bits: tag | set index | block offset
- Block offset bits: log₂(B)
- Set index bits: log₂(S)
- Tag bits: remaining

### Associativity Types

**Direct-mapped (A = 1)**: Each block maps to exactly one set.
- Simple, fast, but conflict misses

**Set-associative (A = 2, 4, 8, 16)**: Each set holds A blocks.
- Balance of hit rate and complexity
- Common: 4-way, 8-way, 16-way

**Fully-associative (A = S)**: Any block in any set.
- Best hit rate, expensive search (CAM)

### Replacement Policies

- **LRU (Least Recently Used)**: Evict least recently accessed
- **Pseudo-LRU (Tree-LRU)**: Approximation for high associativity
- **Random**: Simple, decent average case
- **FIFO**: First In First Out
- **LFU (Least Frequently Used)**: Track access counts

### Write Policies

**Write-through**: Write to cache AND next level. Simpler consistency, more traffic.

**Write-back**: Write to cache only; set dirty bit. Write to next level on eviction. Less traffic, more complex.

**Write-allocate**: On write miss, load block into cache then write.

**No-write-allocate (Write-around)**: On write miss, write directly to next level.

## Translation Lookaside Buffer (TLB)

**Purpose**: Cache for virtual-to-physical page translations.

| TLB Level | Entries | Associativity | Page Sizes |
|-----------|---------|---------------|------------|
| L1 TLB (data) | 64-128 | 4-way | 4 KB, 2 MB, 1 GB |
| L1 TLB (inst) | 64-128 | 4-way | 4 KB, 2 MB |
| L2 TLB | 512-2048 | 4-8 way | 4 KB, 2 MB, 1 GB |

**TLB Miss**: Hardware page walk (multi-level page tables). Cost: ~100-200 cycles.

## Virtual Memory

### Paging

- **Page**: Fixed-size block (typically 4 KB, also 2 MB huge pages, 1 GB giant pages)
- **Page Table**: Maps virtual page number → physical frame number
- **Page Table Entry (PTE)**: Physical frame + flags (present, read/write, user/supervisor, accessed, dirty)

### Multi-level Page Tables (x86-64, 4-level)

```
CR3 (PML4) → PML4E → PDPE → PDE → PTE → Physical Page
```

- 4 KB pages: 9 bits each level (512 entries), 12-bit offset
- 2 MB pages: PML4 → PDP → PD (2 MB page)
- 1 GB pages: PML4 → PDP (1 GB page)

### Page Fault Handling

1. CPU traps to OS page fault handler
2. OS checks if access valid (VMA check)
3. If valid: allocate physical frame, update PTE, resume
4. If invalid: send SIGSEGV / kill process

## Cache Miss Types

1. **Compulsory (Cold) Miss**: First access to block. Unavoidable without prefetching.
2. **Capacity Miss**: Working set > cache size. Fixed by larger cache.
3. **Conflict Miss**: Multiple blocks map to same set. Fixed by higher associativity.

## Cache Performance Metrics

| Metric | Formula |
|--------|---------|
| Hit Rate | hits / (hits + misses) |
| Miss Rate | misses / (hits + misses) |
| Average Memory Access Time (AMAT) | hit_time + miss_rate × miss_penalty |
| Miss Penalty | cycles to fetch from next level |

## Optimization Techniques

- **Loop tiling/blocking**: Fit working set in cache
- **Array padding**: Reduce conflict misses
- **Prefetching**: Hardware or software prefetch
- **Structure of Arrays (SoA)**: Better spatial locality
- **Cache-aware algorithms**: Tiled matrix multiply, blocked algorithms

## Source References

1. CS:APP — *Computer Systems: A Programmer's Perspective*, 3rd ed., Pearson, 2015, Ch. 6
2. Patterson, Hennessy — *Computer Organization and Design*, RISC-V ed., 2020, Ch. 5
3. Intel 64 and IA-32 Architectures Optimization Reference Manual
4. AMD Processor Programming Reference
