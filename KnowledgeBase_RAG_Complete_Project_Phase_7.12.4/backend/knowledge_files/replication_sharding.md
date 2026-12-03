# Replication and Sharding

**Source**: *Designing Data-Intensive Applications* (Martin Kleppmann); *Database Internals* (Alex Petrov); PostgreSQL Documentation; MySQL 8.0 Reference Manual; MongoDB Documentation; Cassandra Documentation  
**Official URL**: https://www.postgresql.org/docs/current/replication.html, https://www.postgresql.org/docs/current/partitioning.html  
**Applicable Version**: PostgreSQL 16, MySQL 8.0, MongoDB 7.x, Cassandra 4.x  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- Replication — Database Replication, Data Replication
- Replication Types — Synchronous, Asynchronous, Semi-synchronous
- Master-Slave — Primary-Replica, Leader-Follower
- Multi-Master — Multi-Primary, Active-Active
- Sharding — Horizontal Partitioning, Shard
- Shard Key — Partition Key, Partitioning Key
- Consistent Hashing — Ketama, Ring Hash
- Read Replica — Read Replica, Read Replica Set
- Failover — Failover, Switchover, Automatic Failover
- Split-Brain — Split Brain, Quorum
- Lag — Replication Lag, Replica Lag
- GTID — Global Transaction Identifier
- Binlog — Binary Log, Transaction Log
- WAL — Write-Ahead Log

## Definitions and Core Concepts

### Replication

**Replication** is the process of copying and maintaining database objects across multiple database instances to ensure availability, scalability, and disaster recovery.

### Replication Topologies

| Topology | Description | Pros | Cons |
|----------|-------------|------|------|
| **Primary-Replica** (Master-Slave) | One primary, multiple replicas | Simple, well-understood | Single write point |
| **Multi-Master** (Multi-Primary) | Multiple writable nodes | Write scaling | Conflict resolution |
| **Cascading** | Replica replicates to another | Offload primary | Increased lag |
| **Chain** | A → B → C → D | Reduced primary load | Increased lag, failure domain |

### Replication Modes

| Mode | Consistency | Latency | Data Loss Risk | Use Case |
|------|-------------|---------|----------------|----------|
| **Synchronous** | Strong | High | None | Financial, critical |
| **Semi-synchronous** | Strong-ish | Medium | Low (configurable) | Balanced |
| **Asynchronous** | Eventual | Low | Possible | Analytics, read scaling |

---

## PostgreSQL Replication

### Streaming Replication (Physical)

**Architecture**: Primary sends WAL records to replicas via streaming protocol.

```postgresql
-- Primary (postgresql.conf)
wal_level = replica          # or 'logical' for logical replication
max_wal_senders = 10
max_replication_slots = 10
wal_keep_size = 1GB          # WAL retention for slow replicas
synchronous_commit = on      # or 'remote_apply' for sync

# synchronous_standby_names = 'standby1,standby2'  -- for sync replication
```

**Replica (postgresql.conf)**:
```postgresql
hot_standby = on
hot_standby_feedback = on    # Prevents query conflicts
max_standby_streaming_delay = 30s
max_standby_archive_delay = 30s
```

**Replication Slot** (prevents WAL removal before replica catches up):
```sql
-- Primary
SELECT pg_create_physical_replication_slot('replica1_slot');

-- Replica (recovery.signal + primary_slot_name)
primary_slot_name = 'replica1_slot'
```

**Monitoring**:
```sql
-- Primary
SELECT * FROM pg_stat_replication;

-- Replica
SELECT * FROM pg_stat_wal_receiver;
```

### Logical Replication (PostgreSQL 10+)

Replicates data changes (not WAL) at logical level — selective, cross-version.

```sql
-- Publisher
CREATE PUBLICATION my_pub FOR TABLE users, orders, products;

-- Subscriber
CREATE SUBSCRIPTION my_sub 
    CONNECTION 'host=primary host port=5432 dbname=app user=repl password=secret'
    PUBLICATION my_pub
    WITH (copy_data = true, create_slot = true, enabled = true);

-- Monitoring
SELECT * FROM pg_stat_subscription;
```

**Use cases**: Cross-version upgrades, selective replication, multi-master (bidirectional).

---

## MySQL Replication

### GTID (Global Transaction Identifier)

```sql
-- Master
SET GLOBAL gtid_mode = ON;
SET GLOBAL enforce_gtid_consistency = ON;
SET GLOBAL log_bin = ON;
SET GLOBAL log_slave_updates = ON;

-- Replica
CHANGE MASTER TO
    MASTER_HOST = 'master-host',
    MASTER_USER = 'repl',
    MASTER_PASSWORD = 'secret',
    MASTER_AUTO_POSITION = 1;  -- GTID-based
START REPLICA;

-- Monitor
SHOW REPLICA STATUS\G
```

### GTID Benefits
- Automatic failover positioning
- Easy topology changes
- Skip transactions (GTID sets)

### Semi-synchronous Replication

```sql
-- Master
INSTALL PLUGIN rpl_semi_sync_master SONAME 'semisync_master.so';
SET GLOBAL rpl_semi_sync_master_enabled = 1;
SET GLOBAL rpl_semi_sync_master_timeout = 1000;  -- ms

-- Replica
INSTALL PLUGIN rpl_semi_sync_slave SONAME 'semisync_slave.so';
SET GLOBAL rpl_semi_sync_slave_enabled = 1;
```

