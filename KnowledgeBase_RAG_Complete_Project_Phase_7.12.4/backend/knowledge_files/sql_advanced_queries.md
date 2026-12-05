# Advanced SQL Queries

**Source**: ISO/IEC 9075 (SQL Standard); PostgreSQL 16 Documentation; *SQL Performance Explained* (Markus Winand); *SQL Antipatterns* (Bill Karwin)  
**Official URL**: https://www.postgresql.org/docs/current/queries.html, https://www.postgresql.org/docs/current/queries-with.html  
**Applicable Version**: SQL:2016/2023, PostgreSQL 16, MySQL 8.0, SQL Server 2022  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- CTE — Common Table Expression, WITH clause
- Window Function — Analytic Function, OVER clause
- Recursive CTE — Recursive WITH, Hierarchical Query
- Lateral Join — LATERAL, CROSS APPLY, OUTER APPLY
- Pivot / Unpivot — Crosstab, ROW_NUMBER, RANK, DENSE_RANK
- Materialized View — MV, Materialized View Refresh
- Lateral Join — CROSS APPLY (SQL Server), LATERAL (PostgreSQL)
- Semi/Anti Join — EXISTS, NOT EXISTS, IN, NOT IN

## Definitions and Core Concepts

### Common Table Expressions (CTE)

**CTE** (Common Table Expression) defines a temporary named result set that exists only within the scope of a single statement.

```sql
WITH cte_name (col1, col2) AS (
    SELECT col1, col2 FROM table WHERE condition
)
SELECT * FROM cte_name WHERE col2 > 100;
```

**Benefits**:
- Modularity: Break complex queries into readable steps
- Reusability: Reference CTE multiple times in same query
- Recursion: Enable recursive queries (hierarchical data)

### Recursive CTE

```sql
WITH RECURSIVE org_chart AS (
    -- Anchor member
    SELECT emp_id, manager_id, name, 1 AS level
    FROM employees
    WHERE manager_id IS NULL
    
    UNION ALL
    
    -- Recursive member
    SELECT e.emp_id, e.manager_id, e.name, oc.level + 1
    FROM employees e
    JOIN org_chart oc ON e.manager_id = oc.emp_id
    WHERE oc.level < 10  -- prevent infinite recursion
)
SELECT * FROM org_chart ORDER BY level, emp_id;
```

**Termination guarantee**: Recursive member must eventually produce no rows.

---

### Window Functions (Analytic Functions)

Window functions compute values over a set of rows related to the current row.

**Syntax**:
```sql
FUNCTION() OVER (
    [PARTITION BY partition_expr, ...]
    [ORDER BY order_expr [ASC|DESC] [NULLS FIRST|LAST]]
    [FRAME_CLAUSE]
)
```

**Frame Clauses**:
- `RANGE BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW` (default for ORDER BY)
- `ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW`
- `RANGE BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING`

---

### Common Window Functions

#### Ranking Functions

```sql
SELECT emp_id, salary,
       ROW_NUMBER() OVER (ORDER BY salary DESC) AS rn,
       RANK() OVER (ORDER BY salary DESC) AS rk,
       DENSE_RANK() OVER (ORDER BY salary DESC) AS drk,
       NTILE(4) OVER (ORDER BY salary DESC) AS quartile
FROM employees;
```

| Function | Behavior | Ties |
|----------|----------|------|
| `ROW_NUMBER()` | Sequential 1,2,3... | Arbitrary |
| `RANK()` | 1,2,2,4... | Skip |
| `DENSE_RANK()` | 1,2,2,3... | No skip |
| `NTILE(n)` | Buckets 1..n | Equal distribution |

#### Navigation Functions

```sql
SELECT emp_id, salary,
       LAG(salary) OVER (ORDER BY hire_date) AS prev_salary,
       LEAD(salary) OVER (ORDER BY hire_date) AS next_salary,
       FIRST_VALUE(salary) OVER (ORDER BY salary DESC) AS top_salary,
       LAST_VALUE(salary) OVER (
           ORDER BY salary DESC
           ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING
       ) AS min_salary
FROM employees;
```

#### Aggregation with Frames

```sql
-- Running total
SELECT date, amount,
       SUM(amount) OVER (ORDER BY date ROWS UNBOUNDED PRECEDING) AS running_total
FROM transactions;

-- Moving average (3-row window)
SELECT date, amount,
       AVG(amount) OVER (
           ORDER BY date 
           ROWS BETWEEN 2 PRECEDING AND CURRENT ROW
       ) AS moving_avg_3
FROM transactions;

-- Percentiles
SELECT percentile_cont(0.5) WITHIN GROUP (ORDER BY salary) AS median_salary
FROM employees;
```

---

### Lateral Join (CROSS APPLY / LATERAL)

Allows referencing columns from preceding tables in the same FROM clause.

```sql
-- PostgreSQL / Standard SQL
SELECT e.emp_id, e.name, recent_projects.project_name
FROM employees e
CROSS JOIN LATERAL (
    SELECT project_name
    FROM projects p
    WHERE p.manager_id = e.emp_id
    ORDER BY p.start_date DESC
    LIMIT 3
) recent_projects;

-- SQL Server: CROSS APPLY / OUTER APPLY
SELECT e.emp_id, e.name, p.project_name
FROM employees e
OUTER APPLY (
    SELECT TOP 3 project_name
    FROM projects p
    WHERE p.manager_id = e.emp_id
    ORDER BY p.start_date DESC
) p;
```

**Use cases**:
- Top-N per group
- Calling table-valued functions
- Correlated subqueries returning multiple rows

