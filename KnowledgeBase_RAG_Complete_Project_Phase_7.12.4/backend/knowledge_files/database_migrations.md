# Database Migrations

**Source**: *Database Migrations* (Flyway, Liquibase Documentation); *Refactoring Databases* (Ambler, Sadalage); *Evolutionary Database Design* (Pramod Sadalage, Martin Fowler); PostgreSQL Documentation; Flyway Documentation; Liquibase Documentation  
**Official URL**: https://flywaydb.org/documentation/, https://www.liquibase.org/documentation/  
**Applicable Version**: Flyway 10.x, Liquibase 4.x, PostgreSQL 16, MySQL 8.0  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- Database Migration — Schema Migration, Schema Evolution
- Flyway — Database Migration Tool
- Liquibase — Database Change Management
- Schema Versioning — Version Control for Database
- Migration Script — Change Script, Up/Down Script
- Baseline — Initial Schema Version
- Checksum — Migration Checksum, Integrity Check
- Rollback — Downgrade, Undo Migration
- Repeatable Migration — Repeatable Script, Re-runnable
- Callback — Hook, Lifecycle Event
- Baseline Migration — Baseline Version
- Out-of-Order — Out-of-Order Execution
- Dry Run — Dry Run Migration

## Definitions and Core Concepts

### Database Migration

A **database migration** is a controlled, versioned change to a database schema or data. Migrations are applied in sequence to evolve the database schema from one version to the next.

### Migration Principles

| Principle | Description |
|-----------|-------------|
| **Versioned** | Each migration has a unique version number |
| **Ordered** | Migrations applied in sequence (V1 → V2 → V3) |
| **Idempotent** | Re-running same migration is safe (or detected) |
| **Reversible** | Down migration (rollback) when possible |
| **Atomic** | Each migration runs in a transaction |
| **Auditable** | History tracked in schema_version table |

---

## Migration Tools Comparison

| Feature | Flyway | Liquibase |
|---------|--------|-----------|
| **Format** | SQL files (V1__desc.sql) | XML, YAML, JSON, SQL |
| **Language** | SQL | XML/YAML/SQL |
| **Rollback** | Manual (U scripts) | Built-in (rollback tags) |
| **Checksums** | Yes (MD5) | Yes (MD5) |
| **Repeatable** | R__ scripts | changeSet runAlways |
| **Callbacks** | Callbacks (before/after) | Listeners |
| | | |
| Configuration | flyway.conf | liquibase.properties |
| CI/CD Integration | Maven, Gradle, CLI, Docker | Maven, Gradle, CLI, Docker |
| Commercial Support | Flyway Teams | Liquibase Pro |

---

## Flyway (SQL-Based)

### Naming Convention

```
V{version}__{description}.sql        # Versioned (runs once)
R__{description}.sql                 # Repeatable (runs on every migrate)
```

**Version format**: `V1_0_0`, `V1_2_3`, `V2024_01_15_1200` (timestamp-based)

### Example Migrations

```sql
-- V1__create_users_table.sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);
```

```sql
-- V2__add_user_profile.sql
ALTER TABLE users 
    ADD COLUMN first_name VARCHAR(100),
    ADD COLUMN last_name VARCHAR(100),
    ADD COLUMN avatar_url TEXT;

CREATE INDEX idx_users_name ON users(last_name, first_name);
```

```sql
-- R__refresh_user_stats.sql (repeatable, runs every migration)
CREATE OR REPLACE VIEW user_stats AS
SELECT u.id, u.email, 
       COUNT(p.id) AS post_count,
       MAX(p.created_at) AS last_post
FROM users u
LEFT JOIN posts p ON p.user_id = u.id
GROUP BY u.id;
```

### Callbacks (Hooks)

```
db/migration/
├── V1__init.sql
├── V2__add_indexes.sql
├── beforeMigrate.sql          # Before all migrations
├── afterMigrate.sql           # After successful migration
├── beforeEachMigrate.sql      # Before each migration
├── afterEachMigrate.sql       # After each migration
├── beforeValidate.sql
├── afterValidate.sql
├── beforeRepair.sql
├── afterRepair.sql
├── beforeClean.sql
├── afterClean.sql
```

### Configuration (flyway.conf)

```properties
flyway.url=jdbc:postgresql://localhost:5432/myapp
flyway.user=app_user
flyway.password=secret
flyway.locations=filesystem:db/migration
flyway.baselineOnMigrate=true
flyway.baselineVersion=0
flyway.validateOnMigrate=true
flyway.cleanDisabled=true
flyway.outOfOrder=false
flyway.group=true
flyway.ignoreMissingMigrations=false
flyway.encoding=UTF-8
```

### Commands

```bash
flyway migrate          # Apply pending migrations
flyway info             # Show migration status
flyway validate         # Verify checksums
flyway repair           # Repair schema_history table
flyway baseline         # Baseline existing DB (no migrations)
flyway clean            # DROP ALL OBJECTS (DANGEROUS)
flyway baseline         # Set baseline version
```

---

## Liquibase (Declarative)

