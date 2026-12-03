# Socket Programming

**Source**: POSIX.1-2017 (IEEE Std 1003.1-2017); Linux man pages (socket, bind, listen, accept, connect, send, recv, select, poll, epoll); Stevens — *Unix Network Programming*, Vol. 1; Linux Kernel Documentation — networking/  
**Official URL**: https://pubs.opengroup.org/onlinepubs/9699919799/, https://man7.org/linux/man-pages/, https://www.kernel.org/doc/html/latest/networking/  
**Applicable Version**: POSIX.1-2017, Linux 6.x, BSD Sockets API  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- Socket — Berkeley Socket, BSD Socket
- Socket API — Socket System Calls
- File Descriptor — FD, Socket FD
- AF_INET — IPv4 Address Family
- AF_INET6 — IPv6 Address Family
- AF_UNIX — Unix Domain Socket
- SOCK_STREAM — TCP Socket
- SOCK_DGRAM — UDP Socket
- SOCK_RAW — Raw Socket
- SOCK_SEQPACKET — Sequenced Packet Socket
- sockaddr — Socket Address Structure
- sockaddr_in — IPv4 Socket Address
- sockaddr_in6 — IPv6 Socket Address
- sockaddr_un — Unix Domain Socket Address
- bind() — Bind Socket to Address
- listen() — Listen for Connections
- accept() — Accept Connection
- connect() — Initiate Connection
- send() / sendto() — Send Data
- recv() / recvfrom() — Receive Data
- sendmsg() / recvmsg() — Advanced I/O
- shutdown() — Shutdown Connection
- close() — Close Socket
- socketpair() — Create Socket Pair
- getsockopt() / setsockopt() — Socket Options
- fcntl() — File Control
- ioctl() — I/O Control
- Blocking I/O — Synchronous I/O
- Non-blocking I/O — Asynchronous I/O, O_NONBLOCK
- select() — Synchronous I/O Multiplexing
- poll() — Poll for Events
- epoll() — Linux epoll
- kqueue — BSD kqueue
- IOCP — I/O Completion Ports (Windows)
- SO_REUSEADDR — Reuse Address
- SO_REUSEPORT — Reuse Port
- SO_KEEPALIVE — Keep-Alive
- TCP_NODELAY — Disable Nagle
- SO_RCVBUF / SO_SNDBUF — Buffer Sizes
- SO_LINGER — Linger on Close
- SO_RCVTIMEO / SO_SNDTIMEO — Timeout
- SO_BROADCAST — Broadcast Permission
- SO_RCVLOWAT / SO_SNDLOWAT — Low Water Mark
- MSG_PEEK — Peek at Data
- MSG_OOB — Out-of-Band Data
- MSG_DONTWAIT — Non-blocking Send/Recv
- MSG_WAITALL — Wait for Full Data
- Ancillary Data — Control Messages, CMSG
- SCM_RIGHTS — Pass File Descriptors
- SCM_CREDENTIALS — Pass Credentials
- getsockname() — Get Local Address
- getpeername() — Get Peer Address

## Definitions and Core Concepts

### Socket

A **socket** is an endpoint for communication between processes, either on the same machine (Unix domain sockets) or across a network (Internet sockets). It is represented as a file descriptor in the process's file descriptor table.

### Socket Types

| Type | Constant | Protocol | Characteristics |
|------|----------|----------|-----------------|
| Stream | `SOCK_STREAM` | TCP | Reliable, ordered, connection-oriented, byte stream |
| Datagram | `SOCK_DGRAM` | UDP | Unreliable, connectionless, message-oriented |
| Raw | `SOCK_RAW` | Raw IP | Direct IP header access |
| SeqPacket | `SOCK_SEQPACKET` | SCTP | Reliable, ordered, message-oriented |
| RDM | `SOCK_RDM` | — | Reliable datagram (rarely implemented) |

### Address Families

| Family | Constant | Address Structure | Use Case |
|--------|----------|-------------------|----------|
| IPv4 | `AF_INET` | `struct sockaddr_in` | Internet IPv4 |
| IPv6 | `AF_INET6` | `struct sockaddr_in6` | Internet IPv6 |
| Unix | `AF_UNIX` / `AF_LOCAL` | `struct sockaddr_un` | Local IPC |
| Packet | `AF_PACKET` | `struct sockaddr_ll` | Raw link-layer |

### Socket Address Structures

