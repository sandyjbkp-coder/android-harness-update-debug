# Linux Kernel Architecture

**Source**: Linux Kernel Documentation — kernel-architecture/, driver-api/, core-api/; Linux Kernel Source — init/, kernel/, mm/, fs/, net/, ipc/; "Linux Kernel Development" (Love); "Understanding the Linux Kernel" (Bovet & Cesati)  
**Official URL**: https://www.kernel.org/doc/html/latest/, https://www.kernel.org/doc/html/latest/arch/, https://elixir.bootlin.com/linux/latest/source  
**Applicable Version**: Linux 6.x (2024)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- Linux Kernel — Kernel, Monolithic Kernel
- Kernel Space — Ring 0, Privileged Mode
- User Space — Ring 3, Unprivileged Mode
- System Call — Syscall, Syscall Interface
- Kernel Module — Loadable Kernel Module, LKM
- Init Process — PID 1, systemd
- Kernel Thread — kthread
- Workqueue — Deferred Work, Bottom Half
- Softirq — Software Interrupt
- Tasklet — Lightweight Bottom Half
- Interrupt Handler — IRQ Handler, Top Half
- Timer — High-Resolution Timer, HRTimer
- RCU — Read-Copy-Update
- VFS — Virtual File System
- Block Layer — Request Queue, I/O Scheduler
- Network Stack — Socket, sk_buff, Netfilter
- Kconfig — Kernel Configuration
- Kbuild — Kernel Build System
- Oops — Kernel Crash Dump
- Panic — Kernel Panic
- Kdump — Crash Dump Capture
- Kprobes — Kernel Probes
- Ftrace — Kernel Tracing
- eBPF — Extended Berkeley Packet Filter
- Kconfig — Kernel Config
- defconfig — Default Configuration

## Definitions and Core Concepts

The Linux kernel is a **monolithic kernel** — core functionality (scheduler, memory management, filesystems, drivers) runs in kernel space (Ring 0) with full hardware access. Unlike microkernels, services run in same address space for performance.

**Key Design Principles**:
- Everything is a file (VFS abstraction)
- Modular: loadable kernel modules (LKM)
- Preemptible (configurable: PREEMPT_NONE, VOLUNTARY, PREEMPT, PREEMPT_RT)
- SMP (Symmetric Multi-Processing) support
- NUMA aware
- Portable: runs on x86, ARM, RISC-V, PowerPC, s390, etc.

## Kernel Architecture Layers

```
┌─────────────────────────────────────┐
│         User Space (Ring 3)         │
│  glibc / musl / bionic (libc)       │
│  System Call Wrapper (syscall())    │
├─────────────────────────────────────┤
│     System Call Interface           │
│  arch/.../entry/ (entry_SYSCALL_64) │
├─────────────────────────────────────┤
│         Kernel Space (Ring 0)       │
│  ┌─────────────────────────────────┐│
│  │ Core Kernel Subsystems          ││
│  │  ├── Scheduler (kernel/sched/)  ││
│  │  ├── Memory Management (mm/)    ││
│  │  ├── VFS (fs/)                  ││
│  │  ├── Network Stack (net/)       ││
│  │  ├── IPC (ipc/)                 ││
│  │  ├── Block Layer (block/)       ││
│  │  └── Device Drivers (drivers/)  ││
│  ├─────────────────────────────────┤│
│  │ Architecture-Specific Code      ││
│  │  arch/x86/, arch/arm64/, etc.   ││
│  └─────────────────────────────────┘│
└─────────────────────────────────────┘
```

## Kernel Initialization

### Boot Sequence

1. **Bootloader** (GRUB, U-Boot) loads kernel + initramfs
2. **Early Initialization** (`start_kernel()`):
   - Setup CPU, memory, page tables
   - Initialize lockdep, RCU, tracing
   - Start init task (PID 0 → PID 1)
3. **Rest of init**:
   - Initialize subsystems (scheduler, memory, VFS, etc.)
   - Mount root filesystem
   - Execute `/sbin/init` (systemd)

### Kernel Command Line Parameters

```
/proc/cmdline
```
Examples:
- `quiet splash` — suppress messages
- `init=/bin/bash` — custom init
- `root=/dev/sda1` — root device
- `systemd.unit=emergency.target` — emergency mode

## Core Subsystems

