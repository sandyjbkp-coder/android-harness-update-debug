# OSI and TCP/IP Models

**Source**: IETF RFC 1122, RFC 1180, RFC 3439; Tanenbaum — *Computer Networks*; Kurose & Ross — *Computer Networking: A Top-Down Approach*; Stallings — *Data and Computer Communications*  
**Official URL**: https://www.rfc-editor.org/rfc/rfc1122, https://www.rfc-editor.org/rfc/rfc3439  
**Applicable Version**: TCP/IP model (Internet protocol suite), OSI Reference Model (ISO/IEC 7498-1)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- OSI Model — Open Systems Interconnection Reference Model, ISO/IEC 7498-1, seven-layer model
- TCP/IP Model — Internet Protocol Suite, DoD Model, four-layer model, five-layer model
- OSI Layer 1 — Physical Layer, PHY
- OSI Layer 2 — Data Link Layer, DLL, MAC sublayer, LLC sublayer
- OSI Layer 3 — Network Layer
- OSI Layer 4 — Transport Layer
- OSI Layer 5 — Session Layer
- OSI Layer 6 — Presentation Layer
- OSI Layer 7 — Application Layer
- TCP/IP Link Layer — Network Access Layer, Network Interface Layer
- TCP/IP Internet Layer — Network Layer
- TCP/IP Transport Layer — Host-to-Host Layer
- TCP/IP Application Layer — Process Layer
- Encapsulation — Protocol Data Unit (PDU), headers, trailers
- Decapsulation — Header stripping
- Protocol Stack — Protocol Suite

## Definitions and Core Concepts

### OSI Reference Model (ISO/IEC 7498-1)

The OSI model is a conceptual framework standardizing communication functions into seven layers. Each layer provides services to the layer above and uses services from the layer below.

| Layer | Name | Protocol Data Unit (PDU) | Key Functions | Examples |
|-------|------|--------------------------|---------------|----------|
| 7 | **Application** | Data | User interface, network services | HTTP, FTP, SMTP, DNS, SSH |
| 6 | **Presentation** | Data | Translation, encryption, compression | SSL/TLS, MIME, ASCII/UTF-8, JPEG, MPEG |
| 5 | **Session** | Data | Session management, dialog control | NetBIOS, RPC, PPTP, SIP |
| 4 | **Transport** | Segment (TCP) / Datagram (UDP) | End-to-end delivery, reliability, flow control | TCP, UDP, SCTP, DCCP |
| 3 | **Network** | Packet / Datagram | Routing, logical addressing, fragmentation | IP (IPv4/IPv6), ICMP, IPsec, OSPF, BGP |
| 2 | **Data Link** | Frame | Framing, MAC addressing, error detection | Ethernet (802.3), Wi-Fi (802.11), PPP, Frame Relay |
| 1 | **Physical** | Bits | Bit transmission, signaling, media | Copper (twisted pair), fiber, radio, DSL, SONET |

### TCP/IP Model (Internet Protocol Suite)

The TCP/IP model is a practical implementation-oriented model with four (sometimes five) layers. It predates OSI and forms the basis of the Internet.

| Layer | Name | Corresponding OSI Layers | Key Protocols |
|-------|------|--------------------------|---------------|
| 4 | **Application** | 5, 6, 7 | HTTP, FTP, SMTP, DNS, DHCP, SSH, TLS |
| 3 | **Transport** | 4 | TCP, UDP, SCTP, DCCP, QUIC |
| 2 | **Internet** | 3 | IPv4, IPv6, ICMP, ICMPv6, IPsec, ARP, RARP |
| 1 | **Link** (Network Access) | 1, 2 | Ethernet, Wi-Fi, PPP, DSL, DOCSIS, MPLS |

**Five-layer variant** (common in textbooks): splits Link into **Physical** (Layer 1) and **Data Link** (Layer 2), aligning with OSI Layers 1-2.

## Comparison: OSI vs TCP/IP

| Aspect | OSI Model | TCP/IP Model |
|--------|-----------|--------------|
| **Origin** | ISO standard (1984) | ARPANET/DoD practical implementation |
| **Layers** | 7 (theoretical) | 4 or 5 (practical) |
| **Approach** | Top-down, general reference | Bottom-up, protocol-centric |
| **Layer 5-7** | Distinct Session, Presentation, Application | Combined into Application |
| **Layer 1-2** | Distinct Physical, Data Link | Often combined as Link/Network Access |
| **Protocol binding** | Strict layer separation | Protocols span layers (e.g., ARP spans Link/Internet) |
| **Adoption** | Reference/teaching | Actual Internet implementation |

