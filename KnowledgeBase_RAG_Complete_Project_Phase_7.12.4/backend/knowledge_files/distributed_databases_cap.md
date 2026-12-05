# Distributed Databases and CAP Theorem

**Source**: *Designing Data-Intensive Applications* (Martin Kleppmann); *Database Internals* (Alex Petrov); *Cassandra: The Definitive Guide*; Google Spanner Paper; DynamoDB Paper; PACELC Theorem (Daniel Abadi)  
**Official URL**: https://www.infoq.com/articles/cap-theorem/, https://cs.brown.edu/courses/cs227/archives/2012/papers/cap-faq.pdf  
**Applicable Version**: Modern distributed databases (Cassandra 4.x, CockroachDB 23.x, Spanner, DynamoDB, TiDB 7.x)  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- CAP Theorem — Consistency, Availability, Partition Tolerance
- PACELC — Partition, Availability, Consistency, Else Latency, Consistency
- ACID vs BASE — Strong vs Eventual Consistency
- Eventual Consistency — Eventual, Convergence
- Strong Consistency — Linearizability, Sequential Consistency
- Quorum — R+W>N, Read/Write Quorum
- Consensus — Raft, Paxos, Zab, Viewstamped Replication
- Leader Election — Leader, Follower, Candidate
- Replication — Synchronous, Semi-synchronous, Asynchronous
- Sharding — Horizontal Partitioning, Shard Key
- HTAP — Hybrid Transactional/Analytical Processing
- NewSQL — Distributed SQL (CockroachDB, TiDB, Spanner, YugabyteDB)

## Definitions and Core Concepts

### CAP Theorem (Brewer's Conjecture, 2000; Gilbert & Lynch, 2002)

In a distributed system experiencing a network partition, you can guarantee at most **two** of three properties:

| Property | Definition |
|----------|------------|
| **Consistency (C)** | Linearizability: All nodes see the same data at the same time. Every read receives the most recent write. |
| **Availability (A)** | Every request receives a (non-error) response, without guarantee it contains the most recent write. |
| **Partition Tolerance (P)** | The system continues operating despite arbitrary network partitions (message loss/failure). |

**Key insight**: In a distributed system, network partitions **will** occur. You must choose between Consistency and Availability when P happens.

```
        Consistency
           /\
          /  \
         /    \
        /      \
       /        \
Availability ---- Partition Tolerance
```

### PACELC Theorem (Abadi, 2010)

Extends CAP: Even without partitions, there's a tradeoff between **Latency (L)** and **Consistency (C)**.

```
If Partition (P):
    Choose between Availability and Consistency (CAP)
Else (E - no partition):
    Choose between Latency (L) and Consistency (C) (ELC)
```

| System | PACELC Classification |
|--------|----------------------|
| Traditional RDBMS (single node) | PC/EC (no partition, chooses consistency) |
| Cassandra (tunable) | PA/EL (partition: availability; else: latency) |
| DynamoDB (strong) | PC/EC (strong consistency) |
| CockroachDB | PC/EC (strong consistency) |
| Spanner | PC/EC (strong consistency) |
| Riak | PA/EL |
| Redis Cluster | PA/EL |

---

## Consistency Models

### Strong Consistency (Linearizability)

- Operations appear to execute atomically at some point between invocation and response.
- Equivalent to single-threaded execution on a single copy of data.
- **Implementations**: Google Spanner, CockroachDB, FoundationDB, etcd, Consul, ZooKeeper.

### Sequential Consistency

- All processes see operations in the same order (program order per process).
- Weaker than linearizability; allows some reordering.

### Causal Consistency

- Causally related operations appear in order; concurrent operations may be seen in different orders.

### Eventual Consistency

- If no new updates, all replicas eventually converge.
- No guarantee on *when*; "eventually" could be seconds or hours.

| Model | Guarantees | Examples |
|-------|------------|----------|
| Linearizable | Strongest | Spanner, etcd, ZooKeeper |
| Sequential | Program order | — |
| Causal | Causal order | COPS, COPAL |
| Eventual | Convergence | DNS, Cassandra (default), DynamoDB (eventual) |
| Read-your-writes | Session | Many systems |

---

## Replication Strategies

### Synchronous Replication

- Leader waits for all replicas to acknowledge.
- **Strong consistency**, zero data loss.
- **Latency**: Wait for slowest replica.
- **Availability**: Reduced (single slow replica blocks writes).

```sql
-- PostgreSQL synchronous replication
ALTER SYSTEM SET synchronous_commit = 'remote_apply';
ALTER SYSTEM SET synchronous_standby_names = 'standby1,standby2';
```

### Semi-synchronous Replication

- Leader waits for at least one replica.
- Compromise between sync and async.

### Asynchronous Replication

- Leader commits locally, replicates async.
- **Low latency**, **high availability**.
- Risk: Data loss on leader failure.

---

## Consensus Algorithms

### Raft (Ongaro & Ousterhout, 2014)

**Roles**: Leader, Follower, Candidate

```
Term 1: [Leader] ──heartbeat──> [Follower] [Follower]
                    │
                    ▼
           [Leader] ──AppendEntries──> [Follower]
                                   │
                                   ▼
                              Replicate Log
```

