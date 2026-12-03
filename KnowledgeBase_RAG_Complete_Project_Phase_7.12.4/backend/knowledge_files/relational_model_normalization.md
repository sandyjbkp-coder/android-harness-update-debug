# Relational Model and Normalization

**Source**: E.F. Codd — "A Relational Model of Data for Large Shared Data Banks" (1970); C.J. Date — *An Introduction to Database Systems* (8th ed.); ISO/IEC 9075 (SQL Standard)  
**Official URL**: https://www.iso.org/standard/76583.html (ISO/IEC 9075)  
**Applicable Version**: SQL:2016 / SQL:2023  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- Relational Model — Codd's Relational Model
- Normalization — Database Normalization, 1NF, 2NF, 3NF, BCNF, 4NF, 5NF
- Functional Dependency — FD, Determinant
- Candidate Key — Primary Key, Alternate Key
- Foreign Key — Referential Integrity
- Anomaly — Insertion, Deletion, Update Anomaly
- Armstrong's Axioms — Inference Rules for FDs
- Lossless Join Decomposition
- Dependency Preservation

## Definitions and Core Concepts

### Relational Model (Codd, 1970)

The relational model represents data as a collection of **relations** (tables) with the following properties:

1. **Atomic values** — Each attribute contains a single value (first normal form)
2. **No duplicate tuples** — Each row is unique (candidate key)
3. **Unordered rows/columns** — No implicit ordering
4. **Attribute domains** — Each attribute draws values from a defined domain

### Functional Dependencies (FD)

A functional dependency X → Y holds if, for any two tuples t1, t2 in a relation:
- t1[X] = t2[X] implies t1[Y] = t2[Y]

**Types**:
- **Trivial FD**: Y ⊆ X
- **Non-trivial FD**: Y ⊄ X
- **Full FD**: No proper subset of X determines Y
- **Partial FD**: Proper subset of X determines Y
- **Transitive FD**: X → Y and Y → Z implies X → Z

### Keys

- **Superkey**: Set of attributes that uniquely identifies a tuple
- **Candidate Key**: Minimal superkey (no proper subset is a superkey)
- **Primary Key**: Chosen candidate key
- **Alternate Key**: Candidate key not chosen as primary
- **Foreign Key**: Attribute(s) referencing primary key of another relation

---

## Normal Forms

### First Normal Form (1NF)

**Requirement**: All attribute values are atomic (no repeating groups, no nested relations).

**Violation example**:
```sql
-- Not 1NF: repeating groups
CREATE TABLE orders (
    order_id INT,
    customer VARCHAR(50),
    items VARCHAR(200)  -- "item1,qty1,price1;item2,qty2,price2"
);
```

**1NF-compliant**:
```sql
CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer VARCHAR(50)
);

CREATE TABLE order_items (
    order_id INT REFERENCES orders(order_id),
    item VARCHAR(50),
    qty INT,
    price DECIMAL(10,2),
    PRIMARY KEY (order_id, item)
);
```

### Second Normal Form (2NF)

**Requirement**: 1NF + No partial dependencies (no non-prime attribute depends on part of a candidate key).

**Violation example** (composite key):
```
StudentCourse(student_id, course_id, student_name, course_name, grade)
```
- PK: (student_id, course_id)
- student_name depends only on student_id → partial dependency

**2NF-compliant**: Decompose into:
```
Student(student_id, student_name)
Course(course_id, course_name)
Enrollment(student_id, course_id, grade)
```

### Third Normal Form (3NF)

**Requirement**: 2NF + No transitive dependencies (no non-prime attribute depends on another non-prime attribute).

**Violation example**:
```
Employee(emp_id, emp_name, dept_id, dept_name, dept_location)
```
- PK: emp_id
- dept_name depends on dept_id (non-key) → transitive dependency

**3NF-compliant**: Decompose:
```
Employee(emp_id, emp_name, dept_id)
Department(dept_id, dept_name, dept_location)
```

### Boyce-Codd Normal Form (BCNF)

**Requirement**: 3NF + For every non-trivial FD X → Y, X is a superkey.

Stronger than 3NF. Handles cases where 3NF allows anomalies due to overlapping candidate keys.

**Example where 3NF ≠ BCNF**:
```
StudentSubject(student, subject, teacher)
FDs: (student, subject) → teacher, teacher → subject
```
- 3NF satisfied but not BCNF (teacher → subject, teacher not superkey)

### Fourth Normal Form (4NF)

**Requirement**: BCNF + No non-trivial multi-valued dependencies (MVD).

**MVD**: X ↠ Y means Y is independent of other attributes given X.

### Fifth Normal Form (5NF / PJNF)

**Requirement**: 4NF + Every join dependency is implied by candidate keys.

**Practical note**: 3NF/BCNF sufficient for most applications. 4NF/5NF address edge cases with MVDs and join dependencies.

---

## Armstrong's Axioms (FD Inference Rules)

| Axiom | Rule |
|-------|------|
| **Reflexivity** | If Y ⊆ X, then X → Y |
| **Augmentation** | If X → Y, then XZ → YZ |
| **Transitivity** | If X → Y and Y → Z, then X → Z |
| **Union** | If X → Y and X → Z, then X → YZ |
| **Decomposition** | If X → YZ, then X → Y and X → Z |
| **Pseudotransitivity** | If X → Y and YZ → W, then XZ → W |

**Closure (X⁺)**: Set of all attributes functionally determined by X.

---

## Decomposition Properties

### Lossless Join Decomposition

Decomposition R → {R1, R2} is lossless if:
```
R1 ∩ R2 → R1    OR    R1 ∩ R2 → R2
```
(i.e., common attributes form a superkey of at least one component)

### Dependency Preservation

Decomposition preserves FDs if the closure of projected FDs equals original FD closure.

**Trade-off**: BCNF always lossless, but not always dependency-preserving. 3NF always dependency-preserving and lossless.

---

## Normalization Algorithm (3NF Synthesis)

1. Compute minimal cover of FDs
2. For each FD X → A in minimal cover, create relation (X, A)
3. If no relation contains a candidate key, add relation with candidate key
4. Remove redundant relations

---

## Denormalization (Controlled)

Intentional redundancy for read performance:

- **Materialized views**: Pre-computed joins/aggregates
- **Star schema**: Fact table + dimension tables (dimensional modeling)
- **Columnar storage**: OLAP workloads

**Trade-off**: Write complexity, storage overhead, potential inconsistency.

---

## Source References

1. Codd, E.F. — "A Relational Model of Data for Large Shared Data Banks", CACM 13(6), 1970
2. Date, C.J. — *An Introduction to Database Systems*, 8th ed., Addison-Wesley, 2004
3. Date, C.J. — *Database Design and Relational Theory*, O'Reilly, 2012
4. ISO/IEC 9075 — SQL Standard (SQL:2016, SQL:2023)
5. Bernstein, Goodman — "Concurrency Control and Recovery in Database Systems", Addison-Wesley, 1987
6. Silberschatz, Korth, Sudarshan — *Database System Concepts*, 7th ed., McGraw-Hill, 2019
