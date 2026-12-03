# Process Management

**Source**: Operating Systems: Three Easy Pieces (OSTEP), Ch. 4-6; Linux Kernel Documentation — process management; POSIX.1-2017 (IEEE Std 1003.1-2017); Linux man pages (fork, exec, wait, exit, kill)  
**Official URL**: https://pages.cs.wisc.edu/~remzi/OSTEP/, https://www.kernel.org/doc/html/latest/core-api/, https://pubs.opengroup.org/onlinepubs/9699919799/  
**Applicable Version**: OSTEP (2018), Linux 6.x, POSIX.1-2017  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- Process — Task, program in execution
- PID — Process ID
- PPID — Parent Process ID
- PCB — Process Control Block
- fork() — Create child process
- exec() — Execute new program
- wait() — Wait for child termination
- exit() — Terminate process
- kill() — Send signal to process
- SIGTERM, SIGKILL, SIGSTOP — Signals
- Orphan process — Parent terminated before child
- Zombie process — Terminated but not reaped
- Daemon — Background service process
- Session leader — Process group leader
- Process group — Collection of related processes

## Definitions and Core Concepts

A **process** is a program in execution — an instance of a running program with its own address space, resources, and execution context. Each process has:

- **PID**: Unique identifier
- **Virtual address space**: Code, data, heap, stack
- **File descriptor table**: Open files, sockets, pipes
- **Signal handlers**: Response to signals
- **Scheduling priority**: CPU time allocation
- **Resource limits**: Memory, CPU, file descriptors

**Thread**: Lightweight execution unit within a process sharing the same address space but with separate stack, registers, and program counter.

## Process States

```
NEW → READY → RUNNING → TERMINATED
              ↑    ↓
           WAITING (blocked on I/O, lock, signal)
```

- **NEW**: Process being created
- **READY**: Waiting for CPU
- **RUNNING**: Currently executing on CPU
- **WAITING/BLOCKED**: Waiting for event (I/O, lock, signal)
- **TERMINATED/ZOMBIE**: Exited, waiting for parent to reap

## Process Creation

### fork() — Create Child Process

```c
pid_t pid = fork();
if (pid == 0) {
    // Child process: copy of parent address space
    // Return value 0
} else if (pid > 0) {
    // Parent process: receives child PID
} else {
    // Error: fork failed
}
```

- Child gets **copy** of parent's address space (copy-on-write optimization)
- Child inherits: open file descriptors, signal handlers, environment
- Child has **different PID**, PPID = parent's PID
- Returns 0 in child, child's PID in parent

### vfork() — Lightweight Fork (Legacy)

- Shares address space with parent until exec() or exit()
- Parent suspended until child exec() or exits
- Use posix_spawn() instead on modern systems

### posix_spawn() — Combined Fork + Exec

```c
posix_spawn(&pid, "/bin/ls", NULL, NULL, argv, environ);
```

- More efficient than fork()+exec() for large processes
- Avoids copying page tables

## Program Execution

### exec() Family — Replace Process Image

```c
execl(path, arg0, arg1, ..., NULL);
execv(path, argv);
execle(path, arg0, ..., NULL, envp);
execve(path, argv, envp);
execlp(file, arg0, ..., NULL);  // Uses PATH
execvp(file, argv);             // Uses PATH
```

- Replaces current process image with new program
- Same PID, new address space
- Only returns on error
- Environment: inherited or explicitly provided

### _exit() vs exit()

- **_exit()**: Immediate termination, no cleanup (no stdio flush, no atexit handlers)
- **exit()**: Calls atexit handlers, flushes stdio, then calls _exit()

## Process Termination and Reaping

### wait() / waitpid() — Reap Child

```c
pid_t wait(int *status);
pid_t waitpid(pid_t pid, int *status, int options);
```

- **WIFEXITED(status)**: Normal exit
- **WEXITSTATUS(status)**: Exit code
- **WIFSIGNALED(status)**: Terminated by signal
- **WTERMSIG(status)**: Signal number
- **WIFSTOPPED(status)**: Stopped by signal
- **WSTOPSIG(status)**: Stop signal

### waitpid Options

- **WNOHANG**: Return immediately if no child terminated
- **WUNTRACED**: Report stopped children
- **WCONTINUED**: Report continued children

### Orphan and Zombie Processes

- **Orphan**: Parent dies before child → reparented to init (PID 1) or subreaper
- **Zombie**: Child terminated but parent hasn't called wait() → retains PCB with exit status
- **Prevention**: Parent must call wait() or ignore SIGCHLD (SA_NOCLDWAIT)

