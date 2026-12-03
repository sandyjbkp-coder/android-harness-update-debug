# NoSQL Patterns

**Source**: *Designing Data-Intensive Applications* (Martin Kleppmann); *NoSQL Distilled* (Pramod Sadalage, Martin Fowler); *Cassandra: The Definitive Guide*; *MongoDB: The Definitive Guide*; DynamoDB Paper; MongoDB Documentation; Cassandra Documentation  
**Official URL**: https://www.mongodb.com/docs/, https://cassandra.apache.org/doc/latest/, https://docs.aws.amazon.com/dynamodb/  
**Applicable Version**: MongoDB 7.x, Cassandra 4.x, DynamoDB, Redis 7.x  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- NoSQL — Not Only SQL, Non-Relational
- Key-Value Store — KV Store
- Document Store — Document Database
- Column Family — Wide Column Store
- Graph Database — Graph DB
- Time-Series Database — TSDB
- CAP Theorem — Eventual Consistency
- BASE — Basically Available, Soft State, Eventually Consistent
- Sharding — Horizontal Partitioning
- Replication — Replica Set, Replica Set
- Consistency Levels — Eventual, Strong, Session, Causal

## Definitions and Core Concepts

### NoSQL Categories

| Category | Data Model | Examples | Use Cases |
|----------|------------|----------|-----------|
| **Key-Value** | Key → Value (opaque) | Redis, DynamoDB, Riak, etcd | Caching, sessions, config |
| **Document** | Key → JSON/BSON Document | MongoDB, Couchbase, CouchDB | Content mgmt, catalogs, user profiles |
| **Column Family** | Row Key → Columns (sparse) | Cassandra, HBase, ScyllaDB | Time-series, logs, wide rows |
| **Graph** | Nodes + Edges + Properties | Neo4j, JanusGraph, Dgraph | Social, recommendations, fraud |
| **Time-Series** | Timestamp + Tags + Fields | InfluxDB, TimescaleDB, Prometheus | Metrics, IoT, monitoring |
| **Graph/Vector** | Vectors + Metadata | Pinecone, Weaviate, pgvector | RAG, similarity search |

---

## Key-Value Stores

### Redis (In-Memory, Persistent Option)

**Data Structures**:
- String: `GET/SET`, `INCR`, `APPEND`
- Hash: `HSET/HGET/HGETALL` — field-value maps
- List: `LPUSH/RPOP`, `LRANGE` — queues, stacks
- Set: `SADD/SMEMBERS/SINTER` — unique members
- Sorted Set: `ZADD/ZRANGE` — ranked sets (leaderboards)
- Stream: `XADD/XREAD` — log-like, consumer groups

**Persistence**:
- RDB (snapshots) — `SAVE`, `BGSAVE`
- AOF (append-only) — `appendonly yes`, `appendfsync everysec`

**Clustering**: Redis Cluster (hash slots, 16384 slots)

```redis
# Basic
SET user:1001 '{"name":"John","role":"admin"}' EX 3600
GET user:1001

# Hash
HSET user:1001 name "John" role "admin"
HGET user:1001 name

# Sorted set (leaderboard)
ZADD leaderboard 1000 "player1"
ZRANGE leaderboard 0 9 REV

# Stream (Kafka-like)
XADD events * user_id 1001 action "login"
XREAD COUNT 10 STREAMS events 0
```

### DynamoDB (AWS Managed)

- **Partition Key** (hash) + optional **Sort Key** (range)
- **Capacity**: On-demand or Provisioned (RCU/WCU)
- **Global Secondary Index (GSI)**: Alternate partition/sort key
- **Local Secondary Index (LSI)**: Same partition key, different sort key
- **TTL**: Automatic expiry
- **Streams**: Change data capture (CDC)
- **Transactions**: ACID across items (`TransactWriteItems`)

```json
{
  "TableName": "Orders",
  "Key": {"PK": {"S": "USER#123"}, "SK": {"S": "ORDER#456"}},
  "Item": {
    "PK": {"S": "USER#123"},
    "SK": {"S": "ORDER#456"},
    "Status": {"S": "SHIPPED"},
    "Total": {"N": "99.99"}
  }
}
```

### Redis vs DynamoDB vs etcd/Consul

| Feature | Redis | DynamoDB | etcd/Consul |
|---------|-------|----------|-------------|
| **Model** | In-memory KV | Managed NoSQL | Distributed KV |
| **Persistence** | Optional (RDB/AOF) | Always (SSD) | Always (WAL) |
| **Consistency** | Eventual/Strong | Strong/Eventual | Strong (Raft) |
| **Query** | Keys, patterns, Lua | PK, GSI, Scan | Prefix, Range |
| **Transactions** | Lua scripts | ACID (multi-item) | Txn (mini-transactions) |
| **Use Case** | Cache, queue, rate limit | App data, scale | Config, service discovery, locks |

