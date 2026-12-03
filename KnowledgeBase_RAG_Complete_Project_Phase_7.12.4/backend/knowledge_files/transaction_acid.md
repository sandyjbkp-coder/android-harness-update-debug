# Transactions and ACID

**Source**: *Database System Concepts* (Silberschatz, Korth, Sudarshan); *Transaction Processing* (Gray, Reuter); PostgreSQL 16 Documentation; *Transaction Processing: Concepts and Techniques* (Gray, Reuter)  
**Official URL**: https://www.postgresql.org/docs/current/transaction-iso.html, https://www.postgresql.org/docs/current/mvcc.html  
**Applicable Version**: SQL:2016/2023, PostgreSQL 16, MySQL 8.0, SQL Server 2022  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- ACID — Atomicity, Consistency, Isolation, Durability
- Transaction — Unit of Work, Database Transaction
- Isolation Level — Read Uncommitted, Read Committed, Repeatable Read, Serializable
- MVCC — Multi-Version Concurrency Control
- Snapshot Isolation — SI, Snapshot Isolation
- Serializable — Serializability, Serializability Theory
- Deadlock — Deadlock Detection, Wait-for Graph
- Two-Phase Commit — 2PC, XA Transactions
- Savepoint — Partial Rollback
- Lock — Shared Lock, Exclusive Lock, Intent Lock
- Latch — Lightweight Lock
- WAL — Write-Ahead Logging
- Redo Log — Transaction Log
- Checkpoint — Checkpointing

## Definitions and Core Concepts

### Transaction

A **transaction** is a sequence of database operations that executes as a single logical unit of work. The database guarantees that either all operations complete successfully (commit) or none take effect (rollback).

### ACID Properties

| Property | Definition | Mechanism |
|----------|------------|-----------|
| **Atomicity** | All-or-nothing: all operations succeed or none | Transaction log, rollback |
| **Consistency** | Database moves from one valid state to another | Constraints, triggers, application logic |
| **Isolation** | Concurrent transactions don't interfere | Locking, MVCC, serialization |
| **Durability** | Committed changes survive crashes | WAL, fsync, checkpointing |

---

## Transaction Control

### SQL Transaction Commands

```sql
BEGIN;                    -- Start transaction
INSERT INTO accounts (id, balance) VALUES (1, 1000);
UPDATE accounts SET balance = balance - 100 WHERE id = 1;
UPDATE accounts SET balance = balance + 100 WHERE id = 2;
COMMIT;                   -- Make changes permanent
-- or ROLLBACK;           -- Undo all changes
```

### Savepoints

```sql
BEGIN;
UPDATE accounts SET balance = balance - 100 WHERE id = 1;
SAVEPOINT sp1;
UPDATE accounts SET balance = balance + 50 WHERE id = 2;
ROLLBACK TO SAVEPOINT sp1;  -- Undo to savepoint
COMMIT;
```

---

## Isolation Levels (ANSI SQL)

| Level | Dirty Read | Non-Repeatable Read | Phantom Read | Serialization Anomaly |
|-------|------------|---------------------|--------------|----------------------|
| **Read Uncommitted** | Possible | Possible | Possible | Possible |
| **Read Committed** | Prevented | Possible | Possible | Possible |
| **Repeatable Read** | Prevented | Prevented | Possible | Possible |
| **Serializable** | Prevented | Prevented | Prevented | Prevented |

### PostgreSQL Implementation

| Level | Implementation |
|-------|----------------|
| Read Committed (default) | MVCC snapshot at statement start |
| Repeatable Read | Snapshot at transaction start, serialization failure on conflict |
| Serializable | True serializability (SSI), abort on conflict |

```sql
SET TRANSACTION ISOLATION LEVEL REPEATABLE READ;
BEGIN;
-- ...
COMMIT;
```

---

## MVCC (Multi-Version Concurrency Control)

### Principle

Instead of locking rows for reads, MVCC maintains multiple versions of each row:
- **Readers don't block writers**
- **Writers don't block readers**
- Each transaction sees a consistent snapshot

### PostgreSQL MVCC Implementation

- **Tuple header**: `xmin` (inserting txn), `xmax` (deleting txn)
- **Visibility rules**: Tuple visible if `xmin` committed and `xmax` not committed (or by current txn)
- **Vacuum**: Removes dead tuples (xmax committed, no active snapshot needs it)

```sql
-- Visibility check (conceptual)
SELECT * FROM accounts 
WHERE xmin < current_txn_id AND (xmax = 0 OR xmax > current_txn_id);
```

---

## Locking

### Lock Modes (PostgreSQL)

| Mode | Conflicts With | Use Case |
|------|----------------|----------|
| `ACCESS SHARE` | ACCESS EXCLUSIVE | SELECT |
| `ROW SHARE` | EXCLUSIVE, ACCESS EXCLUSIVE | `SELECT FOR SHARE` |
| `ROW EXCLUSIVE` | SHARE, SHARE ROW EXCLUSIVE, EXCLUSIVE, ACCESS EXCLUSIVE | INSERT, UPDATE, DELETE |
| `SHARE UPDATE EXCLUSIVE` | SHARE UPDATE EXCLUSIVE, SHARE, SHARE ROW EXCLUSIVE, EXCLUSIVE, ACCESS EXCLUSIVE | VACUUM, CREATE INDEX CONCURRENTLY |
| `SHARE` | ROW EXCLUSIVE, SHARE UPDATE EXCLUSIVE, SHARE ROW EXCLUSIVE, EXCLUSIVE, ACCESS EXCLUSIVE | `CREATE INDEX` |
| `SHARE ROW EXCLUSIVE` | ROW EXCLUSIVE, SHARE UPDATE EXCLUSIVE, SHARE, SHARE ROW EXCLUSIVE, EXCLUSIVE, ACCESS EXCLUSIVE | — |
| EXCLUSIVE | ROW SHARE, ROW EXCLUSIVE, SHARE UPDATE EXCLUSIVE, SHARE, SHARE ROW EXCLUSIVE, EXCLUSIVE, ACCESS EXCLUSIVE | `TRUNCATE` |
| ACCESS EXCLUSIVE | All modes | `DROP TABLE`, `ALTER TABLE`, `VACUUM FULL` |

