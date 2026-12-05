# Database Security and Auditing

**Source**: OWASP Top 10 2021; NIST SP 800-53 Rev. 5; CIS Database Benchmarks; PostgreSQL Security Documentation; *Database Security* (Alfred Basta)  
**Official URL**: https://owasp.org/www-project-top-ten/, https://www.postgresql.org/docs/current/security.html, https://www.cisecurity.org/benchmark/oracle_database_server/  
**Applicable Version**: PostgreSQL 16, MySQL 8.0, SQL Server 2022, Oracle 23c  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- Database Security — DB Security, Data Protection
- Auditing — Audit Trail, Audit Log
- Encryption at Rest — TDE, Transparent Data Encryption
- Encryption in Transit — TLS, SSL
- Column-Level Encryption — Field-Level Encryption
- Tokenization — Data Masking, Pseudonymization
- SQL Injection — SQLi
- Privilege Escalation — Least Privilege, Separation of Duties
- Audit Trail — Audit Log, Trail
- SIEM — Security Information and Event Management
- DAM — Database Activity Monitoring
- GDPR — General Data Protection Regulation
- PII — Personally Identifiable Information
- PHI — Protected Health Information
- PCI DSS — Payment Card Industry Data Security Standard

## Definitions and Core Concepts

### Security Layers

```
┌─────────────────────────────────────┐
│        Application Layer            │
│  (Parameterized queries, ORM)       │
├─────────────────────────────────────┤
│        Database Engine              │
│  (AuthN, AuthZ, Encryption)         │
├─────────────────────────────────────┤
│        Operating System             │
│  (File perms, SELinux, AppArmor)    │
├─────────────────────────────────────┤
│        Network                      │
│  (TLS, VPN, Firewall, VPC)          │
├─────────────────────────────────────┤
│        Physical / Cloud             │
│  (Disk encryption, HSM, KMS)        │
└─────────────────────────────────────┘
```

---

## Authentication and Authorization

### Authentication Methods

| Method | Description | Use Case |
|--------|-------------|----------|
| **Password** | Username + salted hash | Legacy, simple apps |
| **Certificate** | X.509 client cert | Mutual TLS, mTLS |
| **Kerberos** | SPNEGO/GSSAPI | Enterprise, Windows |
| **LDAP/AD** | Directory integration | Enterprise |
| **OAuth/OIDC** | Token-based | Modern apps, SSO |
| **Certificate + PAM** | Cert + PAM | High security |
| **Certificate + RADIUS** | Cert + RADIUS | Network devices |

### PostgreSQL Authentication (pg_hba.conf)

```
# TYPE  DATABASE        USER            ADDRESS                 METHOD
# Local connections
local   all             all                                     peer
# IPv4 local connections
host    all             all             127.0.0.1/32            scram-sha-256
# IPv6 local connections
host    all             all             ::1/128                 scram-sha-256
# SSL connections only
hostssl all             all             0.0.0.0/0               scram-sha-256
# Replication
host    replication     replicator      10.0.0.0/8              scram-sha-256
```

**Methods** (in order of security):
- `trust` — No auth (NEVER in production)
- `password` / `md5` — Legacy, weak
- `scram-sha-256` — **Recommended** (Salted Challenge Response)
- `cert` — Client certificate
- `pam` — PAM stack (LDAP, RADIUS, etc.)
- `ldap` — LDAP bind
- `radius` — RADIUS

---

## Authorization (Authorization = Access Control)

### Principle of Least Privilege

```sql
-- Create role with minimal privileges
CREATE ROLE app_readonly;
GRANT USAGE ON SCHEMA public TO app_readonly;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO app_readonly;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO app_readonly;

-- Application role
CREATE ROLE app_writer;
GRANT app_readonly TO app_writer;
GRANT INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_writer;
```

### Row-Level Security (RLS) — PostgreSQL

```sql
ALTER TABLE orders ENABLE ROW LEVEL SECURITY;

-- Policy: users see only their own orders
CREATE POLICY user_orders ON orders
    USING (user_id = current_user_id());

-- Admin bypass
CREATE POLICY admin_orders ON orders
    USING (current_user_has_role('admin'));
```

### Column-Level Security

