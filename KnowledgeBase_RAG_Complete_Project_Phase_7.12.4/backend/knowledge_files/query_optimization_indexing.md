# Query Optimization and Indexing

**Source**: PostgreSQL 16 Documentation — Query Planning; *SQL Performance Explained* (Markus Winand); *Database System Concepts* (Silberschatz, Korth, Sudarshan); MySQL 8.0 Reference Manual; *Database Internals* (Alex Petrov)  
**Official URL**: https://www.postgresql.org/docs/current/indexes.html, https://www.postgresql.org/docs/current/planner-optimizer.html  
**Applicable Version**: PostgreSQL 16, MySQL 8.0, SQL Server 2022, Oracle 23c  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- B-tree Index — B+Tree, Balanced Tree
- Hash Index — Hash Table Index
- GIN Index — Generalized Inverted Index
- GiST Index — Generalized Search Tree
- BRIN Index — Block Range Index
- Partial Index — Filtered Index, Conditional Index
- Covering Index — Include Index, Index-Only Scan
- Composite Index — Multi-column Index, Compound Index
- Index-Only Scan — Covering Index Scan
- Query Planner — Query Optimizer, Execution Plan
- EXPLAIN ANALYZE — Execution Plan Analysis
- Sequential Scan — Seq Scan, Table Scan
- Index Scan — Index Scan, Index Seek
- Bitmap Index Scan — Bitmap Heap Scan
- Nested Loop Join — Nested Loop
- Hash Join — Hash Join
- Merge Join — Merge Join
- Cardinality Estimation — Selectivity Estimation
- Statistics — pg_statistic, ANALYZE
- Statistics Target — default_statistics_target

## Definitions and Core Concepts

### Index Purpose

An **index** is a data structure that improves the speed of data retrieval operations on a database table at the cost of additional storage space and write overhead.

**Trade-off**: 
- ✅ Faster reads (SELECT, WHERE, JOIN, ORDER BY)
- ❌ Slower writes (INSERT, UPDATE, DELETE) — index maintenance
- ❌ Additional storage space

### Index Selectivity

**Selectivity** = Number of distinct values / Total rows

- High selectivity (near 1.0) → Index very effective
- Low selectivity (near 0) → Index rarely used (full scan preferred)

**Rule of thumb**: Index used when selectivity < 5-10% (depends on DB)

---

## Index Types

### B-tree (B+Tree) — Default / Default

- **Structure**: Balanced tree, sorted order
- **Operations**: Equality, range queries (<, >, <=, >=, BETWEEN), ORDER BY, GROUP BY
- **Default** in PostgreSQL, MySQL, SQL Server
- **Concurrency**: MVCC-friendly (no lock escalation)

```sql
CREATE INDEX idx_employees_salary ON employees(salary);
CREATE INDEX idx_employees_dept_salary ON employees(dept_id, salary);
```

### Hash Index

- **Structure**: Hash table (O(1) lookup)
- **Operations**: Equality only (=, IN)
- **No**: Range queries, ORDER BY, sorting
- **Use case**: Exact match lookups (e.g., UUID lookups)

```sql
CREATE INDEX idx_users_email_hash ON users USING HASH (email);
```

### GIN (Generalized Inverted Index)

- **Structure**: Inverted index for composite values
- **Use cases**: Arrays, JSONB, full-text search, arrays
- **Operations**: Contains (@>), overlap (&&), full-text (@@)

```sql
CREATE INDEX idx_tags_gin ON articles USING GIN (tags);
CREATE INDEX idx_jsonb_gin ON events USING GIN (data jsonb_path_ops);
```

### GiST (Generalized Search Tree)

- **Structure**: Balanced tree for custom operators
- **Use cases**: Geospatial (PostGIS), range types, full-text (legacy)
- **Extensible**: Custom operator classes

```sql
CREATE INDEX idx_location_gist ON locations USING GIST (geom);
```

### BRIN (Block Range Index) — PostgreSQL

- **Structure**: Stores min/max per block range (128KB pages)
- **Size**: Tiny (orders of magnitude smaller than B-tree)
- **Use case**: Large tables with natural correlation (time-series, logs)
- **Trade-off**: Less precise, may return false positives

```sql
CREATE INDEX idx_events_time_brin ON events USING BRIN (created_at);
-- Pages_per_range controls granularity
CREATE INDEX idx_logs_time_brin ON logs USING BRIN (created_at) WITH (pages_per_range = 128);
```

---

## Index Strategies

### Composite (Multi-column) Indexes

**Column order matters** — equality columns first, then range columns.

```sql
-- Good for: WHERE dept_id = 10 AND salary > 50000
CREATE INDEX idx_emp_dept_salary ON employees(dept_id, salary);

-- BAD: salary first
CREATE INDEX idx_emp_salary_dept ON employees(salary, dept_id);
-- Only usable for salary range, not dept_id equality
```

**Rule**: Equality columns first → Range columns → ORDER BY columns

### Covering Index / Index-Only Scan

```sql
-- Include non-key columns for index-only scan
CREATE INDEX idx_emp_dept_salary_cover ON employees(dept_id, salary) INCLUDE (first_name, last_name);

-- Query can be satisfied entirely from index
SELECT first_name, last_name FROM employees WHERE dept_id = 10 AND salary > 50000;
-- Index-only scan: no heap fetch needed
```

**Requirement**: All columns in SELECT/WHERE must be in index (key or INCLUDE).

### Partial / Filtered Index

