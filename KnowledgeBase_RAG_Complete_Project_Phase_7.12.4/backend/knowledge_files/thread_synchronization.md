# Thread Synchronization

**Source**: Operating Systems: Three Easy Pieces (OSTEP), Ch. 26-30; Linux Kernel Documentation — mutex, semaphore, futex; POSIX Threads (pthreads) — IEEE Std 1003.1c-1995; Linux Kernel Source — kernel/locking/  
**Official URL**: https://pages.cs.wisc.edu/~remzi/OSTEP/, https://www.kernel.org/doc/html/latest/core-api/, https://pubs.opengroup.org/onlinepubs/9699919799/  
**Applicable Version**: OSTEP (2018), Linux 6.x, POSIX.1-2017  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- Mutex — Mutual Exclusion Lock
- Semaphore — Counting Semaphore, Binary Semaphore
- Condition Variable — CV, condvar
- Deadlock — Circular Wait
- Mutex vs Semaphore — Lock vs Signaling Primitive
- pthread_mutex_t — POSIX Mutex
- pthread_cond_t — POSIX Condition Variable
- sem_t — POSIX Semaphore
- Futex — Fast Userspace Mutex
- Spinlock — Busy-wait Lock
- Reader-Writer Lock — RWLock, Shared-Exclusive Lock
- Critical Section — Protected Code Region
- Race Condition — Data Race
- Thread Safety — Reentrancy

## Definitions and Core Concepts

**Thread**: Lightweight execution unit within a process sharing address space, file descriptors, and signal handlers, but with separate stack, registers, and program counter.

**Critical Section**: Code section accessing shared resources that must execute atomically.

**Race Condition**: Multiple threads access shared data concurrently; at least one modifies it; result depends on execution timing.

**Thread Safety**: Code behaves correctly when accessed by multiple threads simultaneously without external synchronization.

## Synchronization Primitives

### Mutex (Mutual Exclusion Lock)

**Purpose**: Ensure only one thread executes a critical section at a time.

**Operations**:
- `lock()`: Acquire lock; block if already held
- `unlock()`: Release lock; wake waiting thread
- `trylock()`: Attempt lock; return immediately if busy

**POSIX API**:
```c
pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;
pthread_mutex_lock(&mutex);
// critical section
pthread_mutex_unlock(&mutex);
```

**Mutex Types** (POSIX):
- `PTHREAD_MUTEX_NORMAL`: Default, no deadlock detection
- `PTHREAD_MUTEX_ERRORCHECK`: Detect self-deadlock (EDEADLK)
- `PTHREAD_MUTEX_RECURSIVE`: Same thread can lock multiple times
- `PTHREAD_MUTEX_DEFAULT`: Implementation-defined (usually normal)

**Attributes**:
```c
pthread_mutexattr_t attr;
pthread_mutexattr_init(&attr);
pthread_mutexattr_settype(&attr, PTHREAD_MUTEX_ERRORCHECK);
pthread_mutexattr_setrobust(&attr, PTHREAD_MUTEX_ROBUST);
pthread_mutex_init(&mutex, &attr);
```

### Semaphore

**Purpose**: Synchronize access to a resource pool; coordinate producer/consumer.

**Counting Semaphore**: Integer value ≥ 0; tracks available resources.

**Operations**:
- `wait()` / `P()` / `down()`: Decrement; block if value becomes negative
- `post()` / `V()` / `up()`: Increment; wake one waiting thread

**Binary Semaphore**: Value 0 or 1; similar to mutex but no ownership.

**POSIX API**:
```c
sem_t sem;
sem_init(&sem, 0, initial_value);  // 0 = thread-shared, >0 = process-shared
sem_wait(&sem);   // P()
sem_post(&sem);   // V()
sem_destroy(&sem);
```

**Named Semaphores** (process-shared):
```c
sem_t *sem = sem_open("/my_sem", O_CREAT, 0644, 1);
sem_wait(sem);
sem_post(sem);
sem_close(sem);
sem_unlink("/my_sem");
```

### Condition Variable