### 1. Process Management (`kernel/sched/`, `kernel/fork.c`)

- **Task Struct** (`struct task_struct`): Complete process/thread state
- **Scheduler** (CFS, RT, Deadline): See `scheduling.md`
- **Process Creation**: `fork()`, `vfork()`, `clone()`, `copy_process()`
- **Signals**: `signal.c`, `signal.h` — delivery, handling, queues

### 2. Memory Management (`mm/`)

- **Page Allocator**: Buddy system (`page_alloc.c`)
- **Slab Allocator**: `slab.h`, `kmem_cache` — object caches
- **vmalloc**: Non-contiguous virtual allocations
- **Page Cache**: File-backed pages (`filemap.c`)
- **Swap**: `swapfile.c`, `swap_state.c`
- **TLB Management**: `tlb.c`, `pgtable.c`
- **NUMA**: `mmzone.c`, `mempolicy.c`

### 3. Virtual File System (VFS) (`fs/`)

- **Superblock**: `super_block` — mounted filesystem instance
- **Inode**: `inode` — file metadata
- **Dentry**: `dentry` — directory entry cache
- **File**: `file` — open file instance
- **Filesystem Registration**: `register_filesystem()`
- **Mount**: `mount()`, `vfs_mount()`, `kern_mount()`

Major Filesystems: ext4, XFS, Btrfs, F2FS, FAT, NTFS, FUSE

### 4. Network Stack (`net/`)

- **Socket Layer**: `socket.c`, `inet_connection_sock.c`
- **Protocol Layers**: IPv4 (`ipv4/`), IPv6 (`ipv6/`), TCP (`tcp.c`), UDP (`udp.c`)
- **Packet Processing**: `sk_buff` (socket buffer), NAPI (polling)
- **Netfilter**: `netfilter/` — firewall, NAT, connection tracking
- **Netlink**: `netlink/` — kernel-userspace communication

### 5. Block I/O Layer (`block/`)

- **Request Queue**: `blk-mq.c` — multi-queue block layer
- **I/O Schedulers**: `bfq`, `kyber`, `none` (NVMe), `deadline` (legacy)
- **Bio**: `bio` structure — I/O request
- **Request**: `request` — composed of bios
- **Device Mapper**: `dm-*.c` — LVM, crypt, thin provisioning

### 6. Device Drivers (`drivers/`)

- **Character Devices**: `char/` — serial, tty, input
- **Block Devices**: `block/` — SCSI, NVMe, virtio-blk
- **Network Devices**: `net/` — Ethernet, WiFi, virtual
- **Platform/Bus**: `platform/`, `pci/`, `usb/`, `i2c/`, `spi/`
- **Driver Model**: `driver/` — bus, device, driver, class

## Kernel Threads and Work Deferral

### Kernel Threads (`kthread.c`)

```c
struct task_struct *kthread_create(threadfn, data, name);
struct task_struct *kthread_run(threadfn, data, name);
```

Examples: `ksoftirqd`, `kworker`, `kcompactd`, `kswapd`, `khugepaged`, `oom_reaper`

### Bottom Halves (Deferred Work)

| Mechanism | Use Case | Context |
|-----------|----------|---------|
| **Softirq** | High-frequency, per-CPU | Softirq context (no sleep) |
| **Tasklet** | Built on softirq, serialized | Softirq context |
| **Workqueue** | General deferred work | Process context (can sleep) |
| **Timer** | Time-based | Softirq/process context |

```c
// Workqueue
DECLARE_WORK(work, work_fn);
schedule_work(&work);  // schedule on system wq

// Timer
struct timer_list timer;
timer_setup(&timer, callback, 0);
mod_timer(&timer, jiffies + HZ);
```

### RCU (Read-Copy-Update)

- **Read-side**: `rcu_read_lock()` / `rcu_read_unlock()` — no locks, no cache misses
- **Update-side**: `synchronize_rcu()` — wait for grace period
- **Callback**: `call_rcu()` — async reclamation

```c
rcu_read_lock();
p = rcu_dereference(ptr);
use(p);
rcu_read_unlock();

// Update
new = alloc();
rcu_assign_pointer(ptr, new);
synchronize_rcu();  // wait for readers
free(old);
```

## Interrupt Handling

### Top Half / Bottom Half

