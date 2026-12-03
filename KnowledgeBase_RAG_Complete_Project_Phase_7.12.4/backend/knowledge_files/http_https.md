# HTTP and HTTPS

**Source**: IETF RFC 7230/7231/7232/7233/7234/7235 (HTTP/1.1), RFC 7540 (HTTP/2), RFC 7541 (HPACK), RFC 9110/9111/9112/9113/9114 (HTTP Semantics/HTTP/1.1/HTTP/2/HTTP/3), RFC 9114 (HTTP/3), RFC 8441 (QUIC), RFC 7540 (HTTP/2), RFC 2818 (HTTPS), RFC 5246 (TLS 1.2), RFC 8446 (TLS 1.3); Fielding — *Architectural Styles and the Design of Network-based Software Architectures* (REST)  
**Official URL**: https://www.rfc-editor.org/rfc/rfc9110, https://www.rfc-editor.org/rfc/rfc9113, https://www.rfc-editor.org/rfc/rfc9114, https://www.rfc-editor.org/rfc/rfc8446  
**Applicable Version**: HTTP/1.1 (RFC 9112), HTTP/2 (RFC 9113), HTTP/3 (RFC 9114), TLS 1.2 (RFC 5246), TLS 1.3 (RFC 8446)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- HTTP — Hypertext Transfer Protocol
- HTTPS — HTTP Secure, HTTP over TLS
- HTTP/1.1 — HTTP 1.1, RFC 7230/9112
- HTTP/2 — h2, h2c, RFC 7540/9113
- HTTP/3 — h3, RFC 9114
- QUIC — Quick UDP Internet Connections
- TLS — Transport Layer Security
- TLS 1.2 — RFC 5246
- TLS 1.3 — RFC 8446
- HTTP Methods — GET, POST, PUT, PATCH, DELETE, HEAD, OPTIONS, CONNECT, TRACE
- HTTP Status Codes — 1xx, 2xx, 3xx, 4xx, 5xx
- Request/Response — Request Line, Status Line, Headers, Body
- Headers — Header Fields, Request Headers, Response Headers, Representation Headers
- Content Negotiation — Accept, Accept-Language, Accept-Encoding
- Caching — Cache-Control, ETag, Last-Modified, If-None-Match, If-Modified-Since
- Cookies — Cookie, Set-Cookie, Secure, HttpOnly, SameSite
- CORS — Cross-Origin Resource Sharing
- HSTS — HTTP Strict Transport Security
- CSP — Content Security Policy
- ALPN — Application-Layer Protocol Negotiation
- HPACK — Header Compression for HTTP/2
- QPACK — Header Compression for HTTP/3
- Stream — HTTP/2/3 Stream
- Frame — HTTP/2/3 Frame
- Connection — TCP Connection
- TLS Handshake — Client Hello, Server Hello, Certificate, Finished
- Certificate — X.509, Certificate Chain, Root CA
- Cipher Suite — Cipher, Key Exchange, Authentication, MAC
- Perfect Forward Secrecy — PFS, ECDHE, DHE
- Certificate Validation — Certificate Chain, Trust Anchor, Revocation
- OCSP — Online Certificate Status Protocol
- CRL — Certificate Revocation List
- OCSP Stapling
- Certificate Transparency
- HSTS — HTTP Strict Transport Security
- HPKP — HTTP Public Key Pinning (deprecated)
- Certificate Pinning

## Definitions and Core Concepts

### HTTP Overview

**HTTP (Hypertext Transfer Protocol)** is an application-layer protocol for distributed, collaborative, hypermedia information systems. It follows a request-response model between clients (user agents) and servers (origin servers).

**Key Properties**:
- Stateless (each request independent)
- Text-based (HTTP/1.1) or binary (HTTP/2, HTTP/3)
- Extensible via headers, methods, status codes
- Caching built-in
- Extensible via extensions (WebSocket, SSE, etc.)

### HTTP Versions

| Version | RFC | Transport | Key Features |
|---------|-----|-----------|--------------|
| **HTTP/1.0** | RFC 1945 | TCP | One request per connection |
| **HTTP/1.1** | RFC 7230-7235 / RFC 9112 | TCP | Persistent connections, pipelining, chunked, host header |
| **HTTP/2** | RFC 7540 / RFC 9113 | TCP (h2), cleartext h2c | Binary framing, multiplexing, header compression (HPACK), server push |
| **HTTP/3** | RFC 9114 | QUIC (UDP) | QUIC transport, QPACK, 0-RTT, connection migration |

**HTTPS** = HTTP over TLS (TLS 1.2 or 1.3)

## HTTP/1.1 (RFC 9112)

### Message Format