---

## Sharding (Horizontal Partitioning)

### Sharding Strategies

| Strategy | Description | Pros | Cons |
|----------|-------------|------|------|
| **Hash** | `hash(key) % N` | Even distribution | No range queries, resharding hard |
| **Range** | Key ranges per shard | Range queries easy | Hot spots, skew |
| **Directory** | Lookup table | Flexible | Extra lookup |
| **Geo** | Geographic region | Latency, compliance | Uneven distribution |

### Shard Key Selection

**Good shard key**:
- High cardinality
- Even distribution
- Supports query patterns
- Immutable (or rarely changed)

```sql
-- Example: User sharding by user_id
-- Hash-based: user_id % 100 → 100 shards
-- Range: user_id ranges (1-10000, 10001-20000, ...)
```

### Sharding Architectures

| Architecture | Description | Examples |
|-------------|-------------|----------|
| **Application-level** | App routes to shard | Vitess, custom |
| **Middleware** | Proxy routes queries | Vitess, ProxySQL, ShardingSphere |
| **Database-native** | Built-in sharding | Citus, MongoDB, Cassandra |

---

## PostgreSQL Sharding (Citus Extension)

```sql
-- Enable Citus
CREATE EXTENSION citus;

-- Distribute table
SELECT create_distributed_table('events', 'user_id');

-- Shard count
SET citus.shard_count = 32;
SET citus.shard_replication_factor = 2;

-- Distributed query
SELECT * FROM events WHERE user_id = 123;  -- Router routes to correct shard
```

**Features**:
- Distributed tables + reference tables
- Distributed SQL (pushdown)
- Rebalancer (`citus_rebalance_start()`)
- Multi-tenancy support

---

## MongoDB Sharding

```javascript
// Enable sharding
sh.enableSharding("myapp")

// Shard collection
sh.shardCollection("myapp.orders", { "user_id": "hashed" })

// Shard status
sh.status()

// Balancer
sh.startBalancer()
sh.stopBalancer()
sh.setBalancerState(true)
```

**Shard Key Selection**:
- **Hashed**: Even distribution, no range queries
- **Range**: Range queries, but hotspot risk
- **Zone**: Geographic/tenant isolation

---

## Failover and High Availability

### PostgreSQL Automatic Failover

**Tools**: Patroni, repmgr, pg_auto_failover, Stolon

**Patroni Architecture**:
```
ETCD/Consul
    │
    ├── Patroni (Leader) ────→ PostgreSQL Primary
    │
    ├── Patroni (Follower) ──→ PostgreSQL Replica
    │
    └── Patroni (Follower) ──→ PostgreSQL Replica
```

**Patroni Configuration**:
```yaml
scope: postgres-cluster
namespace: /service/postgresql
restapi:
  listen: 0.0.0.0:8008
  connect_address: 10.0.1.10:8008

postgresql:
  listen: 0.0.0.0:5432
  authentication:
    superuser:
      username: postgres
      password: secret
    replication:
      username: replicator
      password: repl_secret
  parameters:
    wal_level: replica
    max_wal_senders: 10
    max_replication_slots: 10
```

---

## Replication Lag Monitoring

```sql
-- PostgreSQL
SELECT 
    client_addr,
    state,
    pg_size_pretty(pg_wal_lsn_diff(pg_current_wal_lsn(), replay_lsn)) AS lag_bytes,
    pg_wal_lsn_diff(pg_current_wal_lsn(), replay_lsn) / 1024 / 1024 AS lag_mb,
    now() - pg_last_xact_replay_timestamp() AS lag_time
FROM pg_stat_replication;

-- MySQL
SHOW REPLICA STATUS\G
-- Seconds_Behind_Master
```

### Lag Mitigation

| Technique | Description |
|-----------|-------------|
| **Parallel apply** | Multiple apply workers (PostgreSQL 16+, MySQL 8.0) |
| **Batch commits** | Group transactions |
| **Compression** | Compress WAL/binlog |
| **Network** | Dedicated replication network |
| **Parallel apply** | `max_parallel_workers_per_gather` (PG), `slave_parallel_workers` (MySQL) |

---

## Backup and Point-in-Time Recovery (PITR)

### PostgreSQL Base Backup + WAL

```bash
# Base backup
pg_basebackup -h localhost -D /backup/base -Ft -z -P -U replicator -R

# Restore
# 1. Stop PostgreSQL
# 2. Restore base backup
# 3. Create recovery.signal
# 4. Configure restore_command in postgresql.conf
#    restore_command = 'cp /archive/%f %p'
# 4. Start PostgreSQL
```

### Point-in-Time Recovery (PITR)

```postgresql
# recovery.signal (file)
# postgresql.conf
restore_command = 'cp /archive/%f %p'
recovery_target_time = '2026-11-26 10:30:00'
recovery_target_action = 'promote'
```

---

## Source References

1. *Designing Data-Intensive Applications* — Martin Kleppmann, 2017
2. PostgreSQL Documentation — Replication — https://www.postgresql.org/docs/current/replication.html
3. MySQL 8.0 Reference Manual — Replication
4. *Database Internals* — Alex Petrov, O'Reilly, 2019
5. Citus Documentation — https://docs.citusdata.com/
