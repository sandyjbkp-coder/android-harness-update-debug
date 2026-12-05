# Memory Management

**Source**: Operating Systems: Three Easy Pieces (OSTEP), Ch. 13-18; Linux Kernel Documentation — mm/, memory.txt, overcommit-accounting; CS:APP Ch. 9; Linux Kernel Source — mm/  
**Official URL**: https://pages.cs.wisc.edu/~remzi/OSTEP/, https://www.kernel.org/doc/html/latest/core-api/, https://www.kernel.org/doc/html/latest/admin-guide/mm/  
**Applicable Version**: OSTEP (2018), Linux 6.x, POSIX.1-2017  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- Virtual Memory — VM, address space
- Physical Memory — RAM, physical address space
- Paging — Demand Paging
- Page Fault — Major Fault, Minor Fault
- Page Replacement — Eviction Policy, LRU, Clock, Second Chance
- TLB — Translation Lookaside Buffer
- Page Table — Page Table Entry (PTE), PML4, PDPT, PD, PT
- Working Set — Active pages
- OOM Killer — Out Of Memory Killer
- Swap — Swap Space, Swap Partition, Swap File
- Memory Overcommit — Overcommit
- NUMA — Non-Uniform Memory Access
- Huge Pages — Large Pages, 2 MB Pages, 1 GB Pages
- Page Cache — File Cache
- Anonymous Memory — Heap, Stack
- mmap — Memory Map, File Mapping
- mprotect — Memory Protection
- mlock — Memory Lock
- brk/sbrk — Heap Management
- Virtual Address — Linear Address
- Physical Address — Real Address
- Address Translation — Page Walk

## Definitions and Core Concepts

**Virtual Memory**: Abstraction giving each process the illusion of a large, private, contiguous address space. Maps virtual addresses to physical frames via page tables.

**Physical Memory**: Actual RAM hardware. Managed in fixed-size frames (typically 4 KB).

**Page**: Fixed-size block (4 KB standard, 2 MB/1 GB huge pages) of virtual memory.

**Page Frame**: Fixed-size block of physical memory.

**Page Table**: Data structure mapping virtual pages to physical frames. Stores PTEs with frame number + flags.

**Address Translation**: Virtual address → Page Table Walk → Physical Address.

## Address Space Layout (x86-64, Linux)

```
0x0000000000000000 ──────────────────────────
                    User Space (0x0000000000000000 - 0x00007fffffffffff)
                    ├── Text/Code (read-only, executable)
                    ├── Data (initialized globals)
                    ├── BSS (zero-initialized globals)
                    ├── Heap (grows up via brk/mmap)
                    ├── Shared Libraries (ld.so, libc, etc.)
                    ├── Stack (grows down)
                    └── Guard Pages / VDSO / vsyscall
0x00007fffffffffff ──────────────────────────
                    Kernel Space (0xffff800000000000 - 0xffffffffffffffff)
                    ├── Direct Mapping (physical memory map)
                    ├── Vmalloc Area (non-contiguous kernel allocations)
                    ├── Module Area (kernel modules)
                    ├── Fixed Mappings (early boot, ACPI)
                    └── Idle Thread Stacks
0xffffffffffffffff ──────────────────────────
```

## Virtual Memory Areas (VMAs)

Linux tracks process address space as list of `vm_area_struct`:

- **start, end**: Virtual address range
- **vm_flags**: VM_READ, VM_WRITE, VM_EXEC, VM_SHARED, VM_MAYSHARE, VM_IO, etc.
- **vm_file**: Backing file (NULL for anonymous)
- **vm_pgoff**: Offset into file
- **vm_ops**: File operations (fault, map, etc.)

View with: `cat /proc/<pid>/maps`

## Page Tables (x86-64, 4-Level)

```
Virtual Address (48-bit canonical):
  | 47..39 | 38..30 | 29..21 | 20..12 | 11..0 |
  | PML4   | PDPT   | PD     | PT     | Offset |

CR3 → PML4 → PDPT → PD → PT → Physical Frame
```

