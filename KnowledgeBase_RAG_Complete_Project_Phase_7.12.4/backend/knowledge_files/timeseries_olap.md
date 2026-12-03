# Time-Series and OLAP Databases

**Source**: *Designing Data-Intensive Applications* (Martin Kleppmann); *Time-Series Databases* (Ellen Friedman); TimescaleDB Documentation; ClickHouse Documentation; Apache Druid Documentation; Prometheus Documentation  
**Official URL**: https://www.timescale.com/docs/, https://clickhouse.com/docs/, https://druid.apache.org/  
**Applicable Version**: TimescaleDB 2.12+, ClickHouse 23.x, Apache Druid 28.x, InfluxDB 2.x  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- Time-Series Database — TSDB
- OLAP — Online Analytical Processing
- OLTP — Online Transaction Processing
- HTAP — Hybrid Transactional/Analytical Processing
- Columnar Storage — Column-Oriented Storage
- Time-Series Compression — Gorilla, Delta-Delta, XOR
- Continuous Aggregate — Continuous Materialized View
- Hypertable — TimescaleDB Hypertable
- Chunk — Time Partition
- Data Cube — OLAP Cube
- Rollup — Aggregation, Rollup Table
- Downsampling — Aggregation, Decimation
- Retention Policy — TTL, Data Expiration
- Continuous Query — Continuous Aggregate, Streaming Aggregation

## Definitions and Core Concepts

### Time-Series Data Characteristics

**Time-series data** is a sequence of data points indexed in time order, typically with:
- **Timestamp**: Primary dimension (nanosecond to day precision)
- **Tags/Labels**: Low-cardinality metadata (host, region, device_id)
- **Fields/Values**: High-cardinality measurements (cpu_usage, temperature, price)

### OLAP vs OLTP

| Aspect | OLTP | OLAP |
|--------|------|------|
| **Workload** | Short transactions, point lookups | Complex queries, aggregations |
| **Data Model** | Normalized (3NF) | Denormalized (Star/Snowflake) |
| **Storage** | Row-oriented | Columnar |
| **Access Pattern** | Point reads/writes | Full scans, range scans |
| **Concurrency** | High (1000s QPS) | Lower (10s QPS) |
| **Data Freshness** | Real-time | Near-real-time / Batch |
| **Compression** | Low | High (columnar) |

### HTAP (Hybrid Transactional/Analytical Processing)

Single system handling both OLTP and OLAP workloads:
- **TiDB**: TiKV (row) + TiFlash (columnar)
- **SingleStore**: Rowstore + Columnstore
- **Oracle Exadata**: Smart Scan, In-Memory
- **SQL Server**: Columnstore Indexes
- **PostgreSQL**: TimescaleDB + pg_columnar (experimental)

---

## Time-Series Database Architectures

### TimescaleDB (PostgreSQL Extension)

**Architecture**: PostgreSQL extension + automatic partitioning (hypertables)

```sql
-- Create hypertable (automatic partitioning by time)
CREATE TABLE metrics (
    time        TIMESTAMPTZ       NOT NULL,
    device_id   INT               NOT NULL,
    metric_name TEXT              NOT NULL,
    value       DOUBLE PRECISION  NOT NULL
);

SELECT create_hypertable('metrics', 'time', 
    chunk_time_interval => INTERVAL '1 day',
    if_not_exists => TRUE
);

-- Compression (90%+ typical)
ALTER TABLE metrics SET (
    timescaledb.compress,
    timescaledb.compress_segmentby = 'device_id'
);
ALTER TABLE metrics SET (
    timescaledb.compress_segmentby = 'metric_name'
);

-- Add compression policy
SELECT add_compression_policy('metrics', INTERVAL '7 days');

-- Continuous Aggregates (auto-refreshed materialized views)
CREATE MATERIALIZED VIEW hourly_metrics
WITH (timescaledb.continuous) AS
SELECT 
    time_bucket('1 hour', time) AS bucket,
    device_id,
    metric_name,
    AVG(value) AS avg_val,
    MAX(value) AS max_val,
    MIN(value) AS min_val,
    COUNT(*) AS sample_count
FROM metrics
GROUP BY bucket, device_id, metric_name
WITH NO DATA;

-- Refresh policy
SELECT add_continuous_aggregate_policy('hourly_metrics',
    start_offset => INTERVAL '3 hours',
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 hour');
```

**Key Features**:
- Automatic time partitioning (chunks)
- Native compression (90%+ typical)
- Continuous aggregates (auto-refreshed MVs)
- Data retention policies
- Distributed hypertables (multi-node)

### ClickHouse (Columnar OLAP)

**Architecture**: Column-oriented, vectorized execution, MergeTree engine family

