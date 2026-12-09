# Day 21 - Transactions, ACID, and Isolation Levels

This lesson uses a small bank-style account database to demonstrate reliable
transactions.

## Transactions

A transaction groups related SQL changes into one unit of work.

- `BEGIN` starts a transaction.
- `COMMIT` saves all changes made by the transaction.
- `ROLLBACK` cancels all changes made by the transaction.
- `SAVEPOINT` and `ROLLBACK TO` can cancel only part of a transaction.

The script demonstrates both a committed transfer and a rolled-back transfer
that fails the available-balance check.

## ACID properties

- **Atomicity:** A transfer is all or nothing. Neither account should change
  unless every step succeeds.
- **Consistency:** Constraints keep the database valid, such as a non-negative
  balance and a valid account in the transfer log.
- **Isolation:** Concurrent transactions cannot expose an intermediate,
  uncommitted transfer incorrectly.
- **Durability:** Once `COMMIT` succeeds, the changes remain after a crash or
  database restart.

## Isolation levels

The SQL standard isolation levels are:

1. `READ UNCOMMITTED` - lowest isolation; allows dirty reads.
2. `READ COMMITTED` - reads only committed data; data can change between reads.
3. `REPEATABLE READ` - repeated reads remain stable within a transaction.
4. `SERIALIZABLE` - highest isolation; transactions behave as if run in serial
   order.

The actual isolation behavior depends on the database engine. SQLite provides
transactions with snapshot isolation semantics and, in some configurations,
supports `PRAGMA read_uncommitted` for read-only access to shared-cache pages.
The standard `SET TRANSACTION ISOLATION LEVEL` statement is not how isolation
is configured in SQLite.

SQLite may expose or block changes differently depending on lock mode and
whether the database is shared-cache. `PRAGMA read_uncommitted = 0` is the
safe, default setting and prevents the connection from reading uncommitted
changes.

## Run the SQL

Python includes SQLite, so the script can be executed without installing a
separate SQLite package:

```powershell
python -c "import sqlite3; c=sqlite3.connect('day21.db'); c.executescript(open('day21.sql').read()); c.close()"
```

Run the command from this folder. The script creates a fresh database only
when `day21.db` does not already exist.
