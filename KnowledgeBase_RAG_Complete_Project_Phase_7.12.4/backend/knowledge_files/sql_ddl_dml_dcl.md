# SQL DDL, DML, and DCL

**Source**: ISO/IEC 9075 (SQL Standard); PostgreSQL 16 Documentation; MySQL 8.0 Reference Manual; Microsoft SQL Server Documentation  
**Official URL**: https://www.iso.org/standard/76583.html, https://www.postgresql.org/docs/current/sql-commands.html, https://dev.mysql.com/doc/refman/8.0/en/  
**Applicable Version**: SQL:2016 / SQL:2023, PostgreSQL 16, MySQL 8.0, SQL Server 2022  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- DDL — Data Definition Language (CREATE, ALTER, DROP, TRUNCATE, COMMENT, RENAME)
- DML — Data Manipulation Language (SELECT, INSERT, UPDATE, DELETE, MERGE)
- DCL — Data Control Language (GRANT, REVOKE)
- TCL — Transaction Control Language (COMMIT, ROLLBACK, SAVEPOINT)
- DDL vs DML vs DCL — Command Classification
- CREATE TABLE — Table Definition
- ALTER TABLE — Schema Evolution
- Constraints — PRIMARY KEY, FOREIGN KEY, UNIQUE, CHECK, NOT NULL, DEFAULT
- GRANT / REVOKE — Privilege Management
- Schema — Namespace, Authorization

## Definitions and Core Concepts

### DDL (Data Definition Language)

DDL commands define and modify database schema objects (tables, indexes, views, schemas, etc.).

#### CREATE TABLE

```sql
CREATE TABLE employees (
    emp_id      INT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name  VARCHAR(50)  NOT NULL,
    last_name   VARCHAR(50)  NOT NULL,
    email       VARCHAR(100) UNIQUE NOT NULL,
    hire_date   DATE         NOT NULL DEFAULT CURRENT_DATE,
    dept_id     INT          REFERENCES departments(dept_id),
    salary      NUMERIC(10,2) CHECK (salary > 0)
);
```

**Key clauses**:
- `GENERATED ALWAYS AS IDENTITY` — Auto-increment (SQL standard)
- `PRIMARY KEY` — Entity integrity
- `NOT NULL` — Domain integrity
- `UNIQUE` — Uniqueness constraint
- `DEFAULT` — Default value
- `CHECK` — Domain constraint
- `REFERENCES` — Referential integrity (FK)
- `GENERATED ALWAYS AS` — Computed/identity columns

#### ALTER TABLE

```sql
-- Add column
ALTER TABLE employees ADD COLUMN phone VARCHAR(20);

-- Add column with constraint
ALTER TABLE employees ADD COLUMN salary NUMERIC(10,2) 
    CHECK (salary > 0) DEFAULT 0;

-- Drop column
ALTER TABLE employees DROP COLUMN phone;

-- Add constraint
ALTER TABLE employees 
    ADD CONSTRAINT chk_salary_positive CHECK (salary > 0);

-- Drop constraint
ALTER TABLE employees DROP CONSTRAINT chk_salary_positive;

-- Rename column
ALTER TABLE employees RENAME COLUMN phone TO mobile;

-- Rename table
ALTER TABLE employees RENAME TO staff;

-- Change column type (may require data migration)
ALTER TABLE staff ALTER COLUMN salary TYPE NUMERIC(12,2);
```

#### DROP / TRUNCATE

```sql
-- Remove table and all data (cascades to dependent objects with CASCADE)
DROP TABLE employees CASCADE;

-- Remove all rows, keep structure, reset identity
TRUNCATE TABLE employees RESTART IDENTITY CASCADE;
```

#### COMMENT / RENAME

```sql
COMMENT ON TABLE employees IS 'Employee master data';
COMMENT ON COLUMN employees.salary IS 'Annual base salary in USD';

RENAME COLUMN employees.mobile TO phone;
```

---

### DML (Data Manipulation Language)

DML manipulates data within schema objects.

#### INSERT

```sql
-- Explicit columns (recommended)
INSERT INTO employees (first_name, last_name, email, dept_id, salary)
VALUES ('John', 'Doe', 'john.doe@example.com', 10, 75000.00);

-- Multiple rows
INSERT INTO employees (first_name, last_name, email, dept_id, salary)
VALUES 
    ('Jane', 'Smith', 'jane.smith@example.com', 20, 85000.00),
    ('Bob', 'Wilson', 'bob.wilson@example.com', 10, 72000.00);

-- Insert from SELECT
INSERT INTO high_earners (emp_id, total_comp)
SELECT emp_id, salary + COALESCE(bonus, 0)
FROM employees
WHERE salary > 100000;

-- ON CONFLICT (PostgreSQL) / ON DUPLICATE KEY (MySQL)
INSERT INTO employees (email, name) 
VALUES ('new@example.com', 'New User')
ON CONFLICT (email) DO UPDATE SET name = EXCLUDED.name;
```

#### UPDATE

```sql
-- Simple update
UPDATE employees 
SET salary = salary * 1.05 
WHERE dept_id = 10;

-- Multiple columns
UPDATE employees 
SET salary = salary * 1.10, 
    last_review = CURRENT_DATE
WHERE performance_rating >= 4.5;

-- With subquery
UPDATE employees e
SET salary = (
    SELECT AVG(salary) * 1.1 
    FROM employees 
    WHERE dept_id = e.dept_id
)
WHERE e.salary < (
    SELECT AVG(salary) 
    FROM employees 
    WHERE dept_id = e.dept_id
);

-- RETURNING (PostgreSQL)
UPDATE employees 
SET salary = salary * 1.03 
WHERE dept_id = 10
RETURNING emp_id, first_name, salary;
```