```sql
-- MergeTree table (primary engine)
CREATE TABLE events (
    event_date Date,
    event_time DateTime,
    event_type String,
    user_id UInt64,
    properties Map(String, String)
)
ENGINE = MergeTree()
PARTITION BY toYYYYMM(event_date)
ORDER BY (event_type, user_id, event_time)
TTL event_date + INTERVAL 90 DAY
SETTINGS index_granularity = 8192;

-- AggregatingMergeTree (pre-aggregated)
CREATE TABLE daily_metrics
ENGINE = AggregatingMergeTree()
PARTITION BY toYYYYMM(event_date)
ORDER BY (metric_name, device_id)
AS SELECT
    event_date,
    device_id,
    metric_name,
    countState(value) AS cnt,
    avgState(value) AS avg_val,
    quantileTDigest(0.5)(value) AS median_val
FROM raw_events
GROUP BY event_date, device_id, metric_name;

-- Materialized View for real-time aggregation
CREATE MATERIALIZED VIEW mv_hourly_metrics
ENGINE = SummingMergeTree()
PARTITION BY toYYYYMM(event_date)
ORDER BY (metric_name, device_id, hour)
AS SELECT
    toStartOfHour(event_time) AS hour,
    device_id,
    metric_name,
    count() AS cnt,
    sum(value) AS sum_val,
    min(value) AS min_val,
    max(value) AS max_val
FROM raw_events
GROUP BY hour, device_id, metric_name;
```

**Key Features**:
- Vectorized query execution (SIMD)
- MergeTree family: MergeTree, ReplacingMergeTree, AggregatingMergeTree, CollapsingMergeTree, VersionedCollapsingMergeTree, SummingMergeTree
- Vectorized execution (SIMD)
- Data skipping indexes (minmax, set, bloom_filter, ngram, tokenbf)
- TTL support (TTL clause)
- Distributed DDL (cluster)

### Apache Druid (Real-Time Analytics)

**Architecture**: Real-time ingestion + historical deep storage

**Architecture**:
- **Real-time nodes**: Ingest streaming data (Kafka, Kinesis), build segments
- **Historical nodes**: Serve historical data (deep storage: S3, HDFS)
- **Broker nodes**: Route queries, merge results
- **Coordinator**: Segment management, replication
- **Overlord**: Indexing task coordination

```json
// Ingestion Spec (Kafka)
{
  "type": "kafka",
  "spec": {
    "dataSchema": {
      "dataSource": "events",
      "timestampSpec": {"column": "timestamp", "format": "iso"},
      "dimensionsSpec": {"dimensions": ["user_id", "event_type", "country"]},
      "metricsSpec": [
        {"name": "count", "type": "count"},
        {"name": "revenue", "type": "doubleSum", "fieldName": "amount"}
      ],
      "granularitySpec": {
        "type": "uniform",
        "segmentGranularity": "HOUR",
        "queryGranularity": "MINUTE"
      }
    },
    "ioConfig": {
      "topic": "events-topic",
      "consumerProperties": {"bootstrap.servers": "kafka:9092"}
    },
    "tuningConfig": {"type": "kafka"}
  }
}
```

**Strengths**: Sub-second queries on billions of rows, real-time ingestion, approximate algorithms (HyperLogLog, Theta Sketches)

---

## OLAP Data Modeling

### Star Schema

```
Fact Table (large, denormalized)
    │
    ├── date_key  ───→ Dim_Date
    ├── customer_key ───→ Dim_Customer
    ├── product_key ───→ Dim_Product
    ├── store_key ───→ Dim_Store
    │
    ├── sales_amount (measure)
    ├── quantity (measure)
    └── discount (measure)
```

**Dimension Types**:
- **Conformed Dimension**: Shared across fact tables
- **Slowly Changing Dimension (SCD)**: Type 1 (overwrite), Type 2 (history), Type 3 (add column)
- **Degenerate Dimension**: Transaction ID in fact table
- **Junk Dimension**: Misc flags combined

### Data Cube / OLAP Cube

Pre-computed multi-dimensional aggregates for fast slicing/dicing.

```sql
-- Cube materialization (conceptual)
CREATE MATERIALIZED VIEW sales_cube AS
SELECT 
    date_trunc('month', sale_date) AS month,
    product_category,
    region,
    SUM(quantity) AS total_qty,
    SUM(revenue) AS total_rev,
    COUNT(*) AS txn_count
FROM sales
GROUP BY CUBE (date_trunc('month', sale_date), product_category, region);
```

**Operations**: Slice, Dice, Drill-down, Roll-up, Pivot

---

## Time-Series Compression

### Gorilla Compression (Facebook)

