# Interprocess Communication

**Source**: Operating Systems: Three Easy Pieces (OSTEP), Ch. 35-38; Linux Kernel Documentation — ipc/, signal.txt, fifo.txt, unix.txt; POSIX.1-2017; Linux man pages (pipe, shm_open, mq_open, socket, socketpair)  
**Official URL**: https://pages.cs.wisc.edu/~remzi/OSTEP/, https://www.kernel.org/doc/html/latest/core-api/, https://pubs.opengroup.org/onlinepubs/9699919799/  
**Applicable Version**: OSTEP (2018), Linux 6.x, POSIX.1-2017  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- IPC — Interprocess Communication
- Pipe — Anonymous Pipe, Named Pipe (FIFO)
- Shared Memory — shm, shmget, shmat, shm_open, mmap
- Message Queue — mq_open, mq_send, mq_receive, mq_notify
- Socket — Unix Domain Socket, AF_UNIX, AF_LOCAL
- Socketpair — Full-duplex pipe
- Signal — Asynchronous Notification
- semaphore — sem_t, sem_init, sem_wait, sem_post
- Eventfd — Event Notification File Descriptor
- Timerfd — Timer File Descriptor
- Signalfd — Signal File Descriptor
- Inotify — Filesystem Event Notification
- D-Bus — Desktop Bus, System Bus, Session Bus
- RPC — Remote Procedure Call
- gRPC — Google Remote Procedure Call
- Unix Domain Socket — UDS, AF_UNIX, AF_LOCAL
- Netlink Socket — NETLINK, NETLINK_ROUTE, NETLINK_KOBJECT_UEVENT
- Vsock — VM Socket, virtio socket

## Definitions and Core Concepts

**Interprocess Communication (IPC)**: Mechanisms allowing processes to exchange data and synchronize. Choice depends on:
- **Local vs Network**: Same machine vs distributed
- **Related vs Unrelated**: Parent/child vs independent processes
- **Data Size**: Small messages vs large data streams
- **Latency Requirements**: Synchronous vs asynchronous
- **Reliability**: Guaranteed delivery vs best-effort
- **Bidirectional vs Unidirectional**: Two-way vs one-way

## IPC Mechanisms

### 1. Pipes

#### Anonymous Pipe (Parent-Child)
```c
int pipefd[2];
pipe(pipefd);  // pipefd[0] = read end, pipefd[1] = write end

pid_t pid = fork();
if (pid == 0) {
    close(pipefd[1]);  // child reads
    read(pipefd[0], buf, sizeof(buf));
} else {
    close(pipefd[0]);  // parent writes
    write(pipefd[1], "hello", 6);
}
```
- Unidirectional, byte stream
- Buffer capacity: `PIPE_BUF` (at least 512 bytes, typically 64KB)
- Atomic writes ≤ PIPE_BUF
- EOF when all write ends closed

#### Named Pipe (FIFO)
```c
mkfifo("/tmp/myfifo", 0666);  // create
int fd = open("/tmp/myfifo", O_RDONLY);  // blocks until writer opens
```
- Exists in filesystem namespace
- Unrelated processes can communicate
- Multiple readers/writers possible
- Removed with `unlink()`

### 2. Shared Memory

**POSIX Shared Memory** (shm_open):
```c
int fd = shm_open("/my_shm", O_CREAT | O_RDWR, 0666);
ftruncate(fd, SIZE);
void *addr = mmap(NULL, SIZE, PROT_READ | PROT_WRITE, MAP_SHARED, fd, 0);
// access shared memory at addr
munmap(addr, SIZE);
close(fd);
shm_unlink("/my_shm");
```

**System V Shared Memory** (shmget):
```c
key_t key = ftok("/tmp", 'A');
int shmid = shmget(key, SIZE, IPC_CREAT | 0666);
void *addr = shmat(shmid, NULL, 0);
// access
shmdt(addr);
shmctl(shmid, IPC_RMID, NULL);  // destroy
```

**Anonymous Shared Memory** (mmap):
```c
void *addr = mmap(NULL, SIZE, PROT_READ | PROT_WRITE,
                  MAP_SHARED | MAP_ANONYMOUS, -1, 0);
// parent and child (after fork) share this memory
munmap(addr, SIZE);
```

**Properties**:
- Fastest IPC (no data copy)
- Requires synchronization (mutex, semaphore)
- Persists until explicitly removed (POSIX) or last process detaches (SysV)
- `mmap(MAP_SHARED)` for file-backed or anonymous