## Signals

### Signal Concepts

- **Signal**: Asynchronous notification to process
- **Default action**: Terminate, ignore, core dump, stop, continue
- **Signal handler**: User-defined function
- **Signal mask**: Blocked signals

### Common Signals

| Signal | Value | Default | Description |
|--------|-------|---------|-------------|
| SIGHUP | 1 | Terminate | Hangup / terminal disconnect |
| SIGINT | 2 | Terminate | Ctrl+C interrupt |
| SIGQUIT | 3 | Core dump | Ctrl+\ quit |
| SIGKILL | 9 | Terminate | Cannot be caught/ignored |
| SIGTERM | 15 | Terminate | Graceful termination request |
| SIGSTOP | 19 | Stop | Cannot be caught/ignored |
| SIGCONT | 18 | Continue | Resume stopped process |
| SIGCHLD | 17 | Ignore | Child terminated/stopped |

### Signal Handling

```c
struct sigaction sa;
sa.sa_handler = handler;
sigemptyset(&sa.sa_mask);
sa.sa_flags = SA_RESTART;
sigaction(SIGINT, &sa, NULL);
```

- **SA_RESTART**: Automatically restart interrupted syscalls
- **SA_NOCLDWAIT**: Prevent zombie children
- **SA_SIGINFO**: Extended handler with siginfo_t

## Process Groups and Sessions

### Process Group
- Collection of related processes
- PGID = PID of process group leader
- Signals sent to process group affect all members

### Session
- Collection of process groups
- Session leader = session ID (SID) = PID of session leader
- Controlling terminal associated with session
- Job control: foreground/background process groups

```c
pid_t pgid = getpgid(pid);
setpgid(pid, pgid);    // Move process to group
setsid();              // Create new session
```

## Daemon Processes

Background services detached from terminal:

```c
pid_t pid = fork();
if (pid > 0) exit(0);           // Parent exits
setsid();                       // New session, no controlling terminal
chdir("/");                     // Change to root
umask(0);                       // Clear file creation mask
close(STDIN_FILENO);            // Close std fds
close(STDOUT_FILENO);
close(STDERR_FILENO);
```

## System Call Summary

| Call | Purpose | Returns |
|------|---------|---------|
| fork() | Create child process | 0 (child), PID (parent), -1 (error) |
| vfork() | Lightweight fork | Same as fork |
| execve() | Execute program | No return on success |
| _exit() | Terminate immediately | No return |
| wait() | Wait for any child | PID, -1 (error) |
| waitpid() | Wait for specific child | PID, 0 (WNOHANG), -1 |
| kill() | Send signal | 0 (success), -1 (error) |
| signal() | Set signal handler | Previous handler |
| sigaction() | Advanced signal handling | 0 (success) |
| setpgid() | Set process group | 0 (success) |
| setsid() | Create new session | SID, -1 (error) |
| getpid() | Get own PID | PID |
| getppid() | Get parent PID | PPID |
| getuid() | Get real user ID | UID |
| geteuid() | Get effective user ID | EUID |

## Security Considerations

- **Principle of least privilege**: Drop privileges after initialization
- **setuid/setgid**: Elevated privileges for specific tasks
- **Capabilities (Linux)**: Fine-grained privilege control (CAP_NET_BIND_SERVICE, etc.)
- **Seccomp**: Restrict system calls
- **Namespaces**: Isolate process view (PID, network, mount, user, etc.)
- **SELinux/AppArmor**: Mandatory access control

## Practical Troubleshooting

- **Zombie processes**: Parent not calling wait() → use SIGCHLD handler or waitpid(WNOHANG)
- **Orphaned children**: Use `prctl(PR_SET_CHILD_SUBREAPER)` or systemd
- **Signal handling races**: Use sigaction with SA_RESTART
- **Fork bomb prevention**: RLIMIT_NPROC, cgroups
- **Exec failure**: Check errno (ENOENT, EACCES, ENOEXEC)

## Source References

1. OSTEP — *Operating Systems: Three Easy Pieces*, Ch. 4-6 (Processes, Process API, Direct Execution)
2. Linux Kernel Documentation — `process.txt`, `signal.txt`
3. POSIX.1-2017 — `fork`, `exec`, `wait`, `signal`, `kill`
4. Linux man pages — `fork(2)`, `execve(2)`, `waitpid(2)`, `signal(7)`
5. Stevens & Rago — *Advanced Programming in the UNIX Environment*, 3rd ed.