```c
// Generic
struct sockaddr {
    sa_family_t sa_family;
    char        sa_data[14];
};

// IPv4
struct sockaddr_in {
    sa_family_t    sin_family;  // AF_INET
    in_port_t      sin_port;    // Network byte order
    struct in_addr sin_addr;    // IPv4 address
    unsigned char  sin_zero[8]; // Padding
};

struct in_addr {
    uint32_t s_addr;            // Network byte order
};

// IPv6
struct sockaddr_in6 {
    sa_family_t     sin6_family;   // AF_INET6
    in_port_t       sin6_port;     // Network byte order
    uint32_t        sin6_flowinfo; // Flow label
    struct in6_addr sin6_addr;     // IPv6 address
    uint32_t        sin6_scope_id; // Scope ID
};

struct in6_addr {
    unsigned char s6_addr[16];     // 128-bit address
};

// Unix Domain
struct sockaddr_un {
    sa_family_t sun_family;        // AF_UNIX
    char        sun_path[108];     // Pathname
};
```

## Socket Lifecycle

### Creation

```c
int sockfd = socket(int domain, int type, int protocol);
// domain: AF_INET, AF_INET6, AF_UNIX, etc.
// type: SOCK_STREAM, SOCK_DGRAM, etc.
// protocol: 0 (default), or specific (IPPROTO_TCP, IPPROTO_UDP)
```

### Binding

```c
int bind(int sockfd, const struct sockaddr *addr, socklen_t addrlen);
// Assign local address to socket
// Required for servers before listen()
// For clients: optional (auto-assigned on connect)
```

### Listening (TCP)

```c
int listen(int sockfd, int backlog);
// backlog: maximum length of pending connections queue
// Typical: SOMAXCONN (128) or 1024
```

### Accepting Connections (TCP)

```c
int accept(int sockfd, struct sockaddr *addr, socklen_t *addrlen);
// Blocks until connection arrives
// Returns new socket fd for the connection
// Original socket remains listening
```

### Connecting (TCP/UDP)

```c
int connect(int sockfd, const struct sockaddr *addr, socklen_t addrlen);
// TCP: initiates 3-way handshake
// UDP: sets default destination (no handshake)
```

## Data Transfer

### Basic I/O

```c
// TCP (stream)
ssize_t send(int sockfd, const void *buf, size_t len, int flags);
ssize_t recv(int sockfd, void *buf, size_t len, int flags);

// UDP (datagram)
ssize_t sendto(int sockfd, const void *buf, size_t len, int flags,
               const struct sockaddr *dest_addr, socklen_t addrlen);
ssize_t recvfrom(int sockfd, void *buf, size_t len, int flags,
                 struct sockaddr *src_addr, socklen_t *addrlen);
```

### Advanced I/O (scatter/gather)

```c
struct iovec {
    void  *iov_base;
    size_t iov_len;
};

ssize_t writev(int fd, const struct iovec *iov, int iovcnt);
ssize_t readv(int fd, const struct iovec *iov, int iovcnt);

// With ancillary data
struct msghdr {
    void         *msg_name;       // Destination address
    socklen_t     msg_namelen;
    struct iovec *msg_iov;        // Scatter/gather array
    size_t        msg_iovlen;
    void         *msg_control;    // Ancillary data
    size_t        msg_controllen;
    int           msg_flags;
};

ssize_t sendmsg(int sockfd, const struct msghdr *msg, int flags);
ssize_t recvmsg(int sockfd, struct msghdr *msg, int flags);
```

### Ancillary Data (Control Messages)

```c
struct cmsghdr {
    socklen_t cmsg_len;
    int       cmsg_level;
    int       cmsg_type;
    // unsigned char cmsg_data[];
};

// Common types:
#define CMSG_FIRSTHDR(mhdr) ...
#define CMSG_NXTHDR(mhdr, cmsg) ...
#define CMSG_DATA(cmsg) ...

// Common types:
SCM_RIGHTS      // Pass file descriptors (SCM_CREDENTIALS)
SCM_CREDENTIALS // Pass credentials (Unix domain)
IP_TTL, IP_PKTINFO, IPV6_PKTINFO, etc.
```

### Closing and Shutdown

```c
// Shutdown (directional)
int shutdown(int sockfd, int how);
#define SHUT_RD   0  // No more receives
#define SHUT_WR   1  // No more sends
#define SHUT_RDWR 2  // No more sends or receives

// Close (releases fd, triggers FIN if TCP)
int close(int sockfd);
```

## Socket Options

### Common Options (`getsockopt` / `setsockopt`)