### Changelog Format (XML)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
    xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
                        http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-4.20.xsd">

    <changeSet id="1" author="dev" runAlways="false">
        <createTable tableName="users">
            <column name="id" type="BIGSERIAL" autoIncrement="true">
                <constraints primaryKey="true" nullable="false"/>
            </column>
            <column name="email" type="VARCHAR(255)">
                <constraints nullable="false" unique="true"/>
            </column>
            <column name="password_hash" type="VARCHAR(255)">
                <constraints nullable="false"/>
            </column>
            <column name="created_at" type="TIMESTAMP WITH TIME ZONE">
                <constraints nullable="false"/>
                <defaultValueComputed value="now()"/>
            </column>
        </createTable>
        <createIndex tableName="users" indexName="idx_users_email">
            <column name="email"/>
        </createIndex>
    </changeSet>

    <changeSet id="2" author="dev">
        <addColumn tableName="users">
            <column name="first_name" type="VARCHAR(100)"/>
            <column name="last_name" type="VARCHAR(100)"/>
            <column name="avatar_url" type="TEXT"/>
        </addColumn>
        <createIndex tableName="users" indexName="idx_users_name">
            <column name="last_name"/>
            <column name="first_name"/>
        </createIndex>
    </changeSet>

    <!-- Repeatable (run on every migration) -->
    <changeSet id="refresh_user_stats" author="dev" runAlways="true">
        <sql>
            CREATE OR REPLACE VIEW user_stats AS
            SELECT u.id, u.email, 
                   COUNT(p.id) AS post_count,
                   MAX(p.created_at) AS last_post
            FROM users u
            LEFT JOIN posts p ON p.user_id = u.id
            GROUP BY u.id;
        </sql>
    </changeSet>
</databaseChangeLog>
```

### Rollback

```xml
<changeSet id="3" author="dev">
    <createTable tableName="posts">
        <column name="id" type="BIGSERIAL">
            <constraints primaryKey="true" nullable="false"/>
        </column>
        <column name="user_id" type="BIGINT">
            <constraints nullable="false" foreignKeyName="fk_posts_user"
                references="users(id)"/>
        </column>
        <column name="content" type="TEXT">
            <constraints nullable="false"/>
        </column>
    </createTable>
    <rollback>
        DROP TABLE posts;
    </rollback>
</changeSet>
```

### Rollback Strategies

| Type | Description |
|------|-------------|
| **Automatic** | Liquibase generates rollback for standard changes |
| **Custom SQL** | `<rollback><sql>DROP TABLE posts;</sql></rollback>` |
| **Reference** | `<rollback changeSetId="1" changeSetAuthor="dev"/>` |
| **Empty** | `<rollback/>` (no rollback possible) |

---

## Migration Best Practices

### Do

| Practice | Reason |
|----------|--------|
| Small, atomic migrations | Easier review, faster rollback |
| Descriptive names | `V3__add_user_email_index.sql` |
| Test rollback locally | Before production |
| Use transactions | Atomicity |
| Idempotent repeatable migrations | Safe re-runs |
| Version control migrations | Git history |

### Don't

| Anti-Pattern | Problem |
|--------------|---------|
| Modify applied migrations | Breaks checksums, breaks other environments |
| Large data migrations in single script | Long locks, timeout risk |
| Schema changes without rollback | No way back |
| Direct production DB edits | Bypasses version control |
| Skip validation in CI | Broken migrations reach prod |

---

## CI/CD Integration

### Flyway (GitHub Actions)

```yaml
# .github/workflows/flyway.yml
name: Flyway Migrate
on: [push, pull_request]
jobs:
  migrate:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: flyway/flyway-action@v1
        with:
          url: ${{ secrets.DB_URL }}
          user: ${{ secrets.DB_USER }}
          password: ${{ secrets.DB_PASS }}
          locations: filesystem:db/migration
          command: migrate
```

### Liquibase (GitHub Actions)

```yaml
# .github/workflows/liquibase.yml
name: Liquibase Update
on: [push, pull_request]
jobs:
  update:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: liquibase-github-actions/setup-liquibase@v1
      - uses: liquibase-github-actions/run-liquibase@v1
        with:
          changelogFile: db/changelog/master.xml
          url: ${{ secrets.DB_URL }}
          username: ${{ secrets.DB_USER }}
          password: ${{ secrets.DB_PASS }}
          command: update
```

---

## Zero-Downtime Migrations

### Patterns

| Pattern | Description | Risk |
|---------|-------------|------|
| **Expand/Contract** | Add new column → migrate data → switch code → remove old | Low |
| **Dual Write** | Write to old and new, sync async, cutover | Medium |
| **Shadow Table** | New table, sync, rename | Low |
| **View Proxy** | View abstracts table, swap underneath | Low |

### Safe Column Addition

```sql
-- 1. Add nullable column (no lock)
ALTER TABLE users ADD COLUMN bio TEXT;

-- 2. Backfill in batches (if large)
UPDATE users SET bio = '' WHERE bio IS NULL;

-- 3. Add constraint (if needed)
ALTER TABLE users ALTER COLUMN bio SET NOT NULL;

-- 4. Deploy code using new column
```

### Safe Column Removal

```sql
-- 1. Remove from code (stop writing)
-- 2. Make nullable if not already
ALTER TABLE users ALTER COLUMN old_col DROP NOT NULL;

-- 2. Wait for deployment, verify no reads
-- 3. Drop column
ALTER TABLE users DROP COLUMN old_col;
```

---

## Source References

1. Flyway Documentation — https://flywaydb.org/documentation/
2. Liquibase Documentation — https://www.liquibase.org/documentation/
3. *Refactoring Databases: Evolutionary Database Design* — Ambler, Sadalage, Addison-Wesley, 2006
4. *Evolutionary Database Design* — Pramod Sadalage, Martin Fowler, 2006
5. PostgreSQL Documentation — DDL — https://www.postgresql.org/docs/current/ddl.html
