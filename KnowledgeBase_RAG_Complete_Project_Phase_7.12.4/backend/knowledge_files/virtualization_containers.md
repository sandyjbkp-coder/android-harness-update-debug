# Virtualization and Containers

**Source**: Linux Kernel Documentation — virtualization/, namespaces/, cgroups/; Docker Documentation; Podman Documentation; Kubernetes Documentation; "Virtualization Essentials" (Portnoy)  
**Official URL**: https://www.kernel.org/doc/html/latest/virtualization/, https://www.kernel.org/doc/html/latest/admin-guide/cgroup-v2.html, https://docs.docker.com/, https://kubernetes.io/docs/  
**Applicable Version**: Linux 6.x, Docker 24.x, Podman 4.x, Kubernetes 1.28+  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Operating Systems

## Terminology and Search Aliases

- Virtualization — VM, Virtual Machine
- Hypervisor — VMM, Virtual Machine Monitor
- KVM — Kernel-based Virtual Machine
- QEMU — Quick Emulator
- Container — OS-level Virtualization
- Docker — Container Engine
- Podman — Pod Manager
- Kubernetes — K8s, Container Orchestration
- cgroups — Control Groups, cgroup v1, cgroup v2
- Linux Namespaces — Namespace, PID Namespace, Network Namespace, Mount Namespace, UTS Namespace, IPC Namespace, User Namespace, Cgroup Namespace
- Hypervisor Type 1 — Bare Metal Hypervisor
- Hypervisor Type 2 — Hosted Hypervisor
- Paravirtualization — PV
- Hardware Virtualization — HVM, VT-x, AMD-V
- SR-IOV — Single Root I/O Virtualization
- Virtio — Virtual I/O Device
- vCPU — Virtual CPU
- vNIC — Virtual Network Interface
- vDisk — Virtual Disk
- OCI — Open Container Initiative
- CRI — Container Runtime Interface
- CNI — Container Network Interface
- CSI — Container Storage Interface
- OCI Image — Container Image
- Dockerfile — Container Build Recipe
- Container Runtime — runc, crun, gVisor, Kata Containers
- Pod — Kubernetes Pod
- Sidecar — Sidecar Container
- Init Container — Initialization Container

## Definitions and Core Concepts

**Virtualization**: Abstraction layer between hardware and operating systems allowing multiple OS instances to run on single physical hardware.

**Hypervisor (VMM)**: Software creating and managing virtual machines.

**Container**: Lightweight, isolated user-space instance sharing host kernel but isolated via namespaces and cgroups.

**Key Difference**: VMs virtualize hardware (each has own kernel); containers virtualize OS (share host kernel).

## Virtualization Types

### Type 1 (Bare Metal) Hypervisor
Runs directly on hardware.
- **VMware ESXi**
- **Microsoft Hyper-V**
- **Xen**
- **KVM** (Linux kernel as hypervisor)

### Type 2 (Hosted) Hypervisor
Runs on host OS.
- **VMware Workstation/Fusion**
- **VirtualBox**
- **QEMU/KVM** (when running as user process)

## KVM (Kernel-based Virtual Machine)

Linux kernel module turning Linux into hypervisor.

**Architecture**:
```
┌─────────────────────────────────────┐
│            User Space               │
│  QEMU (device emulation, UI)        │
│  libvirt / virsh (management)       │
├─────────────────────────────────────┤
│            Kernel Space             │
│  KVM Module (kvm.ko)                │
│  ├── kvm_intel.ko / kvm_amd.ko      │
│  ├── vCPU management                │
│  ├── Memory management (EPT/NPT)    │
│  └── I/O emulation (virtio)         │
├─────────────────────────────────────┤
│            Hardware                 │
│  CPU (VT-x / AMD-V)                 │
│  Memory (EPT/NPT)                   │
│  I/O (VT-d / AMD-Vi)                │
└─────────────────────────────────────┘
```

### KVM Components

- **kvm.ko**: Core module
- **kvm_intel.ko / kvm_amd.ko**: Vendor-specific
- **QEMU**: Userspace device emulation
- **libvirt**: Management API (`virsh`, `virt-manager`)
- **virtio**: Paravirtualized drivers (net, block, balloon, rng)

### CPU Virtualization

**Hardware Support**:
- **Intel VT-x**: VMX root/non-root mode, EPT (Extended Page Tables)
- **AMD-V**: SVM, NPT (Nested Page Tables)

**vCPU**: Each virtual CPU is a thread in host (`kvm_vcpu`)

