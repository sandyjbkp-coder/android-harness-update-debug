# File Systems

**Source**: Operating Systems: Three Easy Pieces (OSTEP), Ch. 39-41; Linux Kernel Documentation — filesystems/, vfs.txt, ext4.txt, xfs.txt; POSIX.1-2017; Linux man pages (open, read, write, lseek, stat, fsync)  
**Official URL**: https://pages.cs.wisc.edu/~remzi/OSTEP/, https://www.kernel.org/doc/html/latest/filesystems/, https://pubs.opengroup.org/onlinepubs/9699919799/  
**Applicable Version**: OSTEP (2018), Linux 6.x, POSIX.1-2017  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- VFS — Virtual File System
- inode — Index Node, file metadata
- dentry — Directory Entry
- superblock — Filesystem Superblock
- block device — Storage device
- journaling — Journal, Write-Ahead Logging
- ext4 — Fourth Extended Filesystem
- XFS — High-performance journaling filesystem
- Btrfs — B-tree filesystem
- ZFS — Zettabyte File System
- mount — Attach filesystem
- umount — Detach filesystem
- mount namespace — Isolated mount view
- bind mount — Remount subtree
- overlay filesystem — Union mount
- FUSE — Filesystem in Userspace
- page cache — File cache in memory
- writeback — Delayed write to disk
- fsync — Force write to disk
- fdatasync — Force data write (not metadata)
- sync — Flush all dirty pages
- O_SYNC — Synchronous I/O
- O_DIRECT — Bypass page cache
- O_DIRECTORY — Fail if not directory
- O_NOFOLLOW — Don't follow symlinks
- O_CLOEXEC — Close on exec
- O_TMPFILE — Anonymous temporary file

## Definitions and Core Concepts

**File System**: Organizes data on block devices into files and directories with metadata.

**File**: Named sequence of bytes with metadata (size, permissions, timestamps).

**Directory**: Special file mapping names to inodes.

**Inode**: Data structure storing file metadata (not data):
- Mode/permissions (type, rwx)
- Owner (UID, GID)
- Timestamps (atime, mtime, ctime)
- Link count (hard links)
- Size (bytes)
- Block pointers (direct, indirect, double indirect, triple indirect)
- Extended attributes (xattrs)

**Dentry (Directory Entry)**: Kernel cache mapping path component → inode.

**Superblock**: Filesystem metadata (size, block count, free blocks, root inode).

## Virtual File System (VFS)

**VFS**: Kernel abstraction layer providing uniform interface to diverse filesystems.

**Core VFS Objects**:
- `struct super_block`: Mounted filesystem instance
- `struct inode`: File metadata
- `struct dentry`: Directory entry (path → inode)
- `struct file`: Open file instance (file descriptor → dentry + position + flags)
- `struct vfsmount`: Mount point (superblock + root dentry)

**VFS Operations**: File system implements callbacks:
```c
struct inode_operations {
    struct dentry * (*lookup) (struct inode *, struct dentry *, unsigned int);
    int (*create) (struct inode *, struct dentry *, umode_t, bool);
    int (*unlink) (struct inode *, struct dentry *);
    int (*mkdir) (struct inode *, struct dentry *, umode_t);
    int (*rmdir) (struct inode *, struct dentry *);
    int (*rename) (struct inode *, struct dentry *, struct inode *, struct dentry *, unsigned int);
    int (*setattr) (struct dentry *, struct iattr *);
    int (*getattr) (const struct path *, struct kstat *, u32, unsigned int);
    int (*setxattr) (struct dentry *, const char *, const void *, size_t, int);
    ssize_t (*getxattr) (struct dentry *, const char *, void *, size_t);
};
```

**File Operations**:
```c
struct file_operations {
    ssize_t (*read) (struct file *, char __user *, size_t, loff_t *);
    ssize_t (*write) (struct file *, const char __user *, size_t, loff_t *);
    loff_t (*llseek) (struct file *, loff_t, int);
    int (*open) (struct inode *, struct file *);
    int (*release) (struct inode *, struct file *);
    int (*fsync) (struct file *, loff_t, loff_t, int datasync);
    ssize_t (*read_iter) (struct kiocb *, struct iov_iter *);
    ssize_t (*write_iter) (struct kiocb *, struct iov_iter *);
    int (*mmap) (struct file *, struct vm_area_struct *);
};
```

