# Assignment 5 - Hostel Management Database

## Assignment brief

Design and query a relational database for a small hostel. The database tracks
hostels, rooms, students, room allocations, payments, and maintenance requests.
Run the included Python script to execute the SQL with Python's built-in SQLite.

**Requirements:** Python 3.9+ (no package installation or database server)

**Files:** `hostel_management.sql` contains the schema and queries;
`run_hostel_management.py` runs them and prints query results.

## Run

Open PowerShell in this assignment directory and run:

```powershell
python .\run_hostel_management.py
```

The database is created in memory each run, so no password, database setup, or
cleanup is needed. The SQL uses SQLite 3.39 or newer for `RIGHT JOIN` and
`FULL OUTER JOIN`; Python 3.11+ normally includes a compatible SQLite version.

## Work to complete

1. Run the script and inspect each table. Explain how each foreign key relates
   the tables.
2. Explain how the schema meets 1NF, 2NF, and 3NF. Identify a suitable use case
   for an RDBMS and one case where a different data store might fit better.
3. Run the CRUD and filtering examples. Add a query using `IN`, `BETWEEN`, and
   `LIKE` with your own search values.
4. Run each join and aggregation query. Explain why the outer joins preserve
   unmatched rows, and how `WHERE` differs from `HAVING`.
5. Inspect the view and indexes. Identify the unique, check, and foreign-key
   constraints, and explain the cascading delete configured for allocations
   and payments.
6. Run the transaction examples. Describe what `ROLLBACK` undoes, what
   `COMMIT` persists, and how isolation levels can affect concurrent changes.
7. Ask Copilot to generate a report showing each hostel's active residents and
   paid revenue. Compare its SQL to the verified query in the script and use
   the checklist below before trusting the generated result.

## Concept notes

- **When to use an RDBMS:** Hostel allocations and payments have structured
  relationships and need reliable constraints and transactions, making a
  relational database a good fit. A document store may suit highly variable,
  loosely related records better.
- **Normalization:** 1NF stores one value per column and avoids repeating
  groups. 2NF removes dependencies on only part of a composite key (these
  tables use single-column keys). 3NF keeps non-key facts dependent on their
  table's key, not on other non-key facts; hostel names, room details, student
  details, and payments are stored separately.
- **Joins and aggregates:** `INNER JOIN` returns matching rows; `LEFT`, `RIGHT`,
  and `FULL OUTER` joins preserve unmatched rows from the named side(s).
  `COUNT`, `SUM`, and `AVG` summarize groups; `WHERE` filters source rows and
  `HAVING` filters groups after aggregation.
- **Indexes and constraints:** SQLite uses B-tree indexes by default.
  Unique constraints create indexes too; the script also demonstrates a
  composite index and a partial index. Foreign keys protect relationships,
  `UNIQUE` prevents duplicate emails and room numbers, and `CHECK` validates
  values. `ON DELETE CASCADE` removes allocations and payments when their
  referenced student, room, or allocation is deleted.
- **Transactions:** ACID means atomicity, consistency, isolation, and
  durability. `COMMIT` persists a transaction; `ROLLBACK` undoes it. SQLite
  provides serializable isolation by default. `PRAGMA read_uncommitted` is
  available only between connections using shared cache. Other RDBMSs may
  expose `READ COMMITTED` and `REPEATABLE READ` as separate isolation levels.
- **Full join and foreign keys:** The maintenance query uses `FULL OUTER JOIN`.
  Since a maintenance request must reference a room, the foreign key prevents
  request-only unmatched rows; the example still demonstrates preserving rooms
  without requests.

## AI-generated SQL validation checklist

- Check every join predicate: `payments.allocation_id` references an allocation;
  it does not reference a student ID or room ID.
- Check the intended row set. Use `LEFT JOIN` when hostels or rooms with no
  matching rows must still appear.
- Check that each row is counted once. Joining payments to multiple
  allocations can duplicate student and room counts.
- Check that revenue filters to `paid` payments and that aggregates group by
  the correct hostel.
- Test boundary values and compare a few totals against the underlying rows.

## Concepts covered

| Topic | Where to find it |
| --- | --- |
| Normalized relational tables and relationships | Schema and relationship notes in `hostel_management.sql` |
| `CREATE`, `INSERT`, `UPDATE`, `DELETE` | Schema setup, seed data, and student CRUD example |
| `SELECT`, `WHERE`, `IN`, `BETWEEN`, `LIKE` | Filtering examples |
| `INNER`, `LEFT`, `RIGHT`, `FULL OUTER` joins | Join examples |
| `GROUP BY`, `HAVING`, `COUNT`, `SUM`, `AVG` | Hostel report |
| View, B-tree and partial indexes | Database objects section and concept notes |
| Foreign keys, unique, check, cascading | Table definitions |
| Transactions and isolation levels | Transaction examples and notes |
| AI query generation and validation | Work item 7 and checklist above |