- Each level: 512 entries (9 bits), 8 bytes each
- Page size: 4 KB (12-bit offset)
- Huge pages: 2 MB (PD entries), 1 GB (PDPT entries)

**Page Table Entry (PTE) Flags**:
- **P** (Present): Page in memory
- **R/W** (Read/Write): Write permission
- **U/S** (User/Supervisor): User-mode access
- **PWT** (Page Write-Through): Write-through caching
- **PCD** (Cache Disable): Disable caching
- **A** (Accessed): Set on read/write
- **D** (Dirty): Set on write
- **PAT** (Page Attribute Table): Memory type
- **G** (Global): Not flushed on CR3 change
- **NX** (No Execute): Prevent code execution

## Address Translation

### TLB (Translation Lookaside Buffer)

- **L1 TLB**: ~64 entries, per-core, 4 KB pages
- **L2 TLB**: ~512-2048 entries, shared, supports 2 MB/1 GB
- **TLB Miss**: Hardware page walk (multi-level page tables)
- **TLB Shootdown**: IPI to flush TLB on other cores after PTE change

### Page Fault Handling

1. **CPU detects** missing PTE or protection violation
2. **Traps to kernel** page fault handler (`do_page_fault`)
3. **Find VMA** for faulting address
4. **Check permissions**: Read/write/execute vs fault type
5. **Handle**:
   - **Minor fault**: Page in memory but PTE not set (e.g., copy-on-write)
   - **Major fault**: Page not in memory → read from disk/swap
   - **Invalid**: No VMA or protection violation → SIGSEGV/SIGBUS
6. **Update PTE**, flush TLB, resume instruction

## Page Replacement Algorithms

### When Free Memory Low

- **Reclaimable pages**: Page cache, anonymous pages (if swap available)
- **Unreclaimable**: Kernel data, locked pages, mlocked, reserved

### LRU (Least Recently Used)

- Track page access order
- Evict least recently used
- **Implementation**: Active/Inactive lists (Linux)
  - **Active List**: Recently used, protected from reclaim
  - **Inactive List**: Candidates for reclaim
  - Page accessed → move to active list
  - Periodic scan: demote inactive, promote active

### Clock Algorithm (Second Chance)

- Circular buffer of pages
- Hand sweeps: if referenced bit set → clear, skip; else evict
- Linux approximates with active/inactive lists

### Working Set Model

- Track pages accessed in recent time window (Δ)
- Keep working set in memory
- Thrashing: Working set > physical memory → excessive paging

## Swap and Overcommit

### Swap Space

- **Swap Partition**: Dedicated block device
- **Swap File**: Regular file on filesystem
- **Priority**: Multiple swap areas with priorities
- **Swappiness** (`/proc/sys/vm/swappiness`): 0-200, aggressiveness of swapping anonymous pages

### Overcommit

Controlled by `/proc/sys/vm/overcommit_memory`:
- **0 (heuristic)**: Refuse obvious overcommits
- **1 (always)**: Always allow (useful for sparse allocations)
- **2 (strict)**: Refuse if commit > RAM + swap × ratio

`/proc/sys/vm/overcommit_ratio`: % of RAM allowed for overcommit (default 50%)

### OOM Killer

When memory exhausted and no reclaimable pages:
1. Select victim via `oom_score` (badness heuristic)
2. Kill process, free memory
3. Log: `Out of memory: Kill process <pid> (<name>)`

**OOM Score** (`/proc/<pid>/oom_score`, `oom_score_adj`):
- Based on: RSS, swap, CPU time, nice, capabilities, children
- Adjust with `oom_score_adj` (-1000 to +1000)
- `-1000` = disable OOM kill (e.g., systemd, sshd)

## Memory Allocation APIs

### User Space