**Request**:
```
GET /path?query=value HTTP/1.1
Host: example.com
User-Agent: Mozilla/5.0
Accept: text/html
Accept-Encoding: gzip, deflate
Connection: keep-alive

[body for POST/PUT]
```

**Response**:
```
HTTP/1.1 200 OK
Date: Wed, 25 Nov 2026 12:00:00 GMT
Server: nginx/1.18.0
Content-Type: text/html; charset=utf-8
Content-Length: 1234
Connection: keep-alive

<html>...</html>
```

### HTTP Methods

| Method | Semantics | Safe | Idempotent | Cacheable | Body |
|--------|-----------|------|------------|-----------|------|
| GET | Retrieve representation | Yes | Yes | Yes | No |
| HEAD | Like GET, no body | Yes | Yes | Yes | No |
| POST | Submit entity | No | No | No* | Yes |
| PUT | Replace resource | No | Yes | No | Yes |
| PATCH | Partial update | No | No | No | Yes |
| DELETE | Remove resource | No | Yes | No | Yes |
| OPTIONS | Describe options | Yes | Yes | No | Optional |
| CONNECT | Tunnel | No | No | No | No |
| TRACE | Loopback | Yes | Yes | No | No |

*POST responses cacheable only with explicit freshness info

### Status Codes

| Class | Meaning | Examples |
|-------|---------|----------|
| **1xx** | Informational | 100 Continue, 101 Switching Protocols |
| **2xx** | Success | 200 OK, 201 Created, 204 No Content |
| **3xx** | Redirection | 301 Moved Permanently, 302 Found, 304 Not Modified |
| **4xx** | Client Error | 400 Bad Request, 401 Unauthorized, 403 Forbidden, 404 Not Found, 409 Conflict |
| **5xx** | Server Error | 500 Internal Server Error, 502 Bad Gateway, 503 Service Unavailable, 504 Gateway Timeout |

### Headers

**Request Headers**: Host, User-Agent, Accept, Accept-Language, Accept-Encoding, Authorization, Cookie, If-Modified-Since, If-None-Match, Range, Content-Type, Content-Length, Transfer-Encoding

**Response Headers**: Date, Server, Content-Type, Content-Length, Content-Encoding, Content-Language, Location, Set-Cookie, Cache-Control, ETag, Last-Modified, Vary, WWW-Authenticate

**Representation Headers**: Content-Type, Content-Encoding, Content-Language, Content-Location

### Connection Management

- **Persistent Connections** (default in HTTP/1.1): `Connection: keep-alive`
- **Pipeline**: Multiple requests without waiting (deprecated in favor of HTTP/2 multiplexing)
- **Chunked Transfer Encoding**: `Transfer-Encoding: chunked` for unknown length
- **Close**: `Connection: close`

### Caching (RFC 9111)

**Cache-Control Directives**:
- `max-age=N`: Fresh for N seconds
- `no-cache`: Revalidate before use
- `no-store`: Do not cache
- `must-revalidate`: Revalidate when stale
- `private`: Per-user only
- `public`: Cacheable by shared caches
- `no-transform`: No transformations

**Validation**:
- `ETag`: Entity tag (strong/weak)
- `Last-Modified` / `If-Modified-Since`
- `If-None-Match` / `If-Match`

## HTTPS and TLS

### TLS (Transport Layer Security)

**TLS 1.2** (RFC 5246): Key exchange (RSA, DHE, ECDHE), AES-GCM, CBC, SHA-256/384
**TLS 1.3** (RFC 8446): Major improvements:
- 0-RTT, 1-RTT handshake
- Removed: RSA key exchange, static RSA, CBC mode, SHA-1, MD5, RC4, 3DES
- Only AEAD ciphers (AES-GCM, ChaCha20-Poly1305)
- Key exchange: (EC)DHE only
- 0-RTT data (replay risk)

### TLS Handshake (TLS 1.3)

```
Client                                                    Server
  |                                                         |
  |---------- ClientHello (KeyShare, SupportedVersions) -->|
  |                                                         |
  |<--------- ServerHello, KeyShare, Certificate ----------|
  |<---------- CertificateVerify, Finished -----------------|
  |                                                         |
  |---------- Finished ----------------------------------->|
  |                                                         |
  |           APPLICATION DATA                             |
```

### TLS 1.2 vs 1.3 Key Differences

| Feature | TLS 1.2 | TLS 1.3 |
|---------|---------|---------|
| Handshake RTT | 2 | 1 (or 0-RTT) |
| Cipher Suites | Many (CBC, GCM) | AEAD only (AES-GCM, ChaCha20-Poly1305) |
| Key Exchange | RSA, DHE, ECDHE | (EC)DHE only |
| 0-RTT | No | Yes (optional) |
| Session Resumption | Session ID, Session Ticket | PSK (Pre-Shared Key) |