---

## Document Stores

### MongoDB

**Data Model**: BSON documents in collections (schema-less)

```javascript
// Insert
db.users.insertOne({
  name: "John",
  email: "john@example.com",
  roles: ["user", "admin"],
  profile: { age: 30, city: "NYC" }
});

// Query
db.users.find({ "roles": "admin", "profile.age": { $gte: 25 } })
  .sort({ createdAt: -1 })
  .limit(10);

// Update
db.users.updateOne(
  { _id: ObjectId("...") },
  { $set: { "profile.lastLogin": new Date() }, $inc: { loginCount: 1 } }
);

// Aggregation Pipeline
db.orders.aggregate([
  { $match: { status: "completed" } },
  { $group: { _id: "$userId", total: { $sum: "$amount" } } },
  { $sort: { total: -1 } },
  { $limit: 10 }
);

// Indexes
db.users.createIndex({ email: 1 }, { unique: true });
db.users.createIndex({ "profile.city": 1, "roles": 1 }); // Compound
db.posts.createIndex({ content: "text" }); // Text search
```

**Transactions** (Multi-document ACID):
```javascript
const session = db.getMongo().startSession();
session.startTransaction();
try {
  db.orders.insertOne({ ... }, { session });
  db.inventory.updateOne({ _id: itemId }, { $inc: { qty: -1 } }, { session });
  session.commitTransaction();
} catch (e) {
  session.abortTransaction();
  throw e;
} finally {
  session.endSession();
}
```

**Replication**: Replica Set (1 primary, N secondaries, automatic failover)
**Sharding**: Hash/Range/Zone sharding on shard key

### Couchbase

- **N1QL**: SQL++ query language for JSON
- **Memcached-based** cache layer
- **Mobile Sync**: Couchbase Lite + Sync Gateway
- **Eventing**: Serverless functions on data changes

---

## Column Family / Wide Column Stores

### Cassandra (Apache Cassandra 4.x)

**Data Model**: Partition Key + Clustering Columns → Rows (wide rows)

```sql
CREATE TABLE events (
    user_id uuid,
    event_time timestamp,
    event_type text,
    payload map<text, text>,
    PRIMARY KEY ((user_id), event_time)
) WITH CLUSTERING ORDER BY (event_time DESC)
  AND compaction = {'class': 'TimeWindowCompactionStrategy'}
  AND default_time_to_live = 2592000; -- 30 days TTL
```

```sql
-- Write
INSERT INTO events (user_id, event_time, event_type, payload)
VALUES (uuid(), toTimestamp(now()), 'click', {'page': '/home'});

-- Query: recent events for user
SELECT * FROM events WHERE user_id = ? AND event_time > ?
LIMIT 100;

-- Materialized View (denormalization)
CREATE MATERIALIZED VIEW events_by_type AS
SELECT user_id, event_type, event_time, payload
FROM events
WHERE event_type IS NOT NULL AND user_id IS NOT NULL AND event_time IS NOT NULL
PRIMARY KEY ((event_type), event_time, user_id);
```

**Architecture**:
- **Ring topology**: Consistent hashing (Murmur3), token ranges
- **Replication**: `RF=3` default, `QUORUM` consistency (R+W>N)
- **Compaction**: SizeTiered, Leveled, TimeWindow, Incremental
- **Repair**: `nodetool repair` (anti-entropy)

**Data Modeling Rules**:
1. **Query-first design**: Model for read patterns
2. **Partition key**: Even distribution, supports query
3. **Clustering columns**: Sort order within partition
4. **No joins**: Denormalize, duplicate data

### ScyllaDB (Cassandra-compatible, C++)

- Seastar framework (async, thread-per-core)
- Lower latency, higher throughput
- Same CQL, compatible drivers

---

## Graph Databases

### Neo4j (Cypher Query Language)

```cypher
// Create
CREATE (u:User {name: "Alice", email: "alice@example.com"})
CREATE (u:User {name: "Bob"})-[:FOLLOWS]->(:User {name: "Alice"})

// Query: Friends of friends
MATCH (u:User {name: "Alice"})-[:FOLLOWS*2]->(fof:User)
RETURN fof.name

// Shortest path
MATCH (a:User {name: "Alice"}), (b:User {name: "Zoe"})
MATCH p = shortestPath((a)-[:FOLLOWS*]-(b))
RETURN p

// Recommendation: Users with common interests
MATCH (u:User)-[:LIKES]->(i:Item)<-[:LIKES]-(other:User)
WHERE u <> other
WITH other, count(i) AS common
RETURN other.name, common ORDER BY common DESC LIMIT 10
```