## Filesystem Types

### ext4 (Fourth Extended Filesystem)
- Default Linux filesystem
- Journaling (ordered, writeback, data modes)
- Extent-based allocation (replaces indirect blocks)
- Delayed allocation (improves performance)
- Checksums for metadata
- Online resizing
- Maximum: 1 EB filesystem, 16 TB file (64-bit)

### XFS
- High-performance 64-bit journaling filesystem
- Parallel I/O (allocation groups)
- Delayed allocation
- Online defragmentation (`xfs_fsr`)
- Quotas (user, group, project)
- `xfs_repair` for recovery
- Maximum: 8 EB

### Btrfs (B-tree Filesystem)
- Copy-on-write (COW)
- Snapshots and clones
- Built-in RAID (0, 1, 10, 5, 6)
- Checksums for data and metadata
- Compression (zlib, lzo, zstd)
- Subvolumes
- Send/receive for incremental backup
- Deduplication

### ZFS (Zettabyte File System)
- Pooled storage (zpool)
- Copy-on-write
- Snapshots and clones
- RAID-Z (0, 1, 2, 3)
- End-to-end checksums
- Compression (lz4, gzip, zstd)
- Deduplication
- Encryption (native)
- ARC (Adaptive Replacement Cache)

### Other Filesystems
- **F2FS**: Flash-Friendly File System (SSD optimized)
- **JFS**: Journaled File System (IBM)
- **ReiserFS**: Small file optimization
- **FAT32/exFAT**: Removable media compatibility
- **NTFS**: Windows compatibility (read/write via NTFS-3G)

## Filesystem Operations

### Mounting
```c
int mount(const char *source, const char *target,
          const char *filesystemtype, unsigned long mountflags,
          const void *data);
```
- `MS_RDONLY`: Read-only
- `MS_NOSUID`: Ignore setuid/setgid
- `MS_NODEV`: Ignore device files
- `MS_NOEXEC`: Prevent execution
- `MS_SYNCHRONOUS`: Synchronous writes
- `MS_REMOUNT`: Remount with new flags
- `MS_BIND`: Bind mount
- `MS_MOVE`: Move mount point

### Unmounting
```c
int umount(const char *target);
int umount2(const char *target, int flags);
```
- `MNT_FORCE`: Force unmount
- `MNT_DETACH`: Lazy unmount (detach now, cleanup later)

### File Operations
```c
int open(const char *pathname, int flags, mode_t mode);
int openat(int dirfd, const char *pathname, int flags, mode_t mode);
ssize_t read(int fd, void *buf, size_t count);
ssize_t write(int fd, const void *buf, size_t count);
off_t lseek(int fd, off_t offset, int whence);
int close(int fd);
int fsync(int fd);           // data + metadata
int fdatasync(int fd);       // data only
int sync(void);              // all dirty pages
```

### Metadata Operations
```c
int stat(const char *pathname, struct stat *statbuf);
int fstat(int fd, struct stat *statbuf);
int lstat(const char *pathname, struct stat *statbuf);  // don't follow symlinks
int chmod(const char *pathname, mode_t mode);
int fchmod(int fd, mode_t mode);
int chown(const char *pathname, uid_t owner, gid_t group);
int utimensat(int dirfd, const char *pathname,
              const struct timespec times[2], int flags);
```

### Directory Operations
```c
int mkdir(const char *pathname, mode_t mode);
int rmdir(const char *pathname);
int unlink(const char *pathname);
int unlinkat(int dirfd, const char *pathname, int flags);
int rename(const char *oldpath, const char *newpath);
int renameat(int olddirfd, const char *oldpath, int newdirfd, const char *newpath);
int link(const char *oldpath, const char *newpath);      // hard link
int symlink(const char *target, const char *linkpath);   // soft link
int readlink(const char *pathname, char *buf, size_t bufsiz);
```