```bash
# Check KVM support
lscpu | grep -i virtualization
lsmod | grep kvm

# Create VM with QEMU/KVM
qemu-system-x86_64 \
  -enable-kvm \
  -cpu host \
  -smp 4 \
  -m 4G \
  -drive file=disk.qcow2,format=qcow2 \
  -netdev user,id=net0 \
  -device virtio-net-pci,netdev=net0
```

### Memory Virtualization

- **EPT/NPT**: Hardware page table walk for guest physical → host physical
- **Memory Overcommit**: KSM (Kernel Same-page Merging) deduplicates pages
- **Balloon Driver**: `virtio-balloon` — guest cooperates to release memory

### I/O Virtualization

- **virtio**: Paravirtualized drivers (net, block, console, rng, gpu)
- **VFIO**: Direct device assignment (PCI passthrough)
- **SR-IOV**: Single Root I/O Virtualization — share physical NIC

## Linux Namespaces

**Namespace**: Kernel feature isolating global resources.

| Namespace | Constant | Isolates | Syscall |
|-----------|----------|----------|---------|
| **PID** | `CLONE_NEWPID` | Process IDs | `clone()`, `unshare()`, `setns()` |
| **Network** | `CLONE_NEWNET` | Network interfaces, routing, firewall | `clone()`, `unshare()`, `setns()` |
| **Mount** | `CLONE_NEWNS` | Mount points, filesystem view | `clone()`, `unshare()`, `setns()` |
| **UTS** | `CLONE_NEWUTS` | Hostname, domain name | `clone()`, `unshare()`, `setns()` |
| **IPC** | `CLONE_NEWIPC` | SysV IPC, POSIX MQ | `clone()`, `unshare()`, `setns()` |
| **User** | `CLONE_NEWUSER` | UID/GID mapping | `clone()`, `unshare()`, `setns()` |
| **Cgroup** | `CLONE_NEWCGROUP` | Cgroup hierarchy view | `clone()`, `unshare()`, `setns()` |
| **Time** | `CLONE_NEWTIME` | Boot time, clock | `clone()`, `unshare()`, `setns()` |

### Namespace Operations

```c
// Create new namespace
clone(child_fn, stack, CLONE_NEWPID | CLONE_NEWNET | SIGCHLD, NULL);

// Join existing namespace
setns(fd, CLONE_NEWNET);  // fd from /proc/<pid>/ns/net

// Unshare from parent namespace
unshare(CLONE_NEWPID | CLONE_NEWNET);

// List namespaces
ls -l /proc/<pid>/ns/
```

### User Namespace (UID/GID Mapping)

- Maps container UID/GID to host UID/GID
- Root inside container → unprivileged outside
- `/proc/<pid>/uid_map`, `/proc/<pid>/gid_map`

```
# Container root (UID 0) → Host UID 100000
echo "0 100000 65536" > /proc/<pid>/uid_map
```

## Control Groups (cgroups)

**cgroup**: Hierarchical resource grouping and limiting.

### cgroup v1 vs v2

| Feature | v1 | v2 |
|---------|-----|-----|
| Hierarchy | Multiple (per controller) | Single unified |
| Controllers | Per-hierarchy | Unified |
| Thread support | No | Yes (threaded) |
| Interface | `/sys/fs/cgroup/<ctrl>` | `/sys/fs/cgroup/` |

### cgroup v2 Controllers

| Controller | File | Controls |
|------------|------|----------|
| **cpu** | `cpu.max`, `cpu.weight` | CPU time, weight |
| **memory** | `memory.max`, `memory.swap.max` | RAM, swap limit |
| **io** | `io.max`, `io.weight` | Block I/O bandwidth |
| **pids** | `pids.max` | Process/thread count |
| **cpuset** | `cpuset.cpus`, `cpuset.mems` | CPU/memory node affinity |
| **hugetlb** | `hugetlb.<size>.max` | Huge page limit |

### cgroup v2 Interface

```bash
# Create cgroup
mkdir /sys/fs/cgroup/mycontainer

# Set limits
echo "100000 50000" > /sys/fs/cgroup/mycontainer/cpu.max  # 50% CPU
echo "1G" > /sys/fs/cgroup/mycontainer/memory.max         # 1GB RAM
echo "8:0 10485760" > /sys/fs/cgroup/mycontainer/io.max  # 10MB/s write

# Add process
echo $$ > /sys/fs/cgroup/mycontainer/cgroup.procs

# View stats
cat /sys/fs/cgroup/mycontainer/cpu.stat
cat /sys/fs/cgroup/mycontainer/memory.current
```

### cgroup v1 (Legacy)

