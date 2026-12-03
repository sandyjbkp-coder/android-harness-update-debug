# DNS (Domain Name System)

**Source**: IETF RFC 1034, RFC 1035, RFC 2181, RFC 2308, RFC 6891 (EDNS), RFC 4033/4034/4035 (DNSSEC), RFC 7816 (QNAME Minimization), RFC 7871 (Client Subnet), RFC 7766 (DNS over TCP), RFC 8484 (DNS over HTTPS), RFC 7858 (DNS over TLS); Cricket Liu & Paul Albitz — *DNS and BIND*  
**Official URL**: https://www.rfc-editor.org/rfc/rfc1035, https://www.rfc-editor.org/rfc/rfc1035, https://www.rfc-editor.org/rfc/rfc4033  
**Applicable Version**: DNS protocol, DNSSEC, DoH, DoT, EDNS(0)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- DNS — Domain Name System
- DNSSEC — DNS Security Extensions
- Resolver — Recursive Resolver, Stub Resolver
- Authoritative Server — Auth Server, Nameserver
- Root Server — Root Nameserver, Root Zone
- TLD — Top-Level Domain
- SLD — Second-Level Domain
- FQDN — Fully Qualified Domain Name
- Zone — DNS Zone
- Zone Transfer — AXFR, IXFR
- Record Types — A, AAAA, CNAME, MX, NS, TXT, SOA, PTR, SRV, CAA, TLSA, DS
- TTL — Time to Live
- Recursive Resolution — Recursive Query
- Iterative Query — Non-recursive Query
- Caching — DNS Cache, TTL-based Expiration
- EDNS — Extension Mechanisms for DNS (EDNS0)
- DNSSEC — DNS Security Extensions
- DoH — DNS over HTTPS
- DoT — DNS over TLS
- QNAME Minimization
- EDNS Client Subnet (ECS)
- NXDOMAIN — Non-Existent Domain
- SERVFAIL — Server Failure
- REFUSED — Query Refused
- Authoritative Answer — AA Flag
- Recursion Desired — RD Flag
- Recursion Available — RA Flag
- Truncated — TC Flag

## Definitions and Core Concepts

### DNS Overview

**DNS (Domain Name System)** is a hierarchical, distributed database mapping domain names to IP addresses and other resources. It operates as a distributed, hierarchical database with caching.

**Key Properties**:
- Hierarchical namespace (root → TLD → SLD → subdomains)
- Distributed administration (delegation)
- Caching with TTL-based expiration
- UDP port 53 (primary), TCP port 53 (large responses, zone transfers)
- UDP for queries < 512 bytes (traditional), larger with EDNS
- Response codes: NOERROR, NXDOMAIN, SERVFAIL, REFUSED, NOTIMP

### DNS Name Space

```
. (root)
├── com (TLD)
│   ├── example.com (SLD)
│   │   ├── www.example.com
│   │   ├── mail.example.com
│   │   └── api.example.com
│   └── google.com
├── org
├── net
├── io
├── . (root servers)
└── arpa (reverse DNS)
    ├── in-addr.arpa (IPv4 PTR)
    └── ip6.arpa (IPv6 PTR)
```

**FQDN**: Fully Qualified Domain Name ends with trailing dot (e.g., `www.example.com.`)

### DNS Resource Records (RR)

| Type | Value | Purpose |
|------|-------|---------|
| **A** | IPv4 address | Forward lookup |
| **AAAA** | IPv6 address | Forward lookup (IPv6) |
| **CNAME** | Canonical name | Alias |
| **MX** | Mail exchanger (priority, host) | Email routing |
| **NS** | Name server | Delegation |
| **TXT** | Text | Arbitrary text (SPF, DKIM, verification) |
| **SOA** | Start of Authority | Zone metadata |
| **PTR** | Pointer | Reverse DNS (IP → name) |
| **SRV** | Service (priority, weight, port, target) | Service discovery |
| **CAA** | Certification Authority Authorization | TLS cert issuance control |
| **TLSA** | TLS Association | DANE (DNS-based Auth) |
| **DS** | Delegation Signer | DNSSEC delegation |
| **DNSKEY** | DNSKEY | DNSSEC public key |

### SOA Record (Start of Authority)

```
example.com. IN SOA ns1.example.com. hostmaster.example.com. (
    2026112501 ; serial
    3600       ; refresh (1h)
    1800       ; retry (30m)
    604800     ; expire (1w)
    86400      ; minimum TTL (1d)
)
```

- **Serial**: Incremented on each change
- **Refresh**: Secondary checks primary interval
- **Retry**: Retry interval after failed refresh
- **Expire**: Max time secondary serves data without refresh
- **Minimum**: Negative caching TTL (NXDOMAIN)

## DNS Resolution

### Recursive Resolution (Full Resolution)

```
Client → Stub Resolver → Recursive Resolver → Root Server → TLD Server → Authoritative Server
                                                                             ↑
                                                                             └─ Returns answer
```

**Steps**:
1. **Stub resolver** (client OS/library) sends query to recursive resolver
2. **Recursive resolver** checks cache; if miss:
   - Queries **root server** (.) → returns TLD NS records
   - Queries **TLD server** (e.g., .com) → returns SLD NS records
   - Queries **authoritative server** (example.com) → returns answer
3. **Recursive resolver** caches result, returns to client

### Iterative Query (Non-Recursive)

- Resolver asks server; server returns best answer it has (referral or answer)
- Client follows referrals itself
- Used by authoritative servers and root/TLD servers

### DNS Flags (Header)