**Purpose**: Wait for a condition to become true; used with mutex.

**Operations**:
- `wait()`: Atomically unlock mutex and wait; re-lock on wake
- `signal()` / `notify_one()`: Wake one waiting thread
- `broadcast()` / `notify_all()`: Wake all waiting threads

**POSIX API**:
```c
pthread_cond_t cond = PTHREAD_COND_INITIALIZER;
pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;

pthread_mutex_lock(&mutex);
while (!condition) {
    pthread_cond_wait(&cond, &mutex);  // unlock mutex, wait, re-lock
}
// condition is true
pthread_mutex_unlock(&mutex);

// Signal from another thread:
pthread_mutex_lock(&mutex);
condition = true;
pthread_cond_signal(&cond);  // or broadcast
pthread_mutex_unlock(&mutex);
```

**Timed Wait**:
```c
struct timespec ts;
clock_gettime(CLOCK_REALTIME, &ts);
ts.tv_sec += 5;  // 5 second timeout
pthread_cond_timedwait(&cond, &mutex, &ts);  // returns ETIMEDOUT on timeout
```

## Deadlock

**Deadlock**: Two or more threads blocked forever, each waiting for a resource held by another.

**Four Necessary Conditions** (Coffman):
1. **Mutual Exclusion**: Resource held exclusively
2. **Hold and Wait**: Thread holds resource while waiting for another
3. **No Preemption**: Resources cannot be forcibly taken
4. **Circular Wait**: Cycle of threads each waiting for next's resource

**Deadlock Prevention**:
- **Eliminate Hold and Wait**: Acquire all locks at once (lock ordering)
- **Eliminate No Preemption**: Allow lock preemption (try-lock with backoff)
- **Eliminate Circular Wait**: Enforce global lock ordering

**Deadlock Avoidance**:
- **Banker's Algorithm**: Resource allocation only if safe state maintained
- **Timeouts**: Use timed lock attempts

**Deadlock Detection**: Periodically check wait-for graph for cycles.

### Example: Deadlock via Lock Ordering Violation

```c
// Thread 1
pthread_mutex_lock(&mutex_a);
pthread_mutex_lock(&mutex_b);

// Thread 2
pthread_mutex_lock(&mutex_b);
pthread_mutex_lock(&mutex_a);  // DEADLOCK if both run concurrently
```

**Solution**: Always acquire locks in consistent global order.

## Reader-Writer Lock (RWLock)

**Purpose**: Allow concurrent reads, exclusive writes.

**Operations**:
- `rdlock()`: Acquire read lock (multiple readers allowed)
- `wrlock()`: Acquire write lock (exclusive)
- `unlock()`: Release

**POSIX API**:
```c
pthread_rwlock_t rwlock = PTHREAD_RWLOCK_INITIALIZER;
pthread_rwlock_rdlock(&rwlock);  // shared read
// read-only access
pthread_rwlock_unlock(&rwlock);

pthread_rwlock_wrlock(&rwlock);  // exclusive write
// write access
pthread_rwlock_unlock(&rwlock);
```

**Writer Preference vs Reader Preference**: Implementation-defined; can cause writer starvation or reader starvation.

## Spinlock

**Purpose**: Low-latency lock for very short critical sections; busy-waits.

**Usage**: Kernel code, very short critical sections, non-preemptible contexts.

**Linux Kernel API**:
```c
spinlock_t lock = __SPIN_LOCK_UNLOCKED(lock);
spin_lock(&lock);
// critical section (no sleeping!)
spin_unlock(&lock);

// IRQ-safe variants:
spin_lock_irqsave(&lock, flags);  // disable local IRQs
spin_unlock_irqrestore(&lock, flags);
```

**User-space Spinlock** (C11 atomics):
```c
atomic_flag lock = ATOMIC_FLAG_INIT;
while (atomic_flag_test_and_set_explicit(&lock, memory_order_acquire))
    ; // spin
// critical section
atomic_flag_clear_explicit(&lock, memory_order_release);
```

## Futex (Fast Userspace Mutex)

**Linux-specific**: Kernel-assisted userspace locking.