**Key Properties**:
- **Leader election**: Randomized timeouts prevent split-vote
- **Log replication**: Leader appends, replicates, commits when majority ack
- **Log matching**: If two logs have same index/term, prefixes identical
- **Leader completeness**: Committed entries present in future leaders

**Election timeout**: Randomized (150-300ms typical) to prevent split votes.

### Paxos (Lamport, 1998)

More general but harder to understand. Multi-Paxos for log replication.

**Roles**: Proposer, Acceptor, Learner

### Raft vs Paxos

| Aspect | Raft | Paxos |
|--------|------|-------|
| Understandability | High | Low |
| Leader | Strong leader | Multi-Paxos leader |
| Membership changes | Built-in | Complex |
| Implementations | etcd, Consul, CockroachDB, TiKV | ZooKeeper (Zab), Chubby |

---

## Distributed Transactions

### Two-Phase Commit (2PC)

```
Coordinator                    Participant
    │                              │
    ├── PREPARE ─────────────────>│
    │                              │
    │<── VOTE (YES/NO) ──────────┤
    │                              │
    ├── COMMIT/ABORT ────────────>│
    │                              │
    │<── ACK ────────────────────┤
```

**Problems**: Coordinator failure = blocking; not partition-tolerant.

### Three-Phase Commit (3PC)

Adds "pre-commit" phase to avoid blocking.

### Saga Pattern (Choreography / Orchestration)

```
Saga Orchestrator
    │
    ├── Step 1: Reserve Inventory ──> Inventory Service
    ├── Step 2: Charge Payment ────> Payment Service
    ├── Step 3: Create Order ──────> Order Service
    │
    On failure: Compensating transactions (rollback)
```

---

## Sharding (Horizontal Partitioning)

### Shard Key Selection

| Strategy | Pros | Cons |
|----------|------|------|
| **Hash** (hash(key) % N) | Even distribution | No range queries, re-sharding hard |
| **Range** (key ranges) | Range queries easy | Hot spots, skew |
| **Directory** (lookup table) | Flexible | Extra lookup, metadata mgmt |
| **Geo** (geo-location) | Latency, compliance | Uneven distribution |

### Resharding Strategies

- **Consistent Hashing** (Ketama): Minimize data movement on node changes
- **Split/Merge**: Split hot shards, merge cold ones
- **Vitess / TiDB / CockroachDB**: Automatic rebalancing

---

## Distributed SQL (NewSQL)

| System | Consensus | SQL Support | Scaling | Consistency |
|--------|-----------|-------------|---------|-------------|
| **Google Spanner** | Paxos | Full SQL (ANSI 2011) | Horizontal | External (TrueTime) |
| **CockroachDB** | Raft | PostgreSQL-compatible | Horizontal | Strong (Serializable) |
| **TiDB** | Raft (TiKV) | MySQL-compatible | Horizontal | Snapshot Isolation |
| **YugabyteDB** | Raft | PostgreSQL/Cassandra API | Horizontal | Timeline consistency |
| **CockroachDB** | Raft | PostgreSQL wire | Horizontal | Serializable |
| **FaunaDB** | Calvin | FQL/GraphQL | Horizontal | Strict serializable |

---

## CAP/PACELC Trade-offs in Practice

| Use Case | Recommended Approach |
|----------|---------------------|
| Financial ledger | Strong consistency (Spanner, CockroachDB) |
| Session store / Cache | Eventual (Redis, Cassandra) |
| User profile / Session | Eventual (Cassandra, DynamoDB) |
| Inventory / Inventory | Strong (CockroachDB, Spanner) |
| Analytics / Logs | Eventual (ClickHouse, Cassandra) |
| Leaderboard / Counter | Strong (Redis, etcd) |
| Geo-distributed app | Spanner, CockroachDB, Yugabyte |

---

## Modern Trends

### HTAP (Hybrid Transactional/Analytical Processing)

- Single system handles OLTP + OLAP
- **TiDB**: TiKV (row) + TiFlash (columnar)
- **SingleStore**: Rowstore + Columnstore
- **Apache Druid / ClickHouse**: Columnar OLAP (not HTAP)

### Change Data Capture (CDC)

- **Debezium**: Log-based CDC (Kafka Connect)
- **pg_logical**: PostgreSQL logical replication
- **Use cases**: Cache invalidation, search index sync, audit, replication to warehouse

### Vector Databases / RAG

- **pgvector** (PostgreSQL extension)
- **Pinecone**, **Weaviate**, **Milvus**, **Qdrant**
- HNSW, IVF indexes for ANN search

---

## Source References

1. Kleppmann, M. — *Designing Data-Intensive Applications*, 2nd ed., O'Reilly, 2017
2. Brewer, E. — "CAP Twelve Years Later", Computer, 2012
3. Abadi, D. — "Consistency Tradeoffs in Modern Distributed Database Systems", 2012
3. Lamport, L. — "Paxos Made Simple", 2001
4. Ongaro, Ousterhout — "In Search of an Understandable Consensus Algorithm (Raft)", 2014
5. Corbett et al. — "Spanner: Google's Globally-Distributed Database", OSDI 2012
6. CockroachDB Architecture — https://www.cockroachlabs.com/docs/stable/architecture/overview.html