---

### Pivot / Unpivot

#### Pivot (Rows → Columns)

```sql
-- PostgreSQL: crosstab (tablefunc extension)
SELECT * FROM crosstab(
    'SELECT category, month, sales FROM monthly_sales ORDER BY 1,2',
    'SELECT DISTINCT month FROM monthly_sales ORDER BY 1'
) AS ct(category TEXT, jan NUMERIC, feb NUMERIC, mar NUMERIC);

-- SQL Server: PIVOT
SELECT * FROM (
    SELECT category, month, sales FROM monthly_sales
) src
PIVOT (
    SUM(sales) FOR month IN ([Jan], [Feb], [Mar])
) AS pvt;

-- Standard SQL (manual)
SELECT 
    category,
    SUM(CASE WHEN month = 'Jan' THEN sales END) AS jan,
    SUM(CASE WHEN month = 'Feb' THEN sales END) AS feb
FROM monthly_sales
GROUP BY category;
```

#### Unpivot (Columns → Rows)

```sql
-- PostgreSQL
SELECT category, month, sales
FROM monthly_sales
CROSS JOIN LATERAL (
    VALUES 
        ('Jan', jan), ('Feb', feb), ('Mar', mar)
) AS u(month, sales);

-- SQL Server
SELECT category, month, sales
FROM monthly_sales
UNPIVOT (sales FOR month IN (jan, feb, mar)) AS u;
```

---

### Semi-Joins and Anti-Joins

```sql
-- Semi-join (EXISTS): rows from A that have match in B
SELECT * FROM employees e
WHERE EXISTS (SELECT 1 FROM projects p WHERE p.manager_id = e.emp_id);

-- Anti-join (NOT EXISTS): rows from A with NO match in B
SELECT * FROM employees e
WHERE NOT EXISTS (SELECT 1 FROM projects p WHERE p.manager_id = e.emp_id);

-- IN / NOT IN (careful with NULLs)
SELECT * FROM employees WHERE dept_id IN (SELECT dept_id FROM departments WHERE active = true);
SELECT * FROM employees WHERE dept_id NOT IN (SELECT dept_id FROM departments WHERE active = false);  -- CAUTION: NULLs!
```

---

### Materialized Views

```sql
-- Create
CREATE MATERIALIZED VIEW dept_salary_summary AS
SELECT dept_id, COUNT(*) AS emp_count, AVG(salary) AS avg_salary
FROM employees
GROUP BY dept_id;

-- Refresh
REFRESH MATERIALIZED VIEW dept_salary_summary;
REFRESH MATERIALIZED VIEW CONCURRENTLY dept_salary_summary;  -- no lock

-- Index on MV
CREATE UNIQUE INDEX idx_mv_dept_salary ON dept_salary_summary(dept_id);
```

**Use cases**: Pre-computed aggregates, dashboard queries, expensive joins.

---

### JSON Querying (PostgreSQL)

```sql
-- Extract
SELECT data->>'name' AS name, data->'address'->>'city' AS city
FROM users
WHERE data->>'status' = 'active';

-- JSONB containment
SELECT * FROM events
WHERE data @> '{"type": "purchase"}'::jsonb;

-- JSONB path (PostgreSQL 12+)
SELECT data FROM orders
WHERE data @? '$.items[*] ? (@.price > 100)';

-- JSON aggregation
SELECT jsonb_agg(to_jsonb(t)) FROM tickets t WHERE status = 'open';
```

---

### Common Table Expressions (CTE) Best Practices

| Pattern | Use Case |
|---------|----------|
| Simple CTE | Break complex query into steps |
| Recursive CTE | Hierarchies, graphs, sequences |
| Multiple CTEs | Modular query composition |
| CTE + Window | Complex analytics |

**Performance note**: CTEs are optimization fences in PostgreSQL (materialized). In SQL Server, they're typically inlined.

---

### Query Optimization Hints

```sql
-- PostgreSQL: enable/disable
SET enable_seqscan = off;
SET enable_hashjoin = off;

-- PostgreSQL: hint via comment
SELECT /*+ HashJoin(a b) */ * FROM a JOIN b ON a.id = b.id;

-- MySQL
SELECT /*+ MAX_EXECUTION_TIME(1000) */ * FROM large_table;

-- SQL Server
SELECT * FROM table WITH (NOLOCK);  -- dirty read
SELECT * FROM table OPTION (RECOMPILE);  -- parameter sniffing fix
```

---

### Common Anti-Patterns

| Anti-Pattern | Problem | Solution |
|--------------|---------|----------|
| `SELECT *` | Unnecessary I/O, breaks covering index | Explicit column list |
| `OR` in WHERE | Prevents index seek | `UNION ALL` or separate queries |
| `LIKE '%term%'` | Full scan | Full-text search (tsvector, FTS) |
| Functions on column | `WHERE UPPER(name) = 'JOHN'` | Functional index / computed column |
| Correlated subquery in SELECT | N+1 problem | JOIN or CROSS APPLY |
| `NOT IN` with NULLs | Unexpected results | `NOT EXISTS` or `LEFT JOIN ... IS NULL` |

---

### Source References

1. PostgreSQL 16 Documentation — https://www.postgresql.org/docs/current/queries.html
2. *SQL Performance Explained* — Markus Winand, 2012
3. *SQL Antipatterns* — Bill Karwin, Pragmatic Bookshelf, 2010
4. ISO/IEC 9075:2023 — SQL Standard
5. *SQL Performance Tuning* — Peter Gulutzan, Trudy Pelzer, Addison-Wesley, 2002
