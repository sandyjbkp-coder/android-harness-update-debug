# TCP and UDP

**Source**: IETF RFC 793 (TCP), RFC 768 (UDP), RFC 5681 (TCP Congestion Control), RFC 2581 (TCP Congestion Control), RFC 3168 (ECN), RFC 6298 (RTO Calculation), RFC 7323 (TCP Extensions); TCP/IP Illustrated Vol. 1 (Stevens); CS:APP Ch. 11  
**Official URL**: https://www.rfc-editor.org/rfc/rfc793, https://www.rfc-editor.org/rfc/rfc768, https://www.rfc-editor.org/rfc/rfc5681  
**Applicable Version**: TCP (RFC 793, RFC 7323), UDP (RFC 768)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- TCP — Transmission Control Protocol
- UDP — User Datagram Protocol
- TCP Handshake — Three-Way Handshake, SYN-SYN/ACK-ACK
- TCP State Machine — CLOSED, LISTEN, SYN_SENT, SYN_RCVD, ESTABLISHED, FIN_WAIT_1, FIN_WAIT_2, CLOSE_WAIT, LAST_ACK, TIME_WAIT
- SYN — Synchronize
- ACK — Acknowledgment
- FIN — Finish
- RST — Reset
- SEQ — Sequence Number
- ACK Number — Acknowledgment Number
- Window — Sliding Window, Flow Control
- Congestion Control — Slow Start, Congestion Avoidance, Fast Retransmit, Fast Recovery
- CWND — Congestion Window
- RWND — Receive Window
- SSTHRESH — Slow Start Threshold
- MSS — Maximum Segment Size
- RTT — Round-Trip Time
- RTO — Retransmission Timeout
- SACK — Selective Acknowledgment
- Fast Retransmit — Three Duplicate ACKs
- Fast Recovery — Congestion Avoidance after Fast Retransmit
- ECN — Explicit Congestion Notification
- Timestamps — TCP Timestamps Option
- Window Scaling — Window Scale Option
- SACK Permitted — Selective Acknowledgment Option

## Definitions and Core Concepts

### UDP (User Datagram Protocol) — RFC 768

**UDP** is a minimal, connectionless, unreliable transport protocol. It adds only port addressing, optional checksum, and multiplexing on top of IP.

**UDP Header** (8 bytes):
```
 0      7 8     15 16    23 24    31
+--------+--------+--------+--------+
| Source Port | Destination Port |
+--------+--------+--------+--------+
| Length | Checksum |
+--------+--------+--------+--------+
```

**Characteristics**:
- **Connectionless**: No handshake, no state
- **Unreliable**: No delivery guarantee, no ordering
- **No flow control / congestion control**
- **Message-oriented**: Preserves message boundaries
- **Low overhead**: 8-byte header
- **Use cases**: DNS, DHCP, streaming, gaming, VoIP, SNMP, NTP

**UDP Checksum**: Covers pseudo-header (src/dst IP, protocol, length), UDP header, and data. Optional in IPv4, mandatory in IPv6.

### TCP (Transmission Control Protocol) — RFC 793, RFC 7323

**TCP** provides reliable, ordered, byte-stream delivery over IP. Connection-oriented with full-duplex communication.

**TCP Header** (20-60 bytes):
```
 0      7 8     15 16    23 24    31
+--------+--------+--------+--------+
| Source Port | Destination Port |
+--------+--------+--------+--------+
| Sequence Number |
+--------+--------+--------+--------+
| Acknowledgment Number |
+--------+--------+--------+--------+
| Data Offset | Reserved | Flags | Window Size |
+--------+--------+--------+--------+
| Checksum | Urgent Pointer |
+--------+--------+--------+--------+
| Options (variable) |
+--------+--------+--------+--------+
```

**TCP Flags** (6 bits in standard header, 8 with ECN/CWR):
- **URG**: Urgent pointer valid
- **ACK**: Acknowledgment number valid
- **PSH**: Push (deliver to application immediately)
- **RST**: Reset connection
- **SYN**: Synchronize sequence numbers
- **FIN**: Finish (sender done)

## TCP Three-Way Handshake

```
Client                                          Server
  |                                               |
  |----------- SYN (seq=x) ---------------------->|
  |                                               |
  |<---------- SYN-ACK (seq=y, ack=x+1) ---------|
  |                                               |
  |----------- ACK (ack=y+1) -------------------->|
  |                                               |
  |           ESTABLISHED                        |
```

**States**:
- Client: CLOSED → SYN_SENT → ESTABLISHED
- Server: LISTEN → SYN_RCVD → ESTABLISHED

**Connection Termination** (Four-Way Handshake):
```
Active Closer                          Passive Closer
  |                                       |
  |----------- FIN ---------------------->|
  |                                       |
  |<---------- ACK -----------------------|
  |                                       |
  |                    (CLOSE_WAIT)       |
  |                    (LAST_ACK)         |
  |<---------- FIN -----------------------|
  |                                       |
  |----------- ACK ---------------------->|
  |                                       |
  |         TIME_WAIT (2*MSL)             |
  |                                       |
```

## TCP State Machine

```
CLOSED → (active open) → SYN_SENT → SYN_RCVD → ESTABLISHED
  ↑                                              ↓
  │                    (passive open)            │
  │                   LISTEN ←──────────────────┘
  │                                              ↓
  └────────────────────────────────────────────── FIN_WAIT_1
         (active close)                              ↓
                                        FIN_WAIT_2 → TIME_WAIT → CLOSED
                                                        ↑
                                  (passive close)     │
                                        CLOSE_WAIT ←──┘
                                                  ↓
                                                LAST_ACK
                                                  ↓
                                                 CLOSED
```

