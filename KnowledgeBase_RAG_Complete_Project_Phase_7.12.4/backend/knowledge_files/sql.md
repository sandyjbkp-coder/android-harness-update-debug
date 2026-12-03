# SQL Programming Language Reference

**Source**: ISO/IEC - SQL Standards Committee  
**Official URL**: https://www.iso.org/standard/63556.html  
**Applicable Version**: ISO/IEC 9075:2023 (SQL:2023)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official standards documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

SQL (Structured Query Language) is a domain-specific language for managing relational databases. SQL is declarative—users specify what data they want, not how to retrieve it. SQL statements are categorized into:

- DDL (Data Definition Language): CREATE, ALTER, DROP, TRUNCATE
- DML (Data Manipulation Language): SELECT, INSERT, UPDATE, DELETE
- DCL (Data Control Language): GRANT, REVOKE
- TCL (Transaction Control Language): COMMIT, ROLLBACK, SAVEPOINT

SQL uses semicolons as statement terminators. Comments use `--` (single-line) or `/* */` (multi-line).

## Data Types and Variables

Standard SQL data types:

- `INTEGER`, `INT`, `SMALLINT`, `BIGINT` - exact integers
- `NUMERIC(p, s)`, `DECIMAL(p, s)` - exact fixed-point numbers
- `REAL`, `DOUBLE PRECISION`, `FLOAT` - approximate floating point
- `CHAR(n)`, `VARCHAR(n)` - character strings
- `TEXT` - variable-length text
- `BOOLEAN` - true/false/unknown
- `DATE`, `TIME`, `TIMESTAMP`, `INTERVAL` - date/time types
- `BLOB`, `CLOB` - binary/character large objects

SQL does not have variables in the traditional programming sense. Variables exist within procedural extensions (PL/pgSQL, T-SQL, etc.) or session variables.

```sql
-- Variable assignment (PostgreSQL PL/pgSQL example)
DECLARE
    v_count INTEGER := 0;
BEGIN
    SELECT COUNT(*) INTO v_count FROM users;
END;
```

## Control Flow

Standard SQL is declarative and lacks procedural control flow. Procedural extensions provide:

- PL/pgSQL (PostgreSQL): IF, CASE, LOOP, WHILE, FOR
- T-SQL (SQL Server): IF, WHILE, BEGIN...END
- PL/SQL (Oracle): IF, LOOP, FOR, WHILE

Example (PL/pgSQL):
```sql
DO $$
DECLARE
    v_active INTEGER;
BEGIN
    SELECT COUNT(*) INTO v_active FROM users WHERE active = true;
    IF v_active > 100 THEN
        RAISE NOTICE 'High activity: %', v_active;
    END IF;
END $$;
```

## Functions and Modules

SQL supports:

- Built-in functions: `COUNT`, `SUM`, `AVG`, `MIN`, `MAX`, `COALESCE`, `NULLIF`, `CAST`, `EXTRACT`
- Aggregate functions with `GROUP BY`
- Window functions: `ROW_NUMBER()`, `RANK()`, `LEAD()`, `LAG()`, `NTILE()`
- User-defined functions (UDFs) in procedural extensions
- Stored procedures

```sql
CREATE FUNCTION get_user_count() RETURNS INTEGER AS $$
DECLARE
    cnt INTEGER;
BEGIN
    SELECT COUNT(*) INTO cnt FROM users;
    RETURN cnt;
END;
$$ LANGUAGE plpgsql;
```

## OOP and Programming Paradigms

SQL is declarative and set-based, not object-oriented. It does not support classes, inheritance, or polymorphism in the traditional OOP sense. Object-relational features exist in some databases (PostgreSQL supports table inheritance and composite types), but standard SQL is relational, not object-oriented.

## Collections and Data Structures

SQL data structures:

- Tables - rows and columns with defined schemas
- Views - stored queries
- Indexes - B-tree, hash, GiST, GIN (PostgreSQL)
- Temporary tables - session-scoped
- Common Table Expressions (CTEs) - named subqueries (`WITH` clause)

