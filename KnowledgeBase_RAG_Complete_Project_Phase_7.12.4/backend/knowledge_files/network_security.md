# Network Security

**Source**: IETF RFC 5246 (TLS 1.2), RFC 8446 (TLS 1.3), RFC 5280 (PKIX), RFC 6960 (OCSP), RFC 6961 (OCSP Stapling), RFC 6962 (Certificate Transparency), RFC 7469 (HPKP - deprecated), RFC 7540 (HTTP/2), RFC 7465 (Prohibiting RC4), RFC 7525 (TLS Best Practices), RFC 7568 (Deprecating SSL/TLS), RFC 7935 (PKI), OWASP Top 10, NIST SP 800-52, NIST SP 800-57; Anderson — *Security Engineering*  
**Official URL**: https://www.rfc-editor.org/rfc/rfc8446, https://www.rfc-editor.org/rfc/rfc5280, https://owasp.org/www-project-top-ten/  
**Applicable Version**: TLS 1.2 (RFC 5246), TLS 1.3 (RFC 8446), PKIX (RFC 5280)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- TLS — Transport Layer Security, SSL (deprecated)
- TLS 1.2 — RFC 5246
- TLS 1.3 — RFC 8446
- SSL — Secure Sockets Layer (deprecated)
- DTLS — Datagram Transport Layer Security
- PKI — Public Key Infrastructure
- PKIX — Public Key Infrastructure X.509
- X.509 — Certificate Format
- CA — Certificate Authority
- Root CA — Trust Anchor
- Intermediate CA — Subordinate CA
- Certificate Chain — Chain of Trust
- X.509 Certificate — Digital Certificate
- Subject — Certificate Subject
- Issuer — Certificate Issuer
- SAN — Subject Alternative Name
- CSR — Certificate Signing Request
- CRL — Certificate Revocation List
- OCSP — Online Certificate Status Protocol
- OCSP Stapling — TLS Extension
- CRL — Certificate Revocation List
- CT — Certificate Transparency
- HSTS — HTTP Strict Transport Security
- HPKP — HTTP Public Key Pinning (deprecated)
- Certificate Pinning
- HPKP — HTTP Public Key Pinning
- CT — Certificate Transparency
- OCSP — Online Certificate Status Protocol
- OCSP Stapling
- CRL — Certificate Revocation List
- CT — Certificate Transparency
- CRL — Certificate Revocation List
- PKI — Public Key Infrastructure
- CA — Certificate Authority
- Root CA — Trust Anchor
- Certificate Chain — Chain of Trust
- X.509 Certificate — Digital Certificate
- Subject — Certificate Subject
- Issuer — Certificate Issuer
- SAN — Subject Alternative Name
- CSR — Certificate Signing Request
- CRL — Certificate Revocation List
- OCSP — Online Certificate Status Protocol
- OCSP Stapling
- CT — Certificate Transparency
- HPKP — HTTP Public Key Pinning (deprecated)
- Certificate Pinning
- CT — Certificate Transparency
- TLS 1.2 — RFC 5246
- TLS 1.3 — RFC 8446
- DTLS — Datagram Transport Layer Security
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
- CT — Certificate Transparency
- TLS 1.2 — RFC 5246
- TLS 1.3 — RFC 8446
- DTLS — Datagram Transport Layer Security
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
- CT — Certificate Transparency

## Definitions and Core Concepts

### Network Security Goals

**CIA Triad**:
- **Confidentiality**: Prevent unauthorized access to data (encryption)
- **Integrity**: Prevent unauthorized modification (MACs, signatures, hashes)
- **Availability**: Ensure systems accessible (DoS protection, redundancy)

**Additional**:
- **Authentication**: Verify identity (certificates, passwords, tokens)
- **Authorization**: Enforce permissions (RBAC, ACLs)
- **Non-repudiation**: Prevent denial of actions (digital signatures)
- **Auditability**: Logging and monitoring