### 3. Message Queues

**POSIX Message Queues** (mq_open):
```c
struct mq_attr attr = { .mq_maxmsg = 10, .mq_msgsize = 256 };
mqd_t mq = mq_open("/my_mq", O_CREAT | O_RDWR, 0666, &attr);
mq_send(mq, "hello", 6, 0);  // priority 0
char buf[256];
unsigned int prio;
mq_receive(mq, buf, 256, &prio);
mq_close(mq);
mq_unlink("/my_mq");
```

**Features**:
- Prioritized messages (higher priority delivered first)
- Asynchronous notification (`mq_notify` with signal/thread)
- Persistent (survives process termination until `mq_unlink`)
- Max size: `msg_qbytes_limit` (default 8192 bytes per queue)

**System V Message Queues** (msgget):
```c
key_t key = ftok("/tmp", 'A');
int msqid = msgget(key, IPC_CREAT | 0666);
struct msgbuf { long mtype; char mtext[256]; };
msgsnd(msqid, &msg, sizeof(msg.mtext), 0);
msgrcv(msqid, &msg, sizeof(msg.mtext), 0, 0);
```

### 4. Sockets

#### Unix Domain Sockets (AF_UNIX)
```c
// Server
int sock = socket(AF_UNIX, SOCK_STREAM, 0);
struct sockaddr_un addr = { .sun_family = AF_UNIX };
strcpy(addr.sun_path, "/tmp/mysock");
unlink(addr.sun_path);  // remove stale
bind(sock, (struct sockaddr*)&addr, sizeof(addr));
listen(sock, 5);
int client = accept(sock, NULL, NULL);
read(client, buf, sizeof(buf));
write(client, "reply", 6);

// Client
int sock = socket(AF_UNIX, SOCK_STREAM, 0);
struct sockaddr_un addr = { .sun_family = AF_UNIX };
strcpy(addr.sun_path, "/tmp/mysock");
connect(sock, (struct sockaddr*)&addr, sizeof(addr));
write(sock, "hello", 6);
read(sock, buf, sizeof(buf));
```

**Features**:
- Bidirectional, reliable, ordered
- File system path for rendezvous
- Pass file descriptors (`SCM_RIGHTS`)
- Credentials passing (`SO_PEERCRED`)
- Datagram mode (`SOCK_DGRAM`) also available

#### Socketpair (Full-Duplex Pipe)
```c
int fds[2];
socketpair(AF_UNIX, SOCK_STREAM, 0, fds);
// fds[0] and fds[1] are bidirectional
write(fds[0], "a", 1);
read(fds[1], buf, 1);  // receives "a"
```
- No filesystem path
- Typically used for parent-child communication

#### Netlink Socket (Kernel-Userspace)
```c
int sock = socket(AF_NETLINK, SOCK_RAW, NETLINK_ROUTE);
// communicate with kernel networking subsystem
```

### 3. Signals

```c
// Send
kill(pid, SIGUSR1);
kill(-pgid, SIGTERM);  // process group
raise(SIGTERM);        // self

// Handler
void handler(int sig, siginfo_t *info, void *ctx) { ... }
struct sigaction sa = { .sa_sigaction = handler, .sa_flags = SA_SIGINFO };
sigaction(SIGUSR1, &sa, NULL);
```

**Signal Features**:
- Asynchronous, limited payload (signal number + siginfo_t)
- Not queued (standard signals); real-time signals (SIGRTMIN+) queued
- Limited payload size (siginfo_t: pid, uid, value, code, addr)

### 4. Advanced IPC

#### eventfd (Event Notification)
```c
int efd = eventfd(0, EFD_CLOEXEC | EFD_NONBLOCK);
uint64_t val = 1;
write(efd, &val, sizeof(val));  // signal event
uint64_t val;
read(efd, &val, sizeof(val));   // wait for event
```
- 64-bit counter
- Thread/process synchronization
- Pollable (epoll, select, poll)

#### timerfd (Timer Notification)
```c
int tfd = timerfd_create(CLOCK_MONOTONIC, 0);
struct itimerspec its = { .it_interval = {1,0}, .it_value = {1,0} };
timerfd_settime(tfd, 0, &its, NULL);
uint64_t expirations;
read(tfd, &expirations, sizeof(expirations));  // blocks until timer
```
- Expirations counted (read returns count)
- Pollable