```bash
# Separate hierarchies per controller
mount -t cgroup -o cpu,cpuacct none /sys/fs/cgroup/cpu
mount -t cgroup -o memory none /sys/fs/cgroup/memory

echo 500000 > /sys/fs/cgroup/cpu/mycontainer/cpu.cfs_quota_us
echo 1000000 > /sys/fs/cgroup/cpu/mycontainer/cfs_period_us
echo 1G > /sys/fs/cgroup/memory/mycontainer/memory.limit_in_bytes
```

## Containers vs Virtual Machines

| Aspect | Container | Virtual Machine |
|--------|-----------|-----------------|
| **Kernel** | Shared host kernel | Guest kernel |
| **Isolation** | Namespaces + cgroups | Hardware virtualization |
| **Boot Time** | Milliseconds | Minutes |
| **Memory Overhead** | Low (MB) | High (GB) |
| **Density** | High (100s/host) | Low (10s/host) |
| **Performance** | Near-native | Near-native (with HW assist) |
| **Security** | Kernel attack surface | Hardware isolation |
| **Portability** | High (image) | Medium (VM image) |

## Container Runtimes

### Low-Level Runtimes (OCI Runtime Spec)

| Runtime | Language | Features |
|---------|----------|----------|
| **runc** | Go | Reference implementation |
| **crun** | C | Fast, lightweight |
| **runsc** (gVisor) | Go | User-space kernel (security) |
| **Kata Containers** | Rust/Go | Lightweight VM (hardware isolation) |
| **youki** | Rust | Async, memory-safe |

### Container Images (OCI Image Spec)

- **Layers**: Stacked read-only filesystems (UnionFS/OverlayFS)
- **Manifest**: JSON describing config + layers
- **Config**: Entrypoint, cmd, env, volumes, labels
- **Registry**: Distribution (Docker Hub, GHCR, quay.io)

```dockerfile
# Dockerfile example
FROM alpine:3.18
RUN apk add --no-cache nginx
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

```bash
# Build and run
docker build -t myapp .
docker run -d -p 80:80 myapp

# Podman (daemonless, rootless)
podman build -t myapp .
podman run -d -p 8080:80 myapp
```

## Container Orchestration

### Kubernetes

**Control Plane**:
- **kube-apiserver**: REST API
- **kube-scheduler**: Pod scheduling
- **kube-controller-manager**: Controllers (deployment, replica set, etc.)
- **etcd**: Distributed key-value store

**Node Components**:
- **kubelet**: Node agent (pod lifecycle)
- **kube-proxy**: Service networking (iptables/IPVS)
- **Container Runtime**: CRI (containerd, CRI-O, Docker)

**Key Objects**:
- **Pod**: Smallest unit (1+ containers, shared network/storage)
- **Deployment**: Rolling updates, rollback
- **Service**: Stable IP/DNS for pod set
- **ConfigMap/Secret**: Configuration
- **PVC/PV**: Persistent storage

### Container Networking (CNI)

- **Bridge**: Default Docker network
- **Overlay**: VXLAN/GENEVE (Flannel, Calico, Cilium)
- **Host**: Share host network namespace
- **Macvlan/Ipvlan**: Direct NIC attachment

### Container Storage (CSI)

- **CSI Driver**: Plugin for storage provisioning
- **VolumeSnapshot**: Backup/restore
- **Resize**: Online volume expansion

## Security

### Container Security

- **User Namespaces**: Root in container → non-root host
- **Capability Dropping**: `--cap-drop=ALL --cap-add=CAP_NET_BIND_SERVICE`
- **Seccomp**: Syscall filtering (default profile)
- **AppArmor/SELinux**: MAC profiles
- **Read-only RootFS**: `--read-only`
- **No New Privileges**: `--security-opt=no-new-privileges`
- **gVisor/Kata**: User-space kernel / VM isolation

### Image Security

- **Signing**: Cosign, Notary
- **Scanning**: Trivy, Grype, Snyk
- **SBOM**: Software Bill of Materials (Syft)

## Source References

1. Linux Kernel Documentation — `namespaces/`, `cgroups/`, `virtualization/`
2. OSTEP — *Operating Systems: Three Easy Pieces*, Ch. 17 (Virtual Machines)
3. Docker Documentation — https://docs.docker.com/
4. Podman Documentation — https://docs.podman.io/
5. Kubernetes Documentation — https://kubernetes.io/docs/
6. OCI Specifications — https://github.com/opencontainers/
7. `man 7 namespaces`, `man 7 cgroups`, `man 7 cgroup-v2`