| Flag | Bit | Meaning |
|------|-----|---------|
| **QR** | 0 | Query (0) / Response (1) |
| **AA** | 10 | Authoritative Answer |
| **TC** | 11 | Truncated (response > 512 bytes) |
| **RD** | 8 | Recursion Desired |
| **RA** | 7 | Recursion Available |
| **Z** | 9 | Reserved (zero) |
| **AD** | 11 | Authenticated Data (DNSSEC) |
| **CD** | 10 | Checking Disabled (DNSSEC) |
| **RCODE** | 12-15 | Response Code (0=NOERROR, 3=NXDOMAIN, 2=SERVFAIL, 5=REFUSED) |

### EDNS (Extension Mechanisms for DNS) — RFC 6891

- **OPT pseudo-record** in additional section
- Larger UDP payload size (up to 4096+ bytes)
- Flags: DO (DNSSEC OK)
- Options: Client Subnet (ECS), Cookie, Padding, etc.

## DNS Caching

### TTL (Time to Live)

- Seconds a record may be cached
- Decremented by each cache; expires at 0
- Minimum TTL from SOA used for negative caching

### Cache Hierarchy

| Cache | Scope | Typical TTL |
|-------|-------|-------------|
| **Stub Resolver** | OS/library | Seconds-minutes |
| **Recursive Resolver** | ISP, public DNS | TTL (up to days) |
| **Authoritative** | Zone apex | TTL from zone |

### Negative Caching

- NXDOMAIN, NODATA cached per SOA MINIMUM TTL
- Prevents repeated queries for non-existent names

## DNSSEC (DNS Security Extensions) — RFC 4033/4034/4035

### Goal
Authenticity and integrity of DNS data (not confidentiality).

### Records Added
- **DNSKEY**: Public key (ZSK, KSK)
- **RRSIG**: Signature for RRset
- **DS**: Delegation Signer (hash of child's KSK)
- **NSEC/NSEC3**: Proof of non-existence (authenticated denial)

### Chain of Trust

```
Root (.) → KSK → DS in root zone
    ↓
TLD (.com) → KSK → DS in .com zone
    ↓
SLD (example.com) → KSK/ZSK → DS in example.com zone
    ↓
Records (www.example.com) → RRSIG signed by ZSK
```

### Validation Process

1. Resolver fetches DNSKEY for zone
2. Verifies RRSIG on RRset with DNSKEY
3. Follows DS → DNSKEY chain to trust anchor (root KSK)
4. Validates signatures along chain

### Key Rollover
- **KSK (Key Signing Key)**: Signs DNSKEY, long-lived, published in parent as DS
- **ZSK (Zone Signing Key)**: Signs zone records, rotated frequently

## Reverse DNS (PTR Records)

- **IPv4**: `1.2.3.4` → `4.3.2.1.in-addr.arpa` PTR
- **IPv6**: `2001:db8::1` → `1.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.0.8.b.d.0.1.0.0.2.ip6.arpa` PTR
- Used for: Mail server verification, logging, diagnostics

## DNS over TLS (DoT) — RFC 7858

- DNS over TLS on port 853
- Encrypts entire DNS exchange
- Authentication via server certificate
- Stub resolver → DoT resolver

## DNS over HTTPS (DoH) — RFC 8484

- DNS queries over HTTPS (port 443)
- JSON or wire format in HTTP body
- Bypasses network DNS filtering
- Centralization concerns (centralized resolvers)

## QNAME Minimization — RFC 7816

- Resolver sends minimal QNAME to authoritative servers
- Only sends labels needed for delegation
- Privacy improvement (less data to upstream)

## EDNS Client Subnet (ECS) — RFC 7871

- Resolver sends client subnet to authoritative server
- Enables geo-based routing (CDN)
- Privacy trade-off

## DNS over TCP — RFC 7766

- DNS over TCP port 53
- Required for responses > 512 bytes (without EDNS)
- Zone transfers (AXFR/IXFR)
- DoT/DoH use TCP/TLS underneath

## Zone Transfers

- **AXFR** (Full): Full zone copy
- **IXFR** (Incremental): Only changes since last serial
- Typically over TCP, authenticated (TSIG)

## Common DNS Issues

| Issue | Cause | Resolution |
|-------|-------|------------|
| NXDOMAIN | Domain doesn't exist | Check spelling, registration |
| SERVFAIL | Resolver/server error | Check resolver logs, authoritative health |
| Timeout | Firewall, network, server down | Check connectivity, server status |
| Stale cache | TTL not expired | Wait TTL, flush cache (`ipconfig /flushdns`, `systemd-resolve --flush-caches`) |
| Split horizon | Different answers internal/external | Split-view DNS, views in BIND |

## Source References

1. RFC 1034 — Domain Names - Concepts and Facilities
2. RFC 1035 — Domain Names - Implementation and Specification
3. RFC 2181 — Clarifications to the DNS Specification
4. RFC 2308 — Negative Caching of DNS Queries
5. RFC 4033/4034/4035 — DNS Security Introduction and Requirements / Resource Records / Protocol Modifications
5. RFC 6891 — Extension Mechanisms for DNS (EDNS(0))
6. RFC 7816 — QNAME Minimization
7. RFC 7871 — Client Subnet in DNS Queries
8. RFC 7766 — DNS over TCP
9. RFC 8484 — DNS over HTTPS (DoH)
9. RFC 7858 — DNS over TLS (DoT)
10. Liu & Albitz — *DNS and BIND*, 5th ed., O'Reilly, 2006