```sql
-- Only index active users
CREATE INDEX idx_active_users_email ON users(email) WHERE is_active = true;

-- PostgreSQL partial index
CREATE INDEX idx_orders_recent ON orders(created_at) WHERE status = 'pending';

-- SQL Server filtered index
CREATE INDEX idx_orders_pending ON orders(order_date) WHERE status = 'pending';
```

**Benefits**: Smaller index, faster writes for non-matching rows.

---

## Query Plan Analysis (EXPLAIN ANALYZE)

### PostgreSQL

```sql
EXPLAIN (ANALYZE, BUFFERS, FORMAT TEXT)
SELECT * FROM employees WHERE dept_id = 10 AND salary > 50000;
```

**Key metrics**:
- **Startup cost / Total cost**: Estimated cost units
- **Rows**: Estimated vs actual rows
- **Loops**: Number of executions
- **Buffers**: Shared hit/read/dirtied
- **Timing**: Actual time (ms)

**Key node types**:
- **Seq Scan**: Full table scan
- **Index Scan**: B-tree traversal
- **Index Only Scan**: No heap fetch (covering index)
- **Bitmap Index/Heap Scan**: Bitmap for multiple conditions
- **Nested Loop / Hash Join / Merge Join**: Join methods

### MySQL

```sql
EXPLAIN ANALYZE SELECT * FROM employees WHERE dept_id = 10;
```

### SQL Server

```sql
SET STATISTICS IO ON;
SET STATISTICS TIME ON;
SELECT * FROM employees WHERE dept_id = 10;
```

---

## Statistics and Cardinality Estimation

### Statistics Collection

```sql
-- PostgreSQL
ANALYZE employees;
ALTER TABLE employees ALTER COLUMN salary SET STATISTICS 1000;
ANALYZE employees;

-- MySQL
ANALYZE TABLE employees;

-- SQL Server
UPDATE STATISTICS employees;
```

### Statistics Target

```sql
-- Per column
ALTER TABLE employees ALTER COLUMN salary SET STATISTICS 1000;

-- Global default
SET default_statistics_target = 100;
```

**Higher target** → More histogram buckets → Better estimates for skewed data.

---

## Join Algorithms and Index Usage

| Join Type | When Used | Index Requirements |
|-----------|-----------|-------------------|
| **Nested Loop** | Small outer, indexed inner | Inner: index on join column |
| **Hash Join** | Large tables, equi-join | No index required (builds hash table) |
| **Merge Join** | Sorted inputs, large | Both sorted on join key |

**Rule**: For Nested Loop (common for indexed lookups), index on inner table's join column is critical.

---

## Index Maintenance

```sql
-- Rebuild (rebuilds index, reclaims space)
REINDEX INDEX idx_employees_salary;

-- Concurrent (no lock, PostgreSQL 12+)
REINDEX INDEX CONCURRENTLY idx_employees_salary;

-- Fillfactor (leave free space for updates)
CREATE INDEX idx_emp_salary ON employees(salary) WITH (fillfactor = 80);

-- Monitor bloat
SELECT schemaname, tablename, indexname, 
       pg_size_pretty(pg_relation_size(indexrelid)) AS size
FROM pg_stat_user_indexes
JOIN pg_indexes ON indexrelname = indexname
WHERE idx_scan = 0 AND schemaname = 'public';
```

---

## Common Indexing Patterns

| Query Pattern | Recommended Index |
|---------------|-------------------|
| `WHERE col = ?` | B-tree on col |
| `WHERE a = ? AND b > ?` | `(a, b)` |
| `WHERE a = ? ORDER BY b` | `(a, b)` |
| `WHERE a = ? ORDER BY b DESC` | `(a, b DESC)` |
| `WHERE a IN (?, ?, ?)` | B-tree on a |
| `WHERE col IS NULL` | Partial index `WHERE col IS NULL` |
| Full-text search | GIN with `to_tsvector` |
| Geospatial | GiST / SP-GiST |
| Time-series (append-only) | BRIN |
| JSONB containment | GIN (jsonb_path_ops) |
| Array containment | GIN |

---

## Common Indexing Mistakes

| Mistake | Problem | Fix |
|---------|---------|-----|
| Index every column | Write overhead, planner confusion | Index only queried columns |
| Low selectivity index | Planner ignores it | Drop or make partial |
| Function on indexed column | Index not used | Functional index or computed column |
| `LIKE '%term%'` | Cannot use B-tree | `pg_trgm` GIN / Full-text search |
| `OR` across columns | Index not used | `UNION ALL` or separate queries |
| `OR` on same column | May use bitmap OR | `IN` list preferred |
| `ORDER BY` not matching index | Filesort | Match index order |

---

## Partitioning and Indexing

```sql
-- Partitioned table (PostgreSQL 10+)
CREATE TABLE measurements (
    id BIGSERIAL,
    sensor_id INT,
    recorded_at TIMESTAMPTZ,
    value NUMERIC
) PARTITION BY RANGE (recorded_at);

CREATE TABLE measurements_2024_q1 PARTITION OF measurements
    FOR VALUES FROM ('2024-01-01') TO ('2024-04-01');

-- Partition pruning: WHERE clause on partition key skips partitions
SELECT * FROM measurements WHERE recorded_at >= '2024-02-01';
-- Only scans relevant partition
```

---

## Source References

1. PostgreSQL 16 Documentation — Indexes — https://www.postgresql.org/docs/current/indexes.html
2. *SQL Performance Explained* — Markus Winand, 2012
3. *Database Internals* — Alex Petrov, O'Reilly, 2019
4. MySQL 8.0 Reference Manual — https://dev.mysql.com/doc/refman/8.0/en/optimization.html
5. SQL Server Documentation — Indexes — https://learn.microsoft.com/en-us/sql/relational-databases/indexes/