```c
// Heap
void *malloc(size_t size);
void *calloc(size_t nmemb, size_t size);
void *realloc(void *ptr, size_t size);
void free(void *ptr);

// mmap: map file or anonymous memory
void *mmap(void *addr, size_t len, int prot, int flags, int fd, off_t offset);
int munmap(void *addr, size_t len);

// mprotect: change page permissions
int mprotect(void *addr, size_t len, int prot);

// mlock: lock pages in RAM
int mlock(const void *addr, size_t len);
int munlock(const void *addr, size_t len);

// brk/sbrk: legacy heap control
void *brk(void *addr);
void *sbrk(intptr_t increment);
```

### Kernel Space (Linux)

```c
// Page allocator
struct page *alloc_page(gfp_t gfp_mask);
struct page *alloc_pages(gfp_t gfp_mask, unsigned int order);
void __free_page(struct page *page);
void free_pages(struct page *page, unsigned int order);

// Slab allocator (object caching)
struct kmem_cache *kmem_cache_create(const char *name, size_t size,
                                     size_t align, unsigned long flags,
                                     void (*ctor)(void *));
void *kmem_cache_alloc(struct kmem_cache *cachep, gfp_t flags);
void kmem_cache_free(struct kmem_cache *cachep, void *objp);

// General allocators
void *kmalloc(size_t size, gfp_t flags);
void kfree(const void *objp);
void *vmalloc(unsigned long size);  // non-contiguous physical
void vfree(const void *addr);
```

### GFP Flags

- `GFP_KERNEL`: Can sleep, may reclaim (most common)
- `GFP_ATOMIC`: Cannot sleep, no reclaim (interrupt context)
- `GFP_HIGHUSER`: User-space allocations
- `GFP_DMA` / `GFP_DMA32`: DMA-able memory

## NUMA (Non-Uniform Memory Access)

- Multiple memory nodes, each with local CPU(s)
- Accessing local memory faster than remote
- **`numactl`**: Control memory policy
  - `--interleave=all`: Round-robin across nodes
  - `--preferred=node`: Prefer node, fallback
  - `--membind=nodes`: Restrict to nodes
- **`mbind()`**: Per-VMA policy
- **`get_mempolicy()`**: Query policy

## Memory Monitoring

```bash
# System-wide
free -h
cat /proc/meminfo
vmstat 1

# Per-process
cat /proc/<pid>/status  # VmRSS, VmSize, VmSwap
cat /proc/<pid>/smaps   # Detailed per-VMA
cat /proc/<pid>/smaps_rollup  # Summary (Linux 5.15+)

# OOM info
dmesg | grep -i "out of memory"
cat /proc/<pid>/oom_score
echo -1000 > /proc/<pid>/oom_score_adj  # Disable OOM kill
```

## Performance Tuning

- **Huge Pages**: 2 MB / 1 GB pages reduce TLB misses
  - `echo always > /sys/kernel/mm/transparent_hugepage/enabled`
  - Explicit: `mmap(..., MAP_HUGETLB, ...)`
- **Transparent Huge Pages (THP)**: Automatic promotion
- **Page Cache Tuning**: `vm.dirty_ratio`, `vm.dirty_background_ratio`
- **Swappiness**: Lower for latency-sensitive workloads
- **Overcommit**: Adjust for containerized workloads
- **Zone Reclaim**: `vm.zone_reclaim_mode` for NUMA

## Source References

1. OSTEP — *Operating Systems: Three Easy Pieces*, Ch. 13-18 (Virtual Memory, Paging, Swapping, Page Replacement)
2. Linux Kernel Documentation — `mm/`, `admin-guide/mm/`, `core-api/`
3. CS:APP — *Computer Systems: A Programmer's Perspective*, Ch. 9 (Virtual Memory)
4. Linux Kernel Source — `mm/`, `include/linux/mm.h`
5. `man 2 mmap`, `man 2 mprotect`, `man 2 mlock`, `man 5 proc`