| Option | Level | Purpose |
|--------|-------|---------|
| `SO_REUSEADDR` | SOL_SOCKET | Allow bind to address in TIME_WAIT |
| `SO_REUSEPORT` | SOL_SOCKET | Multiple sockets bind same port (load balance) |
| `SO_KEEPALIVE` | SOL_SOCKET | Enable TCP keepalive |
| `TCP_NODELAY` | IPPROTO_TCP | Disable Nagle's algorithm |
| `SO_RCVBUF` / `SO_SNDBUF` | SOL_SOCKET | Receive/send buffer size |
| `SO_RCVTIMEO` / `SO_SNDTIMEO` | SOL_SOCKET | Receive/send timeout |
| `SO_LINGER` | SOL_SOCKET | Linger on close (wait for unsent data) |
| `SO_RCVLOWAT` / `SO_SNDLOWAT` | SOL_SOCKET | Min bytes for read/write |
| `SO_BROADCAST` | SOL_SOCKET | Allow broadcast |
| `SO_OOBINLINE` | SOL_SOCKET | Inline OOB data |
| `TCP_MAXSEG` | IPPROTO_TCP | Maximum segment size |
| `TCP_CORK` | IPPROTO_TCP | Buffer small packets (Linux) |
| `TCP_QUICKACK` | IPPROTO_TCP | Immediate ACKs |

### Example: Setting Options

```c
int optval = 1;
setsockopt(sockfd, SOL_SOCKET, SO_REUSEADDR, &optval, sizeof(optval));
setsockopt(sockfd, IPPROTO_TCP, TCP_NODELAY, &optval, sizeof(optval));

struct timeval tv = { .tv_sec = 5, .tv_usec = 0 };
setsockopt(sockfd, SOL_SOCKET, SO_RCVTIMEO, &tv, sizeof(tv));
```

## Non-blocking I/O

### Setting Non-blocking Mode

```c
int flags = fcntl(sockfd, F_GETFL, 0);
fcntl(sockfd, F_SETFL, flags | O_NONBLOCK);

// Or at creation (Linux)
int sockfd = socket(AF_INET, SOCK_STREAM | SOCK_NONBLOCK, 0);
```

### Behavior

| Operation | Blocking | Non-blocking |
|-----------|----------|--------------|
| `connect()` | Blocks until complete | Returns `EINPROGRESS` |
| `accept()` | Blocks until connection | Returns `EAGAIN`/`EWOULDBLOCK` |
| `recv()` | Blocks until data | Returns `EAGAIN`/`EWOULDBLOCK` |
| `send()` | Blocks until sent | Returns `EAGAIN`/`EWOULDBLOCK` (if buffer full) |

### Checking Completion

```c
// After EINPROGRESS on connect()
int error = 0;
socklen_t len = sizeof(error);
getsockopt(sockfd, SOL_SOCKET, SO_ERROR, &error, &len);
if (error == 0) connected;

// Or use select/poll/epoll for readiness
```

## I/O Multiplexing

### select() — Portable, Limited

```c
int select(int nfds, fd_set *readfds, fd_set *writefds,
           fd_set *exceptfds, struct timeval *timeout);

fd_set readfds;
FD_ZERO(&readfds);
FD_SET(sockfd, &readfds);
select(nfds, &readfds, NULL, NULL, &timeout);
if (FD_ISSET(sockfd, &readfds)) { /* readable */ }
```

**Limitations**: `FD_SETSIZE` (typically 1024), linear scan, copies fd_sets.

### poll() — POSIX, Better Scaling

```c
struct pollfd {
    int   fd;
    short events;   // POLLIN, POLLOUT, POLLERR, POLLHUP, POLLNVAL
    short revents;  // Returned events
};

struct pollfd fds[2] = {
    { .fd = sockfd1, .events = POLLIN },
    { .fd = sockfd2, .events = POLLOUT },
};
int n = poll(fds, 2, timeout_ms);
if (fds[0].revents & POLLIN) { /* readable */ }
```

### epoll() — Linux, High Performance

```c
int epfd = epoll_create1(0);
struct epoll_event ev = { .events = EPOLLIN | EPOLLET, .data.fd = sockfd };
epoll_ctl(epfd, EPOLL_CTL_ADD, sockfd, &ev);

struct epoll_event events[64];
int n = epoll_wait(epfd, events, 64, timeout_ms);
for (int i = 0; i < n; i++) {
    if (events[i].events & EPOLLIN) { /* readable */ }
}
```

**Edge-Triggered (ET) vs Level-Triggered (LT)**:
- LT (default): Returns as long as condition true
- ET (`EPOLLET`): Returns only on state change; must drain completely

### kqueue (BSD/macOS) / IOCP (Windows)

- Similar concepts, platform-specific APIs

## Advanced Features

### Socket Pair (Unix Domain)

```c
int sv[2];
socketpair(AF_UNIX, SOCK_STREAM, 0, sv);
// sv[0] and sv[1] are connected bidirectional sockets
// Used for parent-child IPC
```

### Passing File Descriptors (SCM_RIGHTS)