## Encapsulation and Decapsulation

**Encapsulation** (sender): Each layer adds header (and trailer at Data Link) to data from upper layer.

```
Application Data
    ↓ + Transport Header (TCP/UDP)
Transport Segment
    ↓ + Network Header (IP)
Network Packet
    ↓ + Data Link Header + Trailer
Data Link Frame
    ↓ Physical encoding
Bits on Wire
```

**Decapsulation** (receiver): Reverse process — each layer strips its header, processes, passes payload up.

**Protocol Data Units (PDUs)** by layer:
- Application: Data
- Transport: Segment (TCP) / Datagram (UDP)
- Network: Packet / Datagram
- Data Link: Frame
- Physical: Bits

## Key Protocols by Layer

### Application Layer (OSI 7 / TCP/IP 4)
- **HTTP/HTTPS**: Web transfer (port 80/443)
- **DNS**: Name resolution (port 53)
- **SMTP/IMAP/POP3**: Email (ports 25, 143/993, 110/995)
- **SSH**: Secure remote access (port 22)
- **FTP/SFTP**: File transfer (ports 20/21, 22)
- **DHCP**: Address assignment (ports 67/68)
- **TLS/SSL**: Encryption (operates at Presentation/Session in OSI, between Transport and Application in TCP/IP)

### Transport Layer (OSI 4 / TCP/IP 3)
- **TCP**: Reliable, ordered, connection-oriented, flow/congestion control
- **UDP**: Unreliable, connectionless, minimal overhead
- **SCTP**: Multi-streaming, multi-homing
- **QUIC**: UDP-based, encrypted, multiplexed (HTTP/3)

### Network/Internet Layer (OSI 3 / TCP/IP 2)
- **IPv4**: 32-bit addressing, fragmentation, best-effort delivery
- **IPv6**: 128-bit addressing, no fragmentation, flow labels, extension headers
- **ICMP/ICMPv6**: Error reporting, diagnostics (ping, traceroute)
- **IPsec**: Encryption/authentication at network layer
- **Routing**: OSPF, IS-IS (interior), BGP (exterior)

### Data Link Layer (OSI 2 / TCP/IP Link)
- **Ethernet (802.3)**: CSMA/CD (half-duplex), switched (full-duplex), MAC addressing
- **Wi-Fi (802.11)**: CSMA/CA, WPA/WPA2/WPA3 security
- **PPP**: Point-to-point links
- **ARP**: IPv4 to MAC mapping
- **NDP**: IPv6 neighbor discovery

### Physical Layer (OSI 1 / TCP/IP Link/Physical)
- **Copper**: Twisted pair (Cat5e/6/6a/7/8), coaxial, DSL
- **Fiber**: Single-mode (SMF), multi-mode (MMF), SONET/SDH
- **Wireless**: Radio (Wi-Fi, cellular, satellite), microwave
- **Encoding**: NRZ, Manchester, 4B/5B, 8b/10b, 64b/66b, PAM4

## Cross-Layer Interactions

- **ARP**: Spans Link + Internet (resolves IPv4 to MAC)
- **DHCP**: Spans Application + Link (address assignment)
- **TLS**: Operates between Transport and Application
- **QoS/DiffServ**: Spans Network + Data Link (priority marking)
- **MPLS**: "Layer 2.5" — label switching between Data Link and Network

## Source References

1. ISO/IEC 7498-1:1994 — Information technology — Open Systems Interconnection — Basic Reference Model
2. RFC 1122 — Requirements for Internet Hosts — Communication Layers
3. RFC 1180 — A TCP/IP Tutorial
4. RFC 3439 — Some Internet Architectural Guidelines and Philosophy
5. Tanenbaum, Wetherall — *Computer Networks*, 5th ed., Pearson, 2011
6. Kurose, Ross — *Computer Networking: A Top-Down Approach*, 8th ed., Pearson, 2020
7. Stallings — *Data and Computer Communications*, 10th ed., Pearson, 2013