### Threat Model

| Threat | Description | Countermeasures |
|--------|-------------|-----------------|
| **Eavesdropping** | Passive interception | TLS, IPsec, SSH |
| **Man-in-the-Middle** | Active interception/modification | TLS, certificate pinning, HSTS |
| **Replay** | Re-transmission of captured data | Nonces, timestamps, TLS sequence numbers |
| **Replay** | Re-transmission of captured data | Nonces, timestamps, TLS sequence numbers |
| **Tampering** | Data modification | MACs, AEAD, signatures |
| **Impersonation** | False identity | Certificates, mutual TLS |
| **DoS/DDoS** | Resource exhaustion | Rate limiting, CDN, scrubbing |
| **Injection** | Code/command injection | Input validation, parameterized queries |
| **Privilege Escalation** | Unauthorized access | Least privilege, sandboxing |

## Transport Layer Security (TLS)

### TLS 1.2 (RFC 5246)

**Handshake** (2 RTT):
```
Client                                              Server
  |                                                     |
  |--- ClientHello (ciphers, curves, compression) --->|
  |                                                     |
  |<-- ServerHello, Certificate, ServerKeyExchange -----|
  |<-- CertificateRequest (optional) -------------------|
  |<-- ServerHelloDone --------------------------------|
  |                                                     |
  |--- ClientKeyExchange, [Certificate], -------------->|
  |    CertificateVerify,                              |
  |    ChangeCipherSpec, Finished --------------------->|
  |                                                     |
  |<-- ChangeCipherSpec, Finished ---------------------|
```

**Cipher Suite Structure**: `TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384`
- Key Exchange: ECDHE, DHE, RSA, ECDH
- Authentication: RSA, ECDSA
- Cipher: AES_128_GCM, AES_256_GCM, CHACHA20_POLY1305, AES_128_CBC, AES_256_CBC
- MAC: SHA256, SHA384, SHA1

**Key Exchange**:
- RSA: Server encrypts pre-master secret with public key
- DHE: Ephemeral Diffie-Hellman (forward secrecy)
- ECDHE: Ephemeral Elliptic Curve DH (forward secrecy, faster)

### TLS 1.3 (RFC 8446)

**Major Changes from 1.2**:
- 1-RTT handshake (0-RTT optional)
- Removed: RSA key exchange, static DH, CBC mode, RC4, 3DES, SHA-1, MD5
- Only AEAD ciphers: AES_128_GCM, AES_256_GCM, CHACHA20_POLY1305
- Key exchange: (EC)DHE only
- 0-RTT early data (replay risk)
- Encrypted handshake (encrypted ServerHello)

**Handshake** (1 RTT):
```
Client                                              Server
  |                                                     |
  |--- ClientHello (KeyShare, SupportedVersions) ---->|
  |                                                     |
  |<-- ServerHello, KeyShare, Certificate -------------|
  |<-- CertificateVerify, Finished --------------------|
  |                                                     |
  |--- Finished -------------------------------------->|
  |                                                     |
  |         APPLICATION DATA                           |
```

**Cipher Suites** (TLS 1.3):
- TLS_AES_128_GCM_SHA256
- TLS_AES_256_GCM_SHA384
- TLS_CHACHA20_POLY1305_SHA256
- TLS_AES_128_CCM_SHA256
- TLS_AES_128_CCM_8_SHA256

### DTLS (Datagram TLS) — RFC 6347

- TLS over UDP
- Handles reordering, loss, retransmission
- Used for: DTLS-SRTP (WebRTC), CoAP, LWIP

## Cipher Suites

### Naming Convention
`TLS_<KEX>_<AUTH>_WITH_<CIPHER>_<MAC>`