```c
// Sender
struct msghdr msg = {0};
struct cmsghdr *cmsg;
char buf[CMSG_SPACE(sizeof(int))];
msg.msg_control = buf;
msg.msg_controllen = sizeof(buf);
cmsg = CMSG_FIRSTHDR(&msg);
cmsg->cmsg_level = SOL_SOCKET;
cmsg->cmsg_type = SCM_RIGHTS;
cmsg->cmsg_len = CMSG_LEN(sizeof(int));
*(int *)CMSG_DATA(cmsg) = fd_to_send;
sendmsg(sock, &msg, 0);

// Receiver
recvmsg(sock, &msg, 0);
cmsg = CMSG_FIRSTHDR(&msg);
int received_fd = *(int *)CMSG_DATA(cmsg);
```

### Credentials Passing (SCM_CREDENTIALS)

```c
// Linux Unix domain sockets
struct ucred {
    pid_t pid;
    uid_t uid;
    gid_t gid;
};
```

### TCP Keepalive

```c
int optval = 1;
setsockopt(sockfd, SOL_SOCKET, SO_KEEPALIVE, &optval, sizeof(optval));
int keepidle = 60, keepintvl = 10, keepcnt = 3;
setsockopt(sockfd, IPPROTO_TCP, TCP_KEEPIDLE, &keepidle, sizeof(keepidle));
setsockopt(sockfd, IPPROTO_TCP, TCP_KEEPINTVL, &keepintvl, sizeof(keepintvl));
setsockopt(sockfd, IPPROTO_TCP, TCP_KEEPCNT, &keepcnt, sizeof(keepcnt));
```

### TCP Fast Open (TFO) — RFC 7413

```c
// Server
setsockopt(sockfd, IPPROTO_TCP, TCP_FASTOPEN, &qlen, sizeof(qlen));

// Client (send data in SYN)
int flags = MSG_FASTOPEN;
sendto(sockfd, data, len, flags, addr, addrlen);
```

## Error Handling

| Errno | Meaning |
|-------|---------|
| EAGAIN / EWOULDBLOCK | Non-blocking, would block |
| EINPROGRESS | Operation in progress (connect) |
| EALREADY | Operation already in progress |
| ENOTCONN | Not connected |
| ECONNREFUSED | Connection refused |
| ETIMEDOUT | Timeout |
| ECONNRESET | Connection reset by peer |
| EPIPE | Broken pipe (write on closed) |
| EMSGSIZE | Message too large |
| EHOSTUNREACH | Host unreachable |
| ENETUNREACH | Network unreachable |
| EADDRINUSE | Address already in use |
| EADDRNOTAVAIL | Address not available |

## Complete TCP Server Example

```c
int main() {
    int sockfd = socket(AF_INET, SOCK_STREAM, 0);
    int opt = 1;
    setsockopt(sockfd, SOL_SOCKET, SO_REUSEADDR, &opt, sizeof(opt));

    struct sockaddr_in addr = {
        .sin_family = AF_INET,
        .sin_port = htons(8080),
        .sin_addr.s_addr = INADDR_ANY
    };
    bind(sockfd, (struct sockaddr*)&addr, sizeof(addr));
    listen(sockfd, SOMAXCONN);

    int epfd = epoll_create1(0);
    struct epoll_event ev = { .events = EPOLLIN, .data.fd = sockfd };
    epoll_ctl(epfd, EPOLL_CTL_ADD, sockfd, &ev);

    struct epoll_event events[64];
    while (1) {
        int n = epoll_wait(epfd, events, 64, -1);
        for (int i = 0; i < n; i++) {
            if (events[i].data.fd == sockfd) {
                int cfd = accept(sockfd, NULL, NULL);
                struct epoll_event ev = { .events = EPOLLIN | EPOLLET, .data.fd = cfd };
                epoll_ctl(epfd, EPOLL_CTL_ADD, cfd, &ev);
            } else {
                // handle client
                char buf[4096];
                ssize_t n = read(events[i].data.fd, buf, sizeof(buf));
                if (n <= 0) { close(events[i].data.fd); }
                else { write(events[i].data.fd, buf, n); }
            }
        }
    }
}
```

## Source References

1. POSIX.1-2017 — IEEE Std 1003.1-2017 (socket, bind, connect, send, recv, select, poll)
2. Stevens, Fenner, Rudoff — *Unix Network Programming, Volume 1: The Sockets Networking API*, 3rd ed., Addison-Wesley, 2003
3. Linux man pages — `socket(2)`, `bind(2)`, `listen(2)`, `accept(2)`, `connect(2)`, `send(2)`, `recv(2)`, `select(2)`, `poll(2)`, `epoll(7)`, `socket(7)`, `tcp(7)`, `udp(7)`, `unix(7)`
3. Linux Kernel Documentation — `networking/`
4. RFC 793 — TCP, RFC 768 — UDP