#### signalfd (Synchronous Signal Handling)
```c
sigset_t mask; sigemptyset(&mask); sigaddset(&mask, SIGINT);
sigprocmask(SIG_BLOCK, &mask, NULL);
int sfd = signalfd(-1, &mask, 0);
struct signalfd_siginfo info;
read(sfd, &info, sizeof(info));  // synchronous signal retrieval
```

#### inotify (Filesystem Events)
```c
int fd = inotify_init1(IN_CLOEXEC | IN_NONBLOCK);
int wd = inotify_add_watch(fd, "/path", IN_CREATE | IN_DELETE | IN_MODIFY);
struct inotify_event event;
read(fd, &event, sizeof(event));  // multiple events possible
```

### 5. D-Bus (Desktop Bus)

**System Bus**: System-wide services (systemd, NetworkManager)
**Session Bus**: Per-user session (desktop apps)

```c
// Low-level (libdbus)
DBusConnection *conn = dbus_bus_get(DBUS_BUS_SYSTEM, &error);
dbus_bus_request_name(conn, "com.example.Service", 0, &error);

// Send message
DBusMessage *msg = dbus_message_new_method_call(
    "org.freedesktop.DBus", "/org/freedesktop/DBus",
    "org.freedesktop.DBus", "ListNames");
dbus_connection_send(conn, msg, &serial);

// High-level (GLib/GIO, sd-bus, QtDBus)
```

### 6. Remote Procedure Call (RPC)

**gRPC**: HTTP/2 + Protocol Buffers
```protobuf
service Greeter {
  rpc SayHello (HelloRequest) returns (HelloReply);
}
```

**JSON-RPC**: HTTP + JSON
**XML-RPC**: HTTP + XML

### 5. Comparison Table

| Mechanism | Speed | Bidirectional | Persistence | Max Size | Sync/Async | Use Case |
|-----------|-------|---------------|-------------|----------|------------|----------|
| Pipe | Fast | No | No | PIPE_BUF (atomic) | Sync | Parent-child |
| FIFO | Fast | No | FS entry | PIPE_BUF | Sync | Unrelated local |
| Shared Memory | Fastest | Yes | Explicit unlink | RAM | Both | High-throughput |
| POSIX MQ | Fast | No | Until unlink | ~8KB/msg | Both | Prioritized tasks |
| Unix Socket | Fast | Yes | FS entry | Unlimited | Both | General local IPC |
| Signal | Slow | No | No | Signal only | Async | Notifications |
| eventfd | Fast | No | FD lifecycle | 64-bit | Both | Synchronization |
| D-Bus | Medium | Yes | Bus lifecycle | ~128MB | Both | Desktop/system services |
| gRPC | Slow | Yes | Network | Unlimited | Both | Distributed systems |

## Security Considerations

- **File permissions**: FIFOs, sockets, shared memory files respect filesystem permissions
- **Abstract namespace sockets**: `@name` — not in filesystem, auto-cleanup on close
- **Credentials passing**: `SO_PEERCRED` on Unix sockets for authentication
- **File descriptor passing**: `SCM_RIGHTS` to transfer FDs
- **Namespaces**: IPC namespace isolates SysV IPC, POSIX MQ, shared memory
- **Seccomp**: Restrict IPC syscalls

## Practical Guidelines

- **Parent-child**: Use `pipe()` or `socketpair()`
- **Local unrelated processes**: Unix sockets or POSIX MQ
- **High-throughput**: Shared memory + synchronization
- **Cross-language**: gRPC, JSON-RPC, D-Bus
- **Kernel communication**: Netlink, ioctl
- **Notifications**: eventfd, timerfd, signalfd, inotify
- **Desktop integration**: D-Bus

## Source References

1. OSTEP — *Operating Systems: Three Easy Pieces*, Ch. 35-38 (IPC, Shared Memory, Signals, Sockets)
2. Linux Kernel Documentation — `ipc/`, `signal.txt`, `unix.txt`, `netlink.txt`
3. POSIX.1-2017 — `pipe`, `shm_open`, `mq_open`, `socket`, `socketpair`, `signal`
4. Linux man pages — `pipe(2)`, `shm_open(3)`, `mq_open(3)`, `socket(2)`, `socketpair(2)`, `signalfd(2)`, `eventfd(2)`, `timerfd(2)`, `inotify(7)`
5. D-Bus Specification — https://dbus.freedesktop.org/doc/dbus-specification.html
