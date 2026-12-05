# Scheduling

**Source**: Operating Systems: Three Easy Pieces (OSTEP), Ch. 7-10; Linux Kernel Documentation — scheduler/, sched-design-CFS.txt; Linux Kernel Source — kernel/sched/; POSIX.1-2017  
**Official URL**: https://pages.cs.wisc.edu/~remzi/OSTEP/, https://www.kernel.org/doc/html/latest/core-api/, https://pubs.opengroup.org/onlinepubs/9699919799/  
**Applicable Version**: OSTEP (2018), Linux 6.x, POSIX.1-2017  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- CFS — Completely Fair Scheduler
- Scheduler — Process Scheduler, CPU Scheduler
- Timeslice — Time Quantum, Time Slice
- Preemption — Preemptive Scheduling
- Priority — Nice Value, Real-time Priority
- Run Queue — Runqueue, RQ
- Load Balancing — Task Migration
- NUMA Scheduling — Non-Uniform Memory Access Scheduling
- Real-time Scheduling — RT Scheduling, SCHED_FIFO, SCHED_RR
- SCHED_OTHER — Normal Scheduling
- SCHED_BATCH — Batch Scheduling
- SCHED_IDLE — Idle Scheduling
- vruntime — Virtual Runtime
- Nice Value — Niceness
- CPU Affinity — Task Affinity
- CPU Isolation — Isolated CPUs
- PELT — Per-Entity Load Tracking
- Wakeup Preemption — Preemption on Wakeup
- SCHED_DEADLINE — EDF Scheduling
- BPF Scheduler — eBPF Scheduler Extensions

## Definitions and Core Concepts

**Scheduler**: Kernel subsystem deciding which thread runs on which CPU and for how long.

**Goals**:
- **Throughput**: Maximize completed work per unit time
- **Latency**: Minimize response time for interactive tasks
- **Fairness**: Proportional CPU share among tasks
- **Efficiency**: Minimize overhead, maximize CPU utilization
- **Real-time guarantees**: Meet deadlines for RT tasks

## Scheduling Policies (Linux)

### SCHED_OTHER (CFS) — Default

**CFS (Completely Fair Scheduler)**: Weighted fair queuing using virtual runtime (vruntime).

- **vruntime**: Virtual time a task has consumed; increments with actual runtime weighted by nice value
- **Red-Black Tree**: Tasks ordered by vruntime; leftmost = next to run
- **Target Latency**: Time period over which all tasks should run once (default ~6-12 ms)
- **Min Granularity**: Minimum time slice before preemption (default ~0.75-1 ms)

**Nice Value** (-20 to +19):
- **-20**: Highest priority (lowest vruntime growth)
- **0**: Default
- **+19**: Lowest priority (highest vruntime growth)
- Weight: `1024 / (1.25 ^ nice)`

**CFS Parameters** (`/proc/sys/kernel/sched_*`):
- `sched_latency_ns`: Target latency (default 6-12ms)
- `sched_min_granularity_ns`: Min time slice (default ~0.75ms)
- `sched_wakeup_granularity_ns`: Wakeup preemption threshold
- `sched_child_runs_first`: New child runs before parent

### Real-Time Scheduling

**SCHED_FIFO** (First In, First Out):
- Fixed priority (1-99, 99 highest)
- Runs until blocks or yields
- No time slice; preempts lower priority

**SCHED_RR** (Round Robin):
- Same as FIFO but with time slice
- Threads of same priority share CPU in round-robin

**SCHED_DEADLINE** (EDF - Earliest Deadline First):
- Parameters: runtime, deadline, period
- EDF scheduling with admission control
- Used for real-time periodic tasks

### Other Policies

**SCHED_BATCH**: Non-interactive batch jobs; lower preemption priority

**SCHED_IDLE**: Lowest priority; runs only when CPU idle

## Scheduler Data Structures

### Task Struct (Simplified)

```c
struct task_struct {
    pid_t pid;
    int prio;              // static priority (nice)
    int static_prio;
    int normal_prio;
    int rt_priority;       // real-time priority (1-99)
    int policy;            // SCHED_OTHER, SCHED_FIFO, etc.
    
    // CFS
    struct sched_entity se;
    u64 vruntime;
    u64 runtime;
    u64 deadline;          // SCHED_DEADLINE
    
    // Scheduling
    int on_rq;             // on runqueue
    struct rq *rq;         // runqueue
    int on_cpu;            // currently running
    int cpu;               // current CPU
    int prev_cpu;          // previous CPU (for cache affinity)
    
    // Load tracking
    struct sched_avg avg;
    u64 last_wakeup;
};
```

### Sched Entity (CFS)

```c
struct sched_entity {
    struct rb_node run_node;     // red-black tree node
    u64 vruntime;
    u64 exec_start;
    u64 sum_exec_runtime;
    u64 prev_sum_exec_runtime;
    u64 nr_migrations;
    struct sched_avg avg;        // PELT load tracking
    struct cfs_rq *cfs_rq;       // CFS runqueue
    struct cfs_rq *my_q;         // group scheduling
};
```

## Runqueue