```sql
-- Column-level privileges (PostgreSQL)
GRANT SELECT (id, name, email) ON users TO public_role;
-- salary column not granted

-- Column-level encryption
CREATE EXTENSION pgcrypto;
UPDATE users SET ssn = pgp_sym_encrypt(ssn, 'encryption_key');
```

---

## Encryption

### Encryption at Rest

| Layer | Technology | Scope |
|-------|------------|-------|
| **Disk** | LUKS (Linux), BitLocker (Windows) | Full disk |
| **Filesystem** | fscrypt, eCryptfs, ZFS encryption | Per-directory |
| **Database (TDE)** | Transparent Data Encryption | Tablespace/DB |
| **Column** | pgcrypto, application-level | Column |
| **Application** | App-level encryption | Field |

### Transparent Data Encryption (TDE)

| DBMS | Feature | Key Management |
|------|---------|----------------|
| **PostgreSQL** | pg_tde (extension), filesystem-level | External KMS |
| **MySQL** | InnoDB Tablespace Encryption | Keyring plugin |
| **SQL Server** | TDE | EKM / Azure Key Vault |
| **Oracle** | TDE | Oracle Key Vault / Wallet |
| **MongoDB** | Encrypted Storage Engine | KMIP / KMIP-compliant |

### Column-Level Encryption (pgcrypto)

```sql
CREATE EXTENSION pgcrypto;

-- Encrypt
INSERT INTO users (ssn) VALUES (pgp_sym_encrypt('123-45-6789', 'encryption_key'));

-- Decrypt
SELECT pgp_sym_decrypt(ssn, 'encryption_key') FROM users WHERE id = 1;

-- Deterministic (for indexing/search) - pgcrypto doesn't support natively
-- Use deterministic encryption scheme or application-level
```

### Encryption in Transit (TLS)

```sql
-- PostgreSQL: enforce TLS
ALTER SYSTEM SET ssl = on;
ALTER SYSTEM SET ssl_min_protocol_version = 'TLSv1.2';
ALTER SYSTEM SET ssl_ciphers = 'HIGH:!aNULL:!3DES';
-- Reload: SELECT pg_reload_conf();

-- Enforce for all connections
ALTER SYSTEM SET ssl = on;
-- pg_hba.conf: hostssl only

-- Client verification
ssl_verify_client = on
```

---

## SQL Injection Prevention

### Parameterized Queries (Prepared Statements)

```python
# Python (psycopg2)
cursor.execute("SELECT * FROM users WHERE email = %s", (email,))

# Java (JDBC)
PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE email = ?");
stmt.setString(1, email);

# Node.js (pg)
await client.query('SELECT * FROM users WHERE email = $1', [email]);
```

### ORM Safety

```python
# SQLAlchemy (safe)
users = session.query(User).filter(User.email == email).all()

# Django ORM
User.objects.filter(email=email)

# Avoid raw SQL
# BAD: cursor.execute(f"SELECT * FROM users WHERE email = '{email}'")
# GOOD: cursor.execute("SELECT * FROM users WHERE email = %s", (email,))
```

### Input Validation

```python
# Allowlist validation
ALLOWED_SORT_COLUMNS = {'name', 'email', 'created_at'}
sort_col = request.args.get('sort', 'created_at')
if sort_col not in ALLOWED_SORT_COLUMNS:
    sort_col = 'created_at'
query = f"SELECT * FROM users ORDER BY {sort_col}"  # Safe: validated
```

---

## Auditing and Monitoring

### Audit Logging (PostgreSQL)

```sql
-- pgaudit extension
CREATE EXTENSION pgaudit;

-- Configuration (postgresql.conf)
pgaudit.log = 'all, -misc'
pgaudit.log_level = LOG
pgaudit.log_parameter = on
pgaudit.log_statement = 'ddl, dml, role'
pgaudit.log_catalog = off

-- Session audit
SET pgaudit.log = 'all';
```

### Audit Log Structure (pgaudit)

```json
{
  "timestamp": "2026-11-26 10:30:00.123 UTC",
  "user": "app_user",
  "database": "production",
  "statement": "SELECT * FROM users WHERE email = 'test@example.com'",
  "type": "SELECT",
  "object": "public.users",
  "command": "SELECT * FROM users WHERE email = 'test@example.com'",
  "parameter": "$1 = 'test@example.com'",
  "duration_ms": 2.3,
  "result": "SUCCESS"
}
```