#### DELETE

```sql
-- Simple delete
DELETE FROM employees WHERE emp_id = 999;

-- With subquery
DELETE FROM employees 
WHERE dept_id IN (
    SELECT dept_id FROM departments WHERE location = 'Closed'
);

-- TRUNCATE vs DELETE
-- TRUNCATE: faster, resets identity, no WHERE, minimal logging
-- DELETE: row-by-row, triggers fire, can use WHERE
```

#### MERGE (Upsert) — SQL Standard / PostgreSQL / SQL Server / Oracle

```sql
MERGE INTO employees e
USING staging_employees s
ON e.emp_id = s.emp_id
WHEN MATCHED THEN
    UPDATE SET 
        first_name = s.first_name,
        last_name = s.last_name,
        salary = s.salary
WHEN NOT MATCHED THEN
    INSERT (emp_id, first_name, last_name, email, salary)
    VALUES (s.emp_id, s.first_name, s.last_name, s.email, s.salary);
```

#### SELECT

```sql
-- Basic
SELECT emp_id, first_name, last_name, salary
FROM employees
WHERE dept_id = 10
ORDER BY salary DESC
LIMIT 10 OFFSET 0;

-- Aggregation
SELECT dept_id, COUNT(*) AS emp_count, AVG(salary) AS avg_salary
FROM employees
GROUP BY dept_id
HAVING COUNT(*) > 5
ORDER BY avg_salary DESC;

-- Window functions
SELECT emp_id, salary,
       AVG(salary) OVER (PARTITION BY dept_id) AS dept_avg,
       RANK() OVER (ORDER BY salary DESC) AS salary_rank
FROM employees;

-- CTE (WITH clause)
WITH high_earners AS (
    SELECT * FROM employees WHERE salary > 100000
)
SELECT e.*, d.dept_name
FROM high_earners e
JOIN departments d ON e.dept_id = d.dept_id;
```

---

### DCL (Data Control Language)

DCL manages permissions and access control.

#### GRANT

```sql
-- Object privileges
GRANT SELECT, INSERT, UPDATE ON employees TO analyst_role;
GRANT ALL PRIVILEGES ON employees TO admin_role;

-- Column-level
GRANT SELECT (emp_id, first_name, last_name) ON employees TO hr_user;

-- System privileges (PostgreSQL)
GRANT CREATE TABLE TO developer_role;
GRANT USAGE ON SCHEMA public TO app_user;

-- With grant option
GRANT SELECT ON employees TO manager_role WITH GRANT OPTION;
```

#### REVOKE

```sql
-- Revoke specific privilege
REVOKE INSERT ON employees FROM analyst_role;

-- Revoke all
REVOKE ALL PRIVILEGES ON employees FROM analyst_role;

-- Revoke grant option
REVOKE GRANT OPTION FOR SELECT ON employees FROM manager_role;

-- Cascade
REVOKE SELECT ON employees FROM analyst_role CASCADE;
```

#### Roles

```sql
-- Create role
CREATE ROLE analyst_role;
CREATE ROLE admin_role;

-- Grant role to user/role
GRANT analyst_role TO jane;
GRANT admin_role TO john WITH ADMIN OPTION;

-- Revoke role
REVOKE analyst_role FROM jane;
```

---

### Constraints Summary

| Constraint | Purpose | Level |
|------------|---------|-------|
| `PRIMARY KEY` | Unique identifier, NOT NULL | Table/Column |
| `FOREIGN KEY` | Referential integrity | Table/Column |
| `UNIQUE` | Uniqueness | Table/Column |
| `NOT NULL` | Mandatory value | Column |
| `CHECK` | Domain condition | Table/Column |
| `DEFAULT` | Default value | Column |
| `EXCLUSION` (PG) | Advanced exclusion | Table |

---

### TCL (Transaction Control Language)

```sql
BEGIN;
UPDATE accounts SET balance = balance - 100 WHERE id = 1;
UPDATE accounts SET balance = balance + 100 WHERE id = 2;
COMMIT;  -- or ROLLBACK;

SAVEPOINT sp1;
UPDATE accounts SET balance = balance - 50 WHERE id = 3;
ROLLBACK TO SAVEPOINT sp1;
COMMIT;
```

---

## Dialect Differences (PostgreSQL / MySQL / SQL Server)

| Feature | PostgreSQL | MySQL | SQL Server |
|---------|------------|-------|------------|
| Auto-increment | `GENERATED AS IDENTITY` / `SERIAL` | `AUTO_INCREMENT` | `IDENTITY(1,1)` |
| Upsert | `ON CONFLICT` | `ON DUPLICATE KEY` | `MERGE` |
| Limit/Offset | `LIMIT n OFFSET m` | `LIMIT m, n` / `LIMIT n OFFSET m` | `OFFSET m ROWS FETCH NEXT n ROWS` |
| Returning | `RETURNING *` | — | `OUTPUT inserted.*` |
| CTE | `WITH RECURSIVE` | `WITH RECURSIVE` | `WITH` |
| JSON | `jsonb` | `JSON` | `JSON` |
| Array | `ARRAY[]` | `JSON` | — |

---

## Source References

1. ISO/IEC 9075 — SQL Standard (SQL:2016, SQL:2023)
2. PostgreSQL 16 Documentation — https://www.postgresql.org/docs/current/sql-commands.html
3. MySQL 8.0 Reference Manual — https://dev.mysql.com/doc/refman/8.0/en/
3. Microsoft SQL Server Documentation — https://learn.microsoft.com/en-us/sql/t-sql/
4. Date, C.J. — *SQL and Relational Theory*, 3rd ed., O'Reilly, 2015