```sql
WITH ranked_sales AS (
    SELECT 
        salesperson,
        amount,
        ROW_NUMBER() OVER (PARTITION BY region ORDER BY amount DESC) as rn
    FROM sales
)
SELECT salesperson, amount
FROM ranked_sales
WHERE rn = 1;
```

## Error and Exception Handling

Standard SQL does not have exception handling. Procedural extensions provide:

- PL/pgSQL: `EXCEPTION` block with `WHEN` conditions
- T-SQL: `TRY...CATCH`
- PL/SQL: `EXCEPTION` block

```sql
DO $$
BEGIN
    INSERT INTO users (email) VALUES ('duplicate@example.com');
EXCEPTION
    WHEN unique_violation THEN
        RAISE NOTICE 'Duplicate email';
END $$;
```

## File and I/O Operations

SQL databases read/write data from storage files managed by the DBMS. External file access:

- `COPY` (PostgreSQL) - import/export CSV
- `LOAD DATA INFILE` (MySQL) - import data
- `BULK INSERT` (SQL Server) - import data
- External tables (Oracle, PostgreSQL foreign data wrappers)

```sql
-- PostgreSQL COPY
COPY users FROM '/path/to/users.csv' WITH (FORMAT csv, HEADER true);
```

## Concurrency and Asynchronous Programming

SQL databases handle concurrency through:

- Transactions: `BEGIN`, `COMMIT`, `ROLLBACK`
- Isolation levels: `READ UNCOMMITTED`, `READ COMMITTED`, `REPEATABLE READ`, `SERIALIZABLE`
- Locking: row-level, table-level, advisory locks
- MVCC (Multi-Version Concurrency Control) - PostgreSQL, Oracle
- `SELECT ... FOR UPDATE` - row locking

```sql
BEGIN;
SELECT * FROM accounts WHERE id = 1 FOR UPDATE;
UPDATE accounts SET balance = balance - 100 WHERE id = 1;
COMMIT;
```

## Memory Management and Runtime

SQL databases manage memory internally:

- Buffer pool / buffer cache - cached data pages
- Query optimizer - generates execution plans
- Executor - runs plans
- Memory contexts (PostgreSQL) - per-query memory allocation
- No user-controlled memory management; DBMS handles it automatically

## Package Management and Build Tools

SQL is not packaged like programming languages. Database extensions:

- PostgreSQL extensions (`CREATE EXTENSION`)
- SQL Server CLR assemblies
- Oracle Java stored procedures
- Migration tools: Flyway, Liquibase, Alembic

## Testing and Debugging

- `EXPLAIN` / `EXPLAIN ANALYZE` - query execution plans
- `pg_stat_statements` (PostgreSQL) - query statistics
- Slow query logs
- Unit testing: pgTAP (PostgreSQL), tSQLt (SQL Server)
- `EXPLAIN (ANALYZE, BUFFERS, VERBOSE)` - detailed plan

## Security and Performance

- Prepared statements - prevent SQL injection
- Role-based access control (`CREATE ROLE`, `GRANT`, `REVOKE`)
- Row-level security (PostgreSQL)
- Column-level encryption
- Index optimization
- Query optimization (statistics, ANALYZE)
- Connection pooling

## Common Errors and Troubleshooting

- Syntax error - invalid SQL syntax
- Column not found - referenced column doesn't exist
- Relation does not exist - table/view not found
- Permission denied - insufficient privileges
- Deadlock detected - concurrent transactions waiting
- Unique violation - duplicate key value
- Foreign key violation - referential integrity

## Source References

1. ISO/IEC 9075:2023 (SQL:2023): https://www.iso.org/standard/63556.html
2. PostgreSQL Documentation: https://www.postgresql.org/docs/
3. MySQL Documentation: https://dev.mysql.com/doc/
4. SQL Server Documentation: https://learn.microsoft.com/en-us/sql/sql-server/
5. Oracle SQL Reference: https://docs.oracle.com/en/database/oracle/