| Component | Examples |
|-----------|----------|
| Key Exchange | RSA, DHE, ECDHE, PSK, ECJPAKE |
| Authentication | RSA, ECDSA, PSK, ANON |
| Cipher | AES_128_GCM, AES_256_GCM, CHACHA20_POLY1305, AES_128_CBC, AES_256_CBC, 3DES_EDE_CBC |
| MAC | SHA256, SHA384, SHA1, SHA (implicit in AEAD) |

### Recommended (TLS 1.3)
- TLS_AES_128_GCM_SHA256
- TLS_AES_256_GCM_SHA384
- TLS_CHACHA20_POLY1305_SHA256

### Deprecated / Prohibited
- RC4, 3DES, DES
- CBC mode (Lucky13, POODLE)
- MD5, SHA-1 (collision attacks)
- RSA key exchange (no forward secrecy)
- Static DH
- Compression (CRIME)
- Renegotiation (without extension)

## Certificate Validation (X.509 / PKIX)

### X.509 Certificate Fields

```
Version: v3
Serial Number: 0x...
Signature Algorithm: sha256WithRSAEncryption
Issuer: CN=Let's Encrypt Authority X3, O=Let's Encrypt, C=US
Validity:
    Not Before: Nov 25 00:00:00 2026 GMT
    Not After : Feb 23 00:00:00 2027 GMT
Subject: CN=example.com
Subject Public Key Info: rsaEncryption (2048 bit)
Extensions:
    Subject Alternative Name: DNS:example.com, DNS:www.example.com
    Key Usage: Digital Signature, Key Encipherment
    Extended Key Usage: TLS Web Server Authentication, TLS Web Client Authentication
    Basic Constraints: CA:FALSE
    Authority Key Identifier: keyid:...
    Subject Key Identifier: ...
    Authority Information Access:
        CA Issuers - URI:http://cert.int-x3.letsencrypt.org/
        OCSP - URI:http://ocsp.int-x3.letsencrypt.org
    Certificate Policies: ...
    CT Precertificate SCTs: ...
```

### Validation Steps

1. **Build Chain**: Leaf → Intermediate(s) → Root CA
2. **Verify Signatures**: Each cert signed by issuer's private key
3. **Check Validity**: `notBefore` ≤ now ≤ `notAfter`
4. **Check Revocation**: CRL, OCSP, OCSP Stapling
5. **Hostname Match**: CN or SAN matches requested hostname
6. **Key Usage / EKU**: KeyUsage (digitalSignature, keyEncipherment), EKU (serverAuth, clientAuth)
6. **Basic Constraints**: CA:TRUE for CAs, CA:FALSE for leaves
7. **Name Constraints**: Permitted/excluded subtrees
8. **Trust Anchor**: Root in system trust store

### Revocation Checking

| Method | Mechanism | Pros | Cons |
|--------|-----------|------|------|
| **CRL** | Download full list | Simple | Large, stale |
| **OCSP** | Query responder per cert | Real-time | Latency, privacy |
| **OCSP Stapling** | Server staples OCSP response | Fast, privacy | Server complexity |

### OCSP Stapling (RFC 6961)

- Server includes OCSP response in Certificate message
- Client verifies stapled response (signed by CA)
- Reduces latency, improves privacy

### Certificate Transparency (RFC 6962)

- Public, append-only logs of all issued certificates
- Monitors detect misissuance
- Browsers require SCT (Signed Certificate Timestamp) for new certs
- Logs: Google, Cloudflare, DigiCert, etc.

## PKI (Public Key Infrastructure)

### Hierarchy

```
Root CA (Offline, air-gapped)
    │
    ├── Intermediate CA 1 (Online)
    │   ├── Leaf: example.com
    │   └── Leaf: api.example.com
    │
    └── Intermediate CA 2 (Online)
        ├── Leaf: partner.com
        └── Leaf: api.partner.com
```

### Root CA Trust
- Distributed in OS/browser trust stores
- Mozilla, Microsoft, Apple, Google, Java maintain trust stores
- Cross-signing for compatibility

## TLS Best Practices (RFC 7525, 7568)