- Fast path: Atomic operation in userspace (no syscall)
- Slow path: Kernel waits/wakes via `futex()` syscall
- Basis for pthread_mutex, pthread_cond, semaphores

**Operations**:
```c
// Wait
futex(&word, FUTEX_WAIT, expected, NULL, NULL, 0);

// Wake
futex(&word, FUTEX_WAKE, count, NULL, NULL, 0);
```

## Thread-Local Storage (TLS)

Per-thread data without synchronization:

```c
__thread int thread_local_var;  // GCC/Clang
thread_local int tls_var;       // C++11

pthread_key_t key;
pthread_key_create(&key, destructor);
pthread_setspecific(key, value);
void *value = pthread_getspecific(key);
```

## Atomic Operations (Lock-Free)

C11/C++11 Atomics:

```c
#include <stdatomic.h>

atomic_int counter = 0;
atomic_fetch_add(&counter, 1);  // atomic increment
int old = atomic_load(&counter);
atomic_compare_exchange_strong(&counter, &old, new);  // CAS
```

Memory Orderings:
- `memory_order_relaxed`: No ordering guarantees
- `memory_order_acquire`: Load barrier
- `memory_order_release`: Store barrier
- `memory_order_acq_rel`: Both
- `memory_order_seq_cst`: Sequential consistency (default)

## Thread Creation and Management

```c
pthread_t thread;
pthread_attr_t attr;
pthread_attr_init(&attr);
pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_DETACHED);
pthread_create(&thread, &attr, thread_func, arg);
pthread_join(thread, &retval);  // wait for completion
pthread_detach(thread);         // auto-reap
pthread_exit(retval);           // exit thread
```

## Practical Examples

### Producer-Consumer with Semaphores

```c
sem_t empty, full, mutex;
sem_init(&empty, 0, BUFFER_SIZE);
sem_init(&full, 0, 0);
sem_init(&mutex, 0, 1);

void *producer(void *arg) {
    while (1) {
        produce_item(&item);
        sem_wait(&empty);
        sem_wait(&mutex);
        add_to_buffer(item);
        sem_post(&mutex);
        sem_post(&full);
    }
}

void *consumer(void *arg) {
    while (1) {
        sem_wait(&full);
        sem_wait(&mutex);
        item = remove_from_buffer();
        sem_post(&mutex);
        sem_post(&empty);
        consume_item(item);
    }
}
```

### Read-Write Cache with RWLock

```c
pthread_rwlock_t cache_lock = PTHREAD_RWLOCK_INITIALIZER;

void *get(key) {
    pthread_rwlock_rdlock(&cache_lock);
    value = lookup(key);
    pthread_rwlock_unlock(&cache_lock);
    return value;
}

void put(key, value) {
    pthread_rwlock_wrlock(&cache_lock);
    insert(key, value);
    pthread_rwlock_unlock(&cache_lock);
}
```

## Common Pitfalls

- **Forgetting to unlock**: Use RAII / defer / try-finally patterns
- **Lock ordering**: Always acquire multiple locks in consistent order
- **Priority inversion**: High-priority thread waits for low-priority thread holding lock → priority inheritance protocols
- **Spurious wakeups**: Always check condition in loop with condvar
- **Double-checked locking**: Broken without proper memory barriers; use `pthread_once` or C++11 `std::call_once`
- **Signaling without lock held**: Race condition; hold mutex when calling signal/broadcast

## Source References

1. OSTEP — *Operating Systems: Three Easy Pieces*, Ch. 26-30 (Locks, Condition Variables, Semaphores, Deadlocks)
2. Linux Kernel Documentation — `mutex.txt`, `semaphore.txt`, `completion.txt`, `rt-mutex.txt`
3. POSIX.1-2017 — `pthread_mutex`, `pthread_cond`, `sem_init`, `sem_wait`
4. Linux man pages — `pthread_mutex_lock(3)`, `pthread_cond_wait(3)`, `sem_wait(3)`, `futex(2)`
5. Michael & Scott — "Nonblocking Algorithms" (lock-free programming)