### Row-Level Locks

```sql
-- Shared lock (readers don't block readers)
SELECT * FROM accounts WHERE id = 1 FOR SHARE;

-- Exclusive lock (writers block writers)
SELECT * FROM accounts WHERE id = 1 FOR UPDATE;

-- Skip locked rows
SELECT * FROM accounts WHERE id = 1 FOR UPDATE SKIP LOCKED;

-- No wait
SELECT * FROM accounts WHERE id = 1 FOR UPDATE NOWAIT;
```

### Deadlock

**Conditions**: Circular wait for locks.
- **Detection**: Wait-for graph, timeout (`deadlock_timeout`)
- **Resolution**: Abort one transaction (victim chosen by cost)

```sql
-- Deadlock detection
SELECT * FROM pg_locks WHERE NOT granted;
```

---

## Serializability Theory

### Conflict Serializability

Two schedules are **conflict equivalent** if they order conflicting operations identically.
**Conflict operations**: Read-Write, Write-Read, Write-Write on same data item.

**Precedence Graph**: Nodes = transactions, Edges = conflicts. Acyclic = conflict serializable.

### Snapshot Isolation (SI)

- Each transaction reads from a consistent snapshot
- Write conflicts detected at commit (first-committer-wins)
- **Anomaly**: Write skew (two transactions read same data, write disjoint parts)

```sql
-- Write skew example
-- T1: Read A=100, B=100; if A+B>150 then A=A-50
-- T2: Read A=100, B=100; if A+B>150 then B=B-50
-- Both commit: A=50, B=50 → A+B=100 (invariant violated)
```

### Serializable Snapshot Isolation (SSI)

PostgreSQL's `SERIALIZABLE` mode uses SSI (Serializable Snapshot Isolation):
- Tracks read/write dependencies
- Detects dangerous structures (rw-conflicts)
- Aborts transactions that could cause anomalies

---

## Recovery and Durability

### WAL (Write-Ahead Logging)

**Principle**: Log changes before applying to data pages.

```
Transaction T1: UPDATE accounts SET balance = balance - 100 WHERE id = 1
→ WAL record: {txn_id, page_id, old_value, new_value}
→ Flush WAL to disk (fsync)
→ Apply to data page (in memory)
→ COMMIT → WAL record: COMMIT
```

### ARIES Recovery Algorithm

1. **Analysis**: Scan WAL from last checkpoint, identify dirty pages, active transactions
2. **Redo**: Replay all logged actions from last checkpoint
3. **Undo**: Roll back uncommitted transactions

### Checkpointing

```sql
-- Manual checkpoint
CHECKPOINT;

-- Configuration
checkpoint_timeout = 5min          # Max time between checkpoints
max_wal_size = 1GB                 # WAL size trigger
checkpoint_completion_target = 0.9 # Spread I/O
```

---

## Two-Phase Commit (2PC) / XA Transactions

For distributed transactions across multiple databases:

```
Coordinator                    Participant
    │                              │
    ├── PREPARE ─────────────────>│
    │                              │
    │<── READY ───────────────────┤
    │                              │
    ├── COMMIT ──────────────────>│
    │                              │
```

**Phases**:
1. **Prepare**: All participants write WAL, force to disk, vote YES/NO
2. **Commit**: If all YES, coordinator sends COMMIT; else ABORT

**XA Interface**: Standard API for distributed transactions (JTA, MSDTC).

---

## Recovery Models

| Model | Point-in-Time Recovery | Performance | Use Case |
|-------|------------------------|-------------|----------|
| **Full** | Yes (PITR) | Lower | Production |
| **Bulk Logged** | Limited | Medium | Bulk ops |
| **Simple** | No | Highest | Dev/Test |

---

## Practical Patterns

### Retry Logic (Application Level)

```python
import time
import random

def execute_with_retry(conn, query, max_retries=3):
    for attempt in range(max_retries):
        try:
            with conn.transaction():
                return conn.execute(query)
        except SerializationFailure:
            if attempt == max_retries - 1:
                raise
            time.sleep(random.uniform(0.01, 0.1) * (2 ** attempt))
            continue
```

### Long-Running Transaction Pitfalls

| Problem | Symptom | Mitigation |
|---------|---------|------------|
| Lock escalation | Blocking, deadlocks | Short transactions, row-level locks |
| Vacuum bloat | Table bloat, slow queries | Autovacuum, `VACUUM ANALYZE` |
| Replication lag | Replica lag | Synchronous commit off for non-critical |
| Transaction ID wraparound | Shutdown risk | `autovacuum_freeze_max_age` |

---

## Source References

1. Gray, Reuter — *Transaction Processing: Concepts and Techniques*, Morgan Kaufmann, 1993
2. PostgreSQL 16 Documentation — https://www.postgresql.org/docs/current/transaction-iso.html
3. Bernstein, Goodman — *Concurrency Control and Recovery in Database Systems*, Addison-Wesley, 1981
4. PostgreSQL 16 Documentation — MVCC — https://www.postgresql.org/docs/current/mvcc.html
5. *Database System Concepts* — Silberschatz, Korth, Sudarshan, 7th ed., Ch. 16-17
