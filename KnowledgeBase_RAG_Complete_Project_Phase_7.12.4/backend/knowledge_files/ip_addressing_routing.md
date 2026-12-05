# IP Addressing and Routing

**Source**: IETF RFC 791 (IPv4), RFC 2460/8200 (IPv6), RFC 4632 (CIDR), RFC 4291 (IPv6 Addressing), RFC 4443 (ICMPv6), RFC 4271 (BGP-4), RFC 2328 (OSPFv2), RFC 5340 (OSPFv3); Tanenbaum — *Computer Networks*; Kurose & Ross — *Computer Networking*  
**Official URL**: https://www.rfc-editor.org/rfc/rfc791, https://www.rfc-editor.org/rfc/rfc8200, https://www.rfc-editor.org/rfc/rfc4632, https://www.rfc-editor.org/rfc/rfc4291, https://www.rfc-editor.org/rfc/rfc4271, https://www.rfc-editor.org/rfc/rfc2328  
**Applicable Version**: IPv4, IPv6, CIDR, BGP-4, OSPFv2/v3  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- IPv4 — Internet Protocol version 4, 32-bit addressing
- IPv6 — Internet Protocol version 6, 128-bit addressing
- CIDR — Classless Inter-Domain Routing, slash notation
- Subnet — Subnetwork, subnetting
- VLSM — Variable Length Subnet Mask
- Supernetting — Route aggregation, route summarization
- Routing — Packet forwarding, path selection
- Static Routing — Manual routes
- Dynamic Routing — Routing protocols
- IGP — Interior Gateway Protocol
- EGP — Exterior Gateway Protocol
- BGP — Border Gateway Protocol, BGP-4
- OSPF — Open Shortest Path First
- IS-IS — Intermediate System to Intermediate System
- RIP — Routing Information Protocol
- EIGRP — Enhanced Interior Gateway Routing Protocol
- ARP — Address Resolution Protocol
- NDP — Neighbor Discovery Protocol
- ICMP — Internet Control Message Protocol
- ICMPv6 — ICMP for IPv6
- Prefix Length — Slash notation, mask length
- Netmask — Subnet mask
- Gateway — Default gateway, next hop
- Next Hop — Next router on path
- Routing Table — Forwarding table, FIB
- FIB — Forwarding Information Base
- RIB — Routing Information Base
- Longest Prefix Match — LPM
- ECMP — Equal-Cost Multi-Path

## Definitions and Core Concepts

### IP Addressing

**IP Address**: Numerical identifier for a network interface. Two versions in use:

**IPv4** (RFC 791): 32-bit address, dotted-decimal notation (e.g., 192.168.1.1)
- Address space: 2³² ≈ 4.3 billion addresses
- Classes (historical): Class A (/8), B (/16), C (/24) — deprecated by CIDR
- Private ranges (RFC 1918): 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16
- Special: 127.0.0.0/8 (loopback), 169.254.0.0/16 (link-local), 224.0.0.0/4 (multicast)

**IPv6** (RFC 8200, RFC 4291): 128-bit address, hexadecimal colon-separated (e.g., 2001:db8::1)
- Address space: 2¹²⁸ ≈ 3.4×10³⁸ addresses
- Notation: 8 groups of 4 hex digits, :: compression for zeros
- Types: Unicast (global, link-local, unique local), Multicast, Anycast
- Special: ::1 (loopback), fe80::/10 (link-local), fc00::/7 (ULA), ff00::/8 (multicast)
- No broadcast; uses multicast (ff02::1 all-nodes, ff02::2 all-routers)

### CIDR (Classless Inter-Domain Routing) — RFC 4632

**CIDR** replaces classful addressing with variable-length prefix notation.

**Notation**: `IP_address/prefix_length` (e.g., 192.168.1.0/24, 2001:db8::/32)
- Prefix length = number of leading bits defining network portion
- IPv4 max: /32 (single host); IPv6 max: /128

**Subnet Mask** (IPv4): 32-bit mask where network bits = 1, host bits = 0
- /24 = 255.255.255.0
- /26 = 255.255.255.192
- /30 = 255.255.255.252 (point-to-point)

**Calculations**:
- Network address = IP AND Mask
- Broadcast (IPv4) = Network address OR (NOT Mask)
- Hosts per subnet = 2^(32 - prefix) - 2 (IPv4); 2^(128 - prefix) (IPv6, no broadcast)

### Subnetting and VLSM

**Subnetting**: Dividing a network into smaller subnets by borrowing host bits.
- Borrowing n host bits → 2ⁿ subnets, each with 2^(h-n) - 2 hosts (IPv4)

**VLSM (Variable Length Subnet Mask)**: Using different prefix lengths within same network for efficient allocation.
- Example: 192.168.1.0/24 → /26 (62 hosts) + /27 (30 hosts) + two /28 (14 hosts each)

**Supernetting / Route Aggregation**: Combining contiguous prefixes into shorter prefix.
- 192.168.0.0/24 + 192.168.1.0/24 → 192.168.0.0/23
- Requires contiguous, same prefix length, aligned boundaries

### IP Address Assignment