### Certificate Validation

**Certificate Chain**: Leaf → Intermediate(s) → Root CA
**Validation Steps**:
1. Verify signature chain (leaf → intermediate → root)
2. Check validity period (notBefore, notAfter)
3. Check revocation (CRL, OCSP, OCSP Stapling)
4. Verify hostname matches SAN/CN
5. Check key usage, extended key usage
5. Verify root CA in trust store

**OCSP Stapling**: Server staples OCSP response to Certificate message (reduces client queries)

**Certificate Transparency**: Public logs of issued certificates

## HTTP/2 (RFC 9113)

### Binary Framing Layer

- Binary protocol (not text)
- Frames: HEADERS, DATA, SETTINGS, PRIORITY, WINDOW_UPDATE, PING, GOAWAY, etc.

### Multiplexing

- Multiple streams over single TCP connection
- Streams independent, interleaved
- No head-of-line blocking at HTTP layer

### Header Compression (HPACK)

- Static table (61 common headers)
- Dynamic table (encoder/decoder maintained)
- Huffman encoding for literals

### Server Push

- Server sends PUSH_PROMISE + response before client requests
- Client can cancel with RST_STREAM

### Flow Control

- Stream-level and connection-level WINDOW_UPDATE
- Credit-based

### ALPN

- Application-Layer Protocol Negotiation in TLS
- Client sends `alpn` in ClientHello
- Server selects: `h2`, `http/1.1`

## HTTP/3 (RFC 9114) over QUIC

### QUIC Transport (RFC 9000)

- UDP-based transport
- Built-in TLS 1.3 (encrypted handshake + data)
- Stream multiplexing (no head-of-line blocking)
- Connection ID (CID) for migration
- 0-RTT, 1-RTT handshake
- Congestion control (CUBIC, BBR)

### HTTP/3 Mapping

| HTTP/2 | HTTP/3 |
|--------|--------|
| SETTINGS | SETTINGS |
| HEADERS | HEADERS (QPACK) |
| DATA | DATA |
| WINDOW_UPDATE | WINDOW_UPDATE |
| PRIORITY | PRIORITY |
| PING | PING |
| GOAWAY | GOAWAY |

### QPACK Header Compression

- Static table (like HPACK)
- Dynamic table with insertion/eviction
- Blocked streams for dynamic table updates
- No HPACK-style Huffman (uses fixed Huffman)

### Connection Migration

- Connection ID (CID) allows IP/port change without reconnection
- Critical for mobile

## Security Headers

| Header | Purpose |
|--------|---------|
| **Strict-Transport-Security** | Enforce HTTPS (`max-age=31536000; includeSubDomains; preload`) |
| **Content-Security-Policy** | Restrict resource loading |
| **X-Frame-Options** | DENY/SAMEORIGIN (clickjacking) |
| **X-Content-Type-Options** | nosniff (prevent MIME sniffing) |
| **Referrer-Policy** | Control referrer header |
| **Permissions-Policy** | Feature access control |
| **Cross-Origin-Resource-Policy** | Cross-origin isolation |
| **Cross-Origin-Opener-Policy** | Cross-origin opener isolation |
| **Cross-Origin-Embedder-Policy** | Cross-origin embedding |

## CORS (Cross-Origin Resource Sharing)

- Preflight: `OPTIONS` with `Origin`, `Access-Control-Request-Method/Headers`
- Response: `Access-Control-Allow-Origin`, `Allow-Methods`, `Allow-Headers`, `Allow-Credentials`, `Max-Age`
- Simple requests: no preflight (GET/HEAD/POST with simple headers)

## WebSocket (RFC 6455)

- Upgrade from HTTP: `Upgrade: websocket`, `Connection: Upgrade`
- Full-duplex, framed messages (text/binary)
- Origin-based security
- Ping/Pong for keepalive

## Performance

- **HTTP/1.1**: Connection pooling, domain sharding (obsolete with HTTP/2)
- **HTTP/2**: Multiplexing, server push, header compression
- **HTTP/3**: No head-of-line blocking, 0-RTT, connection migration
- **Compression**: gzip, deflate, br (Brotli), zstd
- **Resource Hints**: `preload`, `prefetch`, `preconnect`, `dns-prefetch`

## Source References

1. RFC 9110 — HTTP Semantics
2. RFC 9111 — HTTP Caching
3. RFC 9112 — HTTP/1.1
4. RFC 9113 — HTTP/2
5. RFC 9114 — HTTP/3
6. RFC 8446 — TLS 1.3
7. RFC 8441 — HTTP/3 QUIC Transport
8. Fielding — *Architectural Styles and the Design of Network-based Software Architectures* (PhD thesis, 2000)