### Server Configuration
- **Protocols**: TLS 1.2, TLS 1.3 only (disable SSLv3, TLS 1.0, 1.1)
- **Ciphers**: TLS 1.3 suites only, or TLS 1.2 AEAD only
- **ECDHE**: Required for forward secrecy
- **ECDSA/RSA**: 256-bit min (ECDSA P-256, RSA 2048+)
- **HSTS**: `Strict-Transport-Security: max-age=31536000; includeSubDomains; preload`
- **OCSP Stapling**: Enable
- **Certificate Transparency**: Required for public certs
- **Certificate Pinning**: HPKP deprecated; use Expect-CT or pinning in app

### Client Configuration
- Validate hostname (SAN/CN)
- Verify chain to trusted root
- Check revocation (OCSP Stapling preferred)
- Enforce TLS 1.2+
- Validate hostname (SNI matches certificate)

## Network Security Protocols

### IPsec (RFC 4301-4309)
- **AH**: Authentication Header (integrity, authentication)
- **ESP**: Encapsulating Security Payload (confidentiality, integrity, auth)
- **Modes**: Transport (host-to-host), Tunnel (gateway-to-gateway)
- **IKEv2**: Key exchange (RFC 7296)

### SSH (Secure Shell) — RFC 4251-4254
- Port 22
- Key exchange: Diffie-Hellman, ECDH
- Authentication: Public key, password, keyboard-interactive
- Channels: Session, port forwarding, X11 forwarding

### SSH Hardening
- Disable password auth: `PasswordAuthentication no`
- Key-based only: `PubkeyAuthentication yes`
- Disable root: `PermitRootLogin no`
- Limit users: `AllowUsers`
- Fail2ban / rate limiting

### Firewall / Packet Filtering

| Tool | Layer | Scope |
|------|-------|-------|
| iptables/nftables | L3/L4 | Host |
| eBPF/XDP | L2-L4 | Kernel |
| Cloud firewall | L3/L4 | Network |
| WAF | L7 | Application |

### DDoS Mitigation
- Rate limiting (token bucket)
- SYN cookies
- Anycast / CDN absorption
- Scrubbing centers

## Application Security

### Web Application Security (OWASP Top 10 2021)

| # | Category | Prevention |
|---|----------|------------|
| A01 | Broken Access Control | Authorization checks, deny by default |
| A02 | Cryptographic Failures | TLS 1.3, strong ciphers, key management |
| A03 | Injection | Parameterized queries, input validation |
| A04 | Insecure Design | Threat modeling, secure design patterns |
| A05 | Security Misconfiguration | Hardening, least privilege, automation |
| A06 | Vulnerable Components | Dependency scanning, SBOM, patching |
| A07 | Identity/Auth Failures | MFA, strong passwords, session management |
| A08 | Software/Data Integrity | Signed artifacts, CI/CD integrity |
| A09 | Logging/Monitoring Failures | Centralized logging, alerting |
| A10 | SSRF | Allowlist URLs, block internal IPs |

### Secure Coding Practices
- Input validation (allowlist)
- Output encoding (context-aware)
- Parameterized queries / prepared statements
- Secure session management (HttpOnly, Secure, SameSite cookies)
- Content Security Policy (CSP)
- Subresource Integrity (SRI)

## Source References

1. RFC 5246 — TLS 1.2
2. RFC 8446 — TLS 1.3
3. RFC 5280 — PKIX
4. RFC 6960 — OCSP
5. RFC 6961 — OCSP Stapling
6. RFC 6962 — Certificate Transparency
7. RFC 7469 — HPKP (deprecated)
8. RFC 7525 — TLS Best Practices
9. RFC 7568 — Deprecating SSL/TLS
9. RFC 8446 — TLS 1.3
10. OWASP Top 10 2021 — https://owasp.org/www-project-top-ten/
11. NIST SP 800-52 — Guidelines for TLS
12. NIST SP 800-57 — Key Management