### Extended Attributes (xattrs)
```c
ssize_t getxattr(const char *path, const char *name, void *value, size_t size);
ssize_t setxattr(const char *path, const char *name, const void *value, size_t size, int flags);
ssize_t listxattr(const char *path, char *list, size_t size);
```

## Journaling

**Journal**: Write-ahead log recording metadata changes before committing to main filesystem.

### Journal Modes (ext4)
- **ordered** (default): Data written before journal commit; metadata journaled
- **writeback**: Only metadata journaled; data may be lost on crash
- **data**: All data and metadata journaled (slowest)

### Journal Structure
- **Log**: Circular buffer on disk
- **Transaction**: Atomic group of operations
- **Commit**: Write transaction to journal, then to main filesystem
- **Checkpoint**: Periodic flush of journal to main filesystem

### Recovery
On mount after unclean shutdown:
1. Read journal
2. Replay committed transactions
3. Discard incomplete transactions

## Page Cache and Writeback

### Page Cache
- Caches file pages in memory
- Reads served from cache
- Writes go to cache (dirty pages)
- Writeback daemon flushes dirty pages

### Writeback Control
```bash
# Dirty page thresholds
/proc/sys/vm/dirty_background_ratio   # % dirty -> start writeback (default 10%)
/proc/sys/vm/dirty_ratio              # % dirty -> blocking writeback (default 20%)
/proc/sys/vm/dirty_expire_centisecs   # max age of dirty page (default 3000 = 30s)
/proc/sys/vm/dirty_writeback_centisecs # writeback interval (default 500 = 5s)
```

### Synchronization
- `fsync(fd)`: Data + metadata to disk
- `fdatasync(fd)`: Data only (skip metadata if possible)
- `sync()`: All dirty pages
- `O_SYNC` flag: Every write synchronous
- `O_DIRECT`: Bypass page cache (application manages alignment)

## Special Files

### Device Files
- **Block device** (`b`): Disk, partition (`/dev/sda`)
- **Character device** (`c`): Serial, terminal (`/dev/tty`)

### Pipes and FIFOs
```c
int pipe(int fd[2]);        // anonymous pipe
int mkfifo(const char *pathname, mode_t mode);  // named pipe (FIFO)
```

### Sockets
```c
int socket(int domain, int type, int protocol);
int bind(int sockfd, const struct sockaddr *addr, socklen_t addrlen);
int listen(int sockfd, int backlog);
int accept(int sockfd, struct sockaddr *addr, socklen_t *addrlen);
```

## Filesystem Health and Repair

### Checking
```bash
fsck.ext4 -f /dev/sda1      # force check
fsck.xfs /dev/sda1          # XFS (no -f needed)
btrfs check /dev/sda1       # Btrfs
zpool scrub pool            # ZFS
```

### Common Issues
- **Corruption**: Unexpected power loss, hardware failure
- **Fragmentation**: Performance degradation (online defrag: `e4defrag`, `xfs_fsr`)
- **Inode exhaustion**: `df -i` shows 0 free inodes
- **Space exhaustion**: `df -h` shows 0 free space

## Performance Considerations

- **Mount options**: `noatime` (disable atime updates), `nodiratime`, `discard` (SSD TRIM)
- **I/O schedulers**: `none` (NVMe), `mq-deadline`, `bfq`
- **Filesystem choice**: ext4 (general), XFS (large files/parallel), Btrfs (snapshots), ZFS (data integrity)

## Source References

1. OSTEP — *Operating Systems: Three Easy Pieces*, Ch. 39-41 (File Systems, File System Implementation, Crash Consistency)
2. Linux Kernel Documentation — `filesystems/`, `vfs.txt`, `ext4.txt`, `xfs.txt`
3. POSIX.1-2017 — File System Interface
4. Linux man pages — `open(2)`, `read(2)`, `write(2)`, `fsync(2)`, `mount(2)`, `stat(2)`
5. `man 5 ext4`, `man 5 xfs`, `man 8 mkfs.ext4`