**Per-CPU Runqueue** (`struct rq`):
- `cfs_rq`: CFS tasks (red-black tree by vruntime)
- `rt_rq`: Real-time tasks (priority arrays)
- `dl_rq`: Deadline tasks
- `idle`: Idle task
- `curr`: Currently running task
- `nr_running`: Number of runnable tasks

## Load Balancing

**Per-Entity Load Tracking (PELT)**: Exponential moving average of task utilization.

```c
struct sched_avg {
    u64 last_update_time;
    u64 load_avg;
    u64 runnable_avg;
    u64 util_avg;
    u64 last_runnable_update;
};
```

**Load Balancing**:
- **Periodic**: Periodic check (softirq) to migrate tasks
- **Idle Balance**: When CPU goes idle, pull tasks
- **Wakeup Balance**: On wakeup, choose least loaded CPU
- **NUMA Balance**: Migrate tasks toward memory node

**Load Balancing Domains**: Hierarchy of CPU groups
- **MC (Multi-core)**: Hyperthread siblings
- **DIE**: Physical cores
- **SOCKET**: CPU socket
- **NUMA**: NUMA node
- **ALL**: All CPUs

## CPU Affinity and Isolation

### CPU Affinity

```c
int sched_setaffinity(pid_t pid, size_t cpusetsize, const cpu_set_t *mask);
int sched_getaffinity(pid_t pid, size_t cpusetsize, cpu_set_t *mask);
```

```c
cpu_set_t mask;
CPU_ZERO(&mask);
CPU_SET(0, &mask);  // CPU 0
CPU_SET(1, &mask);  // CPU 1
sched_setaffinity(0, sizeof(mask), &mask);
```

### CPU Isolation (Boot Parameter)

```
isolcpus=2,3,4-7    # Isolate CPUs from general scheduler
```

- Isolated CPUs excluded from load balancing
- Tasks must be explicitly pinned to isolated CPUs
- Used for real-time, HPC, low-latency workloads

### cpuset (cgroup v1/v2)

```bash
echo 0-3 > /sys/fs/cgroup/cpuset/cpuset.cpus
echo 0 > /sys/fs/cgroup/cpuset/cpuset.mems
echo $$ > /sys/fs/cgroup/cpuset/cgroup.procs
```

## Preemption

### Preemption Models (Kernel Config)

- **CONFIG_PREEMPT_NONE**: Voluntary preemption only (server)
- **CONFIG_PREEMPT_VOLUNTARY**: Low-latency desktop
- **CONFIG_PREEMPT**: Preemptible kernel (low-latency)
- **CONFIG_PREEMPT_RT**: Real-time (full preemption, PREEMPT_RT patch)

### Preemption Points

- **Explicit**: `cond_resched()`, `might_resched()`
- **Interrupt return**: Return from interrupt handler
- **System call return**: After syscall completion
- **Wakeup preemption**: Higher priority task woken

## Real-Time Considerations

### Priority Inversion

High-priority thread waits for lock held by low-priority thread.

**Priority Inheritance** (Linux mutexes):
- Low-priority lock holder temporarily inherits high priority
- Automatically applied to `pthread_mutex_t` with `PTHREAD_PRIO_INHERIT`

```c
pthread_mutexattr_t attr;
pthread_mutexattr_init(&attr);
pthread_mutexattr_setprotocol(&attr, PTHREAD_PRIO_INHERIT);
pthread_mutex_init(&mutex, &attr);
```

### Priority Ceiling

Protocol: Task holding lock inherits ceiling priority of all locks it may acquire.

## Scheduler Tuning

### sysctl Parameters

```bash
# CFS
sysctl -w kernel.sched_latency_ns=6000000
sysctl -w kernel.sched_min_granularity_ns=750000
sysctl -w kernel.sched_wakeup_granularity_ns=1000000

# RT
sysctl -w kernel.sched_rt_runtime_us=950000
sysctl -w kernel.sched_rt_period_us=1000000

# Load balancing
sysctl -w kernel.sched_migration_cost_ns=500000
```

### cgroup v2 CPU Controller

```bash
echo 100000 50000 > /sys/fs/cgroup/cpu.max  # 100ms period, 50ms quota (50% CPU)
echo 100000 > /sys/fs/cgroup/cpu.weight   # relative weight (default 100)
```

## BPF Scheduler (Linux 6.6+)

- eBPF programs implementing scheduling logic
- `struct bpf_sched_ops`: Custom scheduling logic
- Allows custom policies without kernel rebuild

## Performance Analysis

```bash
# Scheduler stats
cat /proc/schedstat
cat /proc/<pid>/sched
cat /proc/<pid>/schedstat

# Trace
perf sched record
perf sched latency
perf sched map

# Tracepoints
trace-cmd record -e sched_switch,sched_wakeup
trace-cmd report
```

## Source References

1. OSTEP — *Operating Systems: Three Easy Pieces*, Ch. 7-10 (Scheduling, MLFQ, Proportional Share, Multiprocessor)
2. Linux Kernel Documentation — `scheduler/`, `sched-design-CFS.txt`, `sched-nice-design.txt`
3. Linux Kernel Source — `kernel/sched/`
4. POSIX.1-2017 — Process Scheduling (`sched_setscheduler`, `sched_setaffinity`)
5. `man 7 sched`, `man 2 sched_setaffinity`, `man 2 sched_setscheduler`