- **Timestamp**: Delta-of-delta encoding (1-2 bytes typical)
- **Value**: XOR with previous value → leading/trailing zeros → store leading zeros count + meaningful bits

```
Timestamp: delta-of-delta → 1-2 bytes (typical)
Value: XOR with prev → leading/trailing zero count + meaningful bits
```

**Typical compression**: 1.37 bytes/sample (vs 16 bytes raw)

### Delta-Delta Encoding

```
Timestamps:  t1, t2, t3, t4
Delta:       Δ1=t2-t1, Δ2=t3-t2, Δ3=t4-t3
Delta-delta: D1=Δ2-Δ1, D2=Δ3-Δ2
```

### Dictionary / RLE / Delta Encoding

| Technique | Best For | Ratio |
|-----------|----------|-------|
| Run-Length (RLE) | Repeated values | 10-100x |
| Delta Encoding | Monotonic sequences | 2-10x |
| Dictionary | Low cardinality | 5-50x |
| Delta-Delta | Regular intervals | 5-20x |
| Gorilla | Time-series values | 10-12x |

---

## Continuous Aggregation / Streaming

### Continuous Aggregates (TimescaleDB)

```sql
-- Auto-refreshed materialized view
CREATE MATERIALIZED VIEW hourly_metrics
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 hour', time) AS bucket,
       device_id,
       metric_name,
       AVG(value) AS avg_val,
       MAX(value) AS max_val,
       COUNT(*) AS cnt
FROM metrics
GROUP BY 1, 2, 3
WITH NO DATA;

-- Refresh policy
SELECT add_continuous_aggregate_policy('hourly_metrics',
    start_offset => INTERVAL '3 hours',
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 hour');
```

### Streaming Aggregation (Flink / ksqlDB / RisingWave)

```sql
-- Flink SQL
CREATE TABLE hourly_metrics AS
SELECT 
    TUMBLE_START(event_time, INTERVAL '1' HOUR) AS window_start,
    device_id,
    AVG(value) AS avg_val
FROM metrics
GROUP BY TUMBLE(event_time, INTERVAL '1' HOUR), device_id;

-- RisingWave (PostgreSQL-compatible streaming)
CREATE MATERIALIZED VIEW hourly_metrics AS
SELECT window_start, device_id, AVG(value) AS avg_val
FROM TUMBLE(metrics, event_time, INTERVAL '1 HOUR')
GROUP BY window_start, device_id;
```

---

## Query Patterns for Time-Series

### Time-Range Queries

```sql
-- Partition pruning (critical for performance)
SELECT * FROM metrics 
WHERE time >= '2024-01-01' AND time < '2024-02-01'
  AND device_id = 123;

-- Time bucket aggregation
SELECT time_bucket('1 hour', time) AS bucket,
       device_id,
       AVG(value) AS avg_val
FROM metrics
WHERE time >= NOW() - INTERVAL '24 hours'
GROUP BY 1, device_id
ORDER BY 1 DESC;
```

### Downsampling / Retention

```sql
-- Continuous aggregate with different granularities
CREATE MATERIALIZED VIEW metrics_1h
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 hour', time) AS bucket,
       device_id, metric_name,
       AVG(value) AS avg_val
FROM metrics
GROUP BY 1, 2
WITH NO DATA;

-- Retention policy
SELECT add_retention_policy('metrics', INTERVAL '90 days');
SELECT add_retention_policy('hourly_metrics', INTERVAL '3 years');
```

---

## HTAP Systems Comparison

| System | Row Store | Column Store | HTAP Approach | Consistency |
|--------|-----------|--------------|---------------|-------------|
| **TiDB** | TiKV (LSM) | TiFlash (DeltaTree) | Async replication | Snapshot Isolation |
| **SingleStore** | Rowstore | Columnstore | Synchronous sync | Snapshot/Serializable |
| **Oracle** | Rowstore | In-Memory Columnar | In-Memory | Serializable |
| **SQL Server** | Rowstore | Columnstore Index | Batch mode | Snapshot/Serializable |
| **PostgreSQL** | Heap | pg_columnar / TimescaleDB | Continuous agg / TiFlash-like | Serializable |
| **ClickHouse** | — | MergeTree | Native | Eventual (Replicated) |
| **Druid** | — | Deep Storage + Real-time | Streaming + Historical | Eventual |

---

## Source References

1. *Designing Data-Intensive Applications* — Martin Kleppmann, 2017
2. TimescaleDB Documentation — https://docs.timescale.com/
3. ClickHouse Documentation — https://clickhouse.com/docs/
4. Apache Druid Documentation — https://druid.apache.org/
4. *Time Series Databases* — Ellen Friedman, O'Reilly, 2019
5. *Database Internals* — Alex Petrov, O'Reilly, 2019