### Audit Triggers (Application-Level)

```sql
CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    table_name TEXT NOT NULL,
    operation CHAR(1) NOT NULL, -- I/U/D
    old_data JSONB,
    new_data JSONB,
    changed_by INT REFERENCES users(id),
    changed_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION audit_trigger()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_log (table_name, operation, new_data, changed_by)
        VALUES (TG_TABLE_NAME, 'I', to_jsonb(NEW), current_user_id());
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO audit_log (table_name, operation, old_data, new_data, changed_by)
        VALUES (TG_TABLE_NAME, 'U', to_jsonb(OLD), to_jsonb(NEW), current_user_id());
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO audit_log (table_name, operation, old_data, changed_by)
        VALUES (TG_TABLE_NAME, 'D', to_jsonb(OLD), current_user_id());
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER audit_users
AFTER INSERT OR UPDATE OR DELETE ON users
FOR EACH ROW EXECUTE FUNCTION audit_trigger();
```

### Database Activity Monitoring (DAM)

| Tool | Type | Features |
|------|------|----------|
| **Imperva** | Appliance/SaaS | Real-time, ML anomaly detection |
| **Imperva SecureSphere** | Appliance | SQL analysis, virtual patching |
| **IBM Guardium** | Appliance/SaaS | Vulnerability assessment, compliance |
| **McAfee** | Appliance | Database firewall |
| **pg_audit / pg_stat_statements** | Native | Built-in, free |
| **pgAudit** | Extension | Session/object audit |

---

## Compliance Frameworks

| Standard | Scope | Key Requirements |
|----------|-------|------------------|
| **GDPR** | EU personal data | Right to erasure, portability, DPIA, DPO |
| **PCI DSS** | Payment cards | Encryption, segmentation, logging, quarterly scans |
| **HIPAA** | PHI (US healthcare) | Access control, audit, encryption, BAA |
| **SOX** | Financial reporting | Access control, audit trail, change mgmt |
| **CCPA** | CA resident data | Opt-out, deletion, disclosure |

---

## Data Masking and Tokenization

| Technique | Description | Reversibility |
|-----------|-------------|---------------|
| **Static Masking** | Copy + transform for non-prod | Irreversible |
| **Dynamic Masking** | Runtime view transformation | Reversible (policy-based) |
| **Tokenization** | Replace with surrogate token | Reversible (token vault) |
| **Encryption** | Cryptographic transformation | Reversible (with key) |
| **Format-Preserving Encryption** | Preserves format/length | Reversible |

```sql
-- Dynamic Data Masking (SQL Server / Azure SQL)
ALTER TABLE users ALTER COLUMN ssn ADD MASKED WITH (FUNCTION = 'partial(0,"XXX-XX-",4)');

-- PostgreSQL: Custom function
CREATE FUNCTION mask_ssn(ssn TEXT) RETURNS TEXT AS $$
BEGIN
    RETURN 'XXX-XX-' || RIGHT(ssn, 4);
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE POLICY mask_ssn ON users
    USING (current_user <> 'admin')
    WITH CHECK (ssn = mask_ssn(ssn));
```

---

## Security Checklist (CIS Benchmark)

- [ ] Remove default accounts / change default passwords
- [ ] Enforce strong password policy (length, complexity, rotation)
- [ ] Enable TLS 1.2+ for all connections
- [ ] Disable unused protocols/ports
- [ ] Enable audit logging (pgaudit, SQL Server Audit)
- [ ] Implement least privilege (no admin for app)
- [ ] Enable row-level security for multi-tenant
- [ ] Encrypt at rest (TDE) and in transit (TLS 1.2+)
- [ ] Regular vulnerability scans
- [ ] Patch management (security patches within 30 days)
- [ ] Backup encryption and offsite storage
- [ ] Incident response plan tested quarterly

---

## Source References

1. OWASP Top 10 2021 — https://owasp.org/www-project-top-ten/
2. NIST SP 800-53 Rev. 5 — Security and Privacy Controls
3. CIS Benchmarks — https://www.cisecurity.org/benchmark/
4. PostgreSQL Security Documentation — https://www.postgresql.org/docs/current/security.html
5. OWASP SQL Injection Prevention Cheat Sheet
5. NIST SP 800-53 Rev. 5 — Security and Privacy Controls