**Key States**:
- **LISTEN**: Passive open, awaiting SYN
- **SYN_SENT**: Active open, SYN sent
- **SYN_RCVD**: SYN received, SYN-ACK sent
- **ESTABLISHED**: Normal data transfer
- **FIN_WAIT_1**: Active close, FIN sent
- **FIN_WAIT_2**: FIN ACKed, awaiting peer FIN
- **CLOSE_WAIT**: Passive close, FIN received, ACK sent
- **LAST_ACK**: Passive close, FIN sent, awaiting ACK
- **TIME_WAIT**: 2×MSL (typically 60s) to ensure peer received final ACK

## Reliability Mechanisms

### Sequence Numbers
- 32-bit, byte-oriented
- Initial Sequence Number (ISN) randomized (RFC 6528)
- SYN/FIN consume 1 sequence number each

### Acknowledgments
- Cumulative ACK: ACK number = next expected byte
- Delayed ACK (typically 200-500ms, max 2 segments)

### Retransmission
- **Timeout-based**: RTO = SRTT + 4×RTTVAR (RFC 6298)
- **Fast Retransmit**: 3 duplicate ACKs → retransmit without waiting
- **Fast Recovery**: Reduce cwnd, enter congestion avoidance

### Selective Acknowledgment (SACK) — RFC 2018
- Allows receiver to report non-contiguous blocks
- Sender retransmits only missing segments

### Out-of-Order Delivery
- Receiver buffers out-of-order segments
- Delivers in-order to application

## Flow Control

**Sliding Window**: Receiver advertises **rwnd** (receive window)
- Sender maintains: `window = min(cwnd, rwnd)`
- Zero window → sender probes with zero-window probes

**Window Scaling** (RFC 1323): Scale factor (0-14) shifts window left
- Allows windows > 64KB (up to 1GB)

## Congestion Control (RFC 5681, RFC 3168)

### Four Algorithms

**1. Slow Start** (exponential growth):
```
cwnd = 1 MSS (or 10 MSS per RFC 6928)
for each ACK: cwnd += MSS
until cwnd ≥ ssthresh or loss
```

**2. Congestion Avoidance** (additive increase):
```
for each RTT: cwnd += MSS * MSS / cwnd
```
(linear growth ~1 MSS per RTT)

**3. Fast Retransmit** (3 duplicate ACKs):
- Retransmit lost segment immediately
- `ssthresh = max(cwnd/2, 2*MSS)`
- `cwnd = ssthresh + 3*MSS`

**4. Fast Recovery**:
- Inflate cwnd for each dup ACK
- On new ACK: deflate to ssthresh, enter Congestion Avoidance

### Congestion Window (cwnd) and ssthresh

```
Initial: cwnd = 10 MSS, ssthresh = 65535

Loss (timeout):
  ssthresh = cwnd/2
  cwnd = 1 MSS
  → Slow Start

Loss (3 dup ACKs):
  ssthresh = cwnd/2
  cwnd = ssthresh + 3 MSS
  → Fast Recovery
```

### ECN (Explicit Congestion Notification) — RFC 3168
- IP header: ECT (ECN-Capable Transport) + CE (Congestion Experienced)
- TCP: ECE (ECN-Echo), CWR (Congestion Window Reduced) flags
- Router marks CE instead of dropping → receiver echoes ECE → sender reduces cwnd

## TCP Extensions (RFC 7323)

| Option | Purpose |
|--------|---------|
| **Window Scale** | Shift window left (scale 0-14) |
| **Timestamps** | RTT measurement, PAWS (Protection Against Wrapped Sequence) |
| **SACK Permitted** | Enable Selective Acknowledgment |

## UDP vs TCP Comparison

| Feature | UDP | TCP |
|---------|-----|-----|
| Connection | No | Yes (3-way handshake) |
| Reliability | None | Full (ACK, retransmit) |
| Ordering | No | Yes (sequence numbers) |
| Flow Control | No | Sliding window |
| Congestion Control | No | Yes (4 algorithms) |
| Overhead | 8 bytes | 20-60 bytes |
| Latency | Lower (no handshake) | Higher (3-way handshake) |
| Head-of-line Blocking | No | Yes |
| Use Cases | DNS, streaming, gaming | Web, email, file transfer |

## TCP Performance

### Throughput Formula (Mathis et al.)
```
Throughput ≤ (MSS / RTT) × (1 / sqrt(p))
where p = loss rate
```

### Optimization Techniques
- **Nagle's Algorithm** (RFC 896): Buffer small writes (disable with TCP_NODELAY)
- **Delayed ACK**: Reduce ACK traffic
- **TSO/LRO/GRO**: Hardware offload (TCP Segmentation Offload, Large Receive Offload, Generic Receive Offload)
- **TFO (TCP Fast Open)**: Data in SYN (RFC 7413)

## Source References

1. RFC 793 — Transmission Control Protocol
2. RFC 768 — User Datagram Protocol
3. RFC 7323 — TCP Extensions for High Performance
4. RFC 5681 — TCP Congestion Control
5. RFC 3168 — The Addition of Explicit Congestion Notification (ECN) to IP
6. RFC 6298 — Computing TCP's Retransmission Timer
7. RFC 2018 — TCP Selective Acknowledgment Options
8. Stevens — *TCP/IP Illustrated, Volume 1: The Protocols*, Addison-Wesley, 1994