```
Interrupt → Top Half (IRQ Handler)
              │
              ▼
         Acknowledge hardware
              │
              ▼
         Queue Bottom Half
              │
              ▼
         Return from interrupt
              │
              ▼
         Bottom Half executes
         (Softirq / Tasklet / Workqueue)
```

```c
// IRQ Handler (Top Half)
irqreturn_t handler(int irq, void *dev_id) {
    // minimal work, acknowledge HW
    tasklet_schedule(&tasklet);  // or raise_softirq()
    return IRQ_HANDLED;
}

// Tasklet (Bottom Half)
void tasklet_fn(unsigned long data) {
    // process data
}
```

### Interrupt Management

- `/proc/interrupts` — per-CPU IRQ counts
- `/proc/irq/` — affinity, smp_affinity
- `irq_affinity` — CPU affinity for IRQs
- `IRQF_SHARED` — shared interrupt lines

## Kernel Configuration and Build

### Kconfig

- Menu-based configuration (`make menuconfig`)
- Symbols: `CONFIG_*` (bool, tristate, string, int)
- Dependencies: `depends on`, `select`, `imply`

### Build System (Kbuild)

```
make defconfig      # default config
make menuconfig     # interactive
make -j$(nproc)     # build
make modules_install
make install
```

### Kernel Modules

```c
// Module boilerplate
#include <linux/module.h>
#include <linux/kernel.h>
#include <linux/init.h>

static int __init my_init(void) { pr_info("Hello\n"); return 0; }
static void __exit my_exit(void) { pr_info("Goodbye\n"); }

module_init(my_init);
module_exit(my_exit);
MODULE_LICENSE("GPL");
MODULE_AUTHOR("Author");
MODULE_DESCRIPTION("Description");
```

```bash
make -C /lib/modules/$(uname -r)/build M=$PWD modules
insmod mymodule.ko
rmmod mymodule
lsmod
modinfo mymodule.ko
```

## Kernel Debugging and Tracing

### Oops and Panic

- **Oops**: Recoverable kernel error (prints stack trace)
- **Panic**: Unrecoverable — system halts
- **Kdump / Kexec**: Capture crash dump (`crash` utility)

### Ftrace (Function Tracer)

```bash
# Enable tracing
echo 1 > /sys/kernel/debug/tracing/tracing_on
echo function > /sys/kernel/debug/tracing/current_tracer
echo schedule > /sys/kernel/debug/tracing/set_ftrace_filter

cat /sys/kernel/debug/tracing/trace
```

### Kprobes / Uprobes

```bash
# Kprobe (kernel)
echo 'p:sched_switch' > /sys/kernel/debug/tracing/kprobe_events

# Uprobe (userspace)
echo 'p:/lib/x86_64-linux-gnu/libc.so.6:malloc' > /sys/kernel/debug/tracing/uprobe_events
```

### eBPF (Extended Berkeley Packet Filter)

- Safe, verifiable bytecode running in kernel
- Programs: XDP, tc, cgroup, kprobe, uprobe, tracepoint
- Maps: key-value stores for state
- Tools: `bpftrace`, `bcc`, `cilium/ebpf`

```c
// eBPF program (example: trace execve)
SEC("tracepoint/syscalls/sys_enter_execve")
int trace_execve(struct trace_event_raw_sys_enter *ctx) {
    bpf_trace_printk("execve: %s\\n", ctx->args[0]);
    return 0;
}
```

## Kernel Debugging Tools

| Tool | Purpose |
|------|---------|
| `dmesg` | Kernel log buffer |
| `journalctl -k` | Systemd journal kernel messages |
| `kdump` / `crash` | Post-mortem analysis |
| `ftrace` | Function/latency tracing |
| `perf` | Performance profiling |
| `bpfcc` / `bpftrace` | eBPF-based tracing |
| `kgdb` | Kernel GDB stub |
| `kdb` | Built-in kernel debugger |

## Source References

1. Linux Kernel Documentation — https://www.kernel.org/doc/html/latest/
2. Love — *Linux Kernel Development*, 3rd ed., 2010
3. Bovet, Cesati — *Understanding the Linux Kernel*, 3rd ed., 2005
4. Linux Kernel Source — https://elixir.bootlin.com/linux/latest/source
4. `man 7 signal`, `man 2 fork`, `man 2 mmap`, `man 2 clone`