---

## Time-Series Databases

### InfluxDB (Flux / InfluxQL)

```sql
-- Write
INSERT cpu,host=server1,region=us-west value=0.64 1699999999

-- Query (InfluxQL)
SELECT MEAN(value) FROM cpu WHERE time > now() - 1h GROUP BY time(1m)

-- Flux
from(bucket: "metrics")
  |> range(start: -1h)
  |> filter(fn: (r) => r._measurement == "cpu")
  |> aggregateWindow(every: 1m, fn: mean)
```

### TimescaleDB (PostgreSQL Extension)

```sql
CREATE TABLE metrics (
    time TIMESTAMPTZ NOT NULL,
    device_id INT,
    metric_name TEXT,
    value DOUBLE PRECISION
);

SELECT create_hypertable('metrics', 'time', chunk_time_interval => INTERVAL '1 day');

-- Continuous Aggregate (auto-refreshed materialized view)
CREATE MATERIALIZED VIEW hourly_metrics
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 hour', time) AS bucket,
       device_id,
       AVG(value) AS avg_val
FROM metrics
GROUP BY bucket, device_id;
```

### Prometheus (Metrics + PromQL)

```promql
# Rate of requests per second
rate(http_requests_total[5m])

# 95th percentile latency
histogram_quantile(0.95, rate(http_request_duration_seconds_bucket[5m]))

# Alert
ALERT HighLatency
  IF histogram_quantile(0.95, rate(http_request_duration_seconds_bucket[5m])) > 1
  FOR 5m
  LABELS { severity = "critical" }
```

---

## Search / Vector Databases

### Elasticsearch / OpenSearch

```json
PUT /products/_doc/1
{
  "title": "Wireless Headphones",
  "description": "Noise cancelling Bluetooth headphones",
  "price": 299.99,
  "tags": ["audio", "wireless", "bluetooth"]
}

GET /products/_search
{
  "query": {
    "multi_match": {
      "query": "wireless headphones",
      "fields": ["title^2", "description"]
    }
  }
}
```

### Vector Databases (RAG)

| Database | Index Type | Language | Use Case |
|----------|------------|----------|----------|
| **pgvector** (PostgreSQL) | IVFFlat, HNSW | SQL | RAG, PostgreSQL apps |
| **Pinecone** | HNSW | Managed | Fully managed RAG |
| **Weaviate** | HNSW | GraphQL/REST | Graph + Vector |
| **Milvus** | IVF, HNSW, DiskANN | gRPC/REST | Large-scale |
| **Qdrant** | HNSW | Rust/REST | High-perf RAG |

```sql
-- pgvector (PostgreSQL)
CREATE EXTENSION vector;
CREATE TABLE documents (id SERIAL, content TEXT, embedding VECTOR(1536));
CREATE INDEX ON documents USING hnsw (embedding vector_cosine_ops);

SELECT content FROM documents
ORDER BY embedding <=> '[0.1, 0.2, ...]'::vector
LIMIT 5;
```

---

## Polyglot Persistence Strategy

| Use Case | Recommended DB |
|----------|----------------|
| User sessions, cache, rate limit | Redis |
| User profiles, catalogs, content | MongoDB |
| Time-series, metrics, IoT | TimescaleDB, InfluxDB, InfluxDB |
| High-write time-series, logs | ClickHouse, TimescaleDB |
| Graph relationships, recommendations | Neo4j |
| Search, logs, analytics | Elasticsearch |
| Vector search, RAG | pgvector, Pinecone, Weaviate |
| Global scale, strong consistency | CockroachDB, Spanner |
| High-write, wide rows, TTL | Cassandra, ScyllaDB |
| Cache, sessions, rate limit | Redis |
| Config, service discovery, locks | etcd, Consul |

---

## Source References

1. Kleppmann, M. — *Designing Data-Intensive Applications*, 2nd ed., O'Reilly, 2017
2. *NoSQL Distilled* — Pramod Sadalage, Martin Fowler, Addison-Wesley, 2012
3. MongoDB Manual — https://www.mongodb.com/docs/
3. Apache Cassandra Documentation — https://cassandra.apache.org/doc/latest/
4. Redis Documentation — https://redis.io/documentation
5. Amazon DynamoDB Developer Guide — https://docs.aws.amazon.com/dynamodb/
5. *Cassandra: The Definitive Guide* — Jeff Carpenter, Eben Hewitt, O'Reilly, 2020