| Method | IPv4 | IPv6 |
|--------|------|------|
| **Static** | Manual config | Manual / DHCPv6 |
| **DHCP** | DHCPv4 (RFC 2131) | DHCPv6 (RFC 8415) |
| **SLAAC** | N/A | Stateless Address Autoconfig (RFC 4862) |
| **Link-local** | 169.254.0.0/16 (APIPA) | fe80::/10 (automatic) |

## Routing Fundamentals

### Routing Table / FIB

**Routing Information Base (RIB)**: Control-plane database of all learned routes.
**Forwarding Information Base (FIB)**: Data-plane optimized structure for packet forwarding.

**Route Entry**:
```
Destination/Prefix → Next Hop / Outgoing Interface [Metric, Admin Distance, Source]
```

**Longest Prefix Match (LPM)**: Packet forwarded to route with longest matching prefix.
- Example: Packet to 192.168.1.5 matches 192.168.1.0/24 over 192.168.0.0/16

### Static vs Dynamic Routing

| Type | Description | Pros | Cons |
|------|-------------|------|------|
| **Static** | Manual route configuration | Simple, predictable, no overhead | Doesn't adapt, doesn't scale |
| **Dynamic** | Routing protocols exchange info | Adapts to changes, scales | Complexity, convergence time, overhead |

### Routing Protocols

#### Interior Gateway Protocols (IGP) — Within Autonomous System

| Protocol | Type | Metric | Convergence | Use Case |
|----------|------|--------|-------------|----------|
| **RIP v2** | Distance Vector | Hop count (max 15) | Slow | Small, simple networks |
| **EIGRP** | Advanced DV | Bandwidth, delay, load, reliability | Fast | Cisco environments |
| **OSPF** | Link State | Cost (bandwidth-based) | Fast | Enterprise, ISP |
| **IS-IS** | Link State | Cost | Fast | Large ISP backbones |

**OSPF (RFC 2328, RFC 5340 for IPv6)**:
- Hierarchical areas (Area 0 = backbone)
- LSA flooding, SPF (Dijkstra) calculation
- Authentication, summarization, stub/NSSA areas

#### Exterior Gateway Protocols (EGP) — Between Autonomous Systems

**BGP-4 (RFC 4271)**:
- Path Vector protocol
- Attributes: AS_PATH, NEXT_HOP, LOCAL_PREF, MED, COMMUNITY, ORIGIN
- Policy-based routing (import/export filters)
- iBGP (internal) vs eBGP (external)
- Route reflection, confederations for scaling
- IPv6: MP-BGP (RFC 4760)

### Address Resolution

**ARP (Address Resolution Protocol) — RFC 826**
- IPv4 → MAC mapping on same LAN
- Request broadcast, reply unicast
- Cache timeout (typically 60-300s)
- Gratuitous ARP: detect duplicates, update caches

**NDP (Neighbor Discovery Protocol) — RFC 4861**
- IPv6 equivalent of ARP + more
- Uses ICMPv6 messages: NS (Neighbor Solicitation), NA (Neighbor Advertisement), RS/RA (Router Solicitation/Advertisement)
- Duplicate Address Detection (DAD)
- Redirect, Prefix Discovery, MTU Discovery

### ICMP / ICMPv6

**ICMP (RFC 792)**: Error reporting, diagnostics
- Echo Request/Reply (ping)
- Destination Unreachable, Time Exceeded, Parameter Problem
- Redirect, Time Exceeded (TTL=0)

**ICMPv6 (RFC 4443)**: Integrated with NDP
- Packet Too Big (PMTUD)
- Time Exceeded, Parameter Problem
- Echo Request/Reply
- Neighbor Solicitation/Advertisement

### Routing Table Operations

**Administrative Distance** (preference for route source):
| Source | AD (Cisco) |
|--------|------------|
| Connected | 0 |
| Static | 1 |
| eBGP | 20 |
| EIGRP | 90 |
| OSPF | 110 |
| IS-IS | 115 |
| RIP | 120 |
| iBGP | 200 |

**ECMP (Equal-Cost Multi-Path)**: Multiple next-hops with same metric → load balancing.

### Troubleshooting Commands

```bash
# IPv4
ping 8.8.8.8
traceroute 8.8.8.8
ip route show
ip neigh show
arp -a

# IPv6
ping6 2001:4860:4860::8888
traceroute6 2001:4860:4860::8888
ip -6 route show
ip -6 neigh show

# Routing protocols
show ip route          # Cisco
show ip bgp
show ip ospf neighbor
birdc show route       # BIRD
```

## Source References

1. RFC 791 — Internet Protocol (IPv4)
2. RFC 8200 / RFC 2460 — Internet Protocol, Version 6 (IPv6) Specification
3. RFC 4291 — IP Version 6 Addressing Architecture
4. RFC 4632 — Classless Inter-Domain Routing (CIDR)
5. RFC 4271 — A Border Gateway Protocol 4 (BGP-4)
6. RFC 2328 — OSPF Version 2
7. RFC 5340 — OSPF for IPv6
8. RFC 4271 — BGP-4
9. RFC 4271 / RFC 4760 — Multiprotocol Extensions for BGP-4
10. RFC 4861 — Neighbor Discovery for IP version 6 (NDP)
11. RFC 4443 — ICMPv6
12. Kurose & Ross — *Computer Networking: A Top-Down Approach*, 8th ed.
