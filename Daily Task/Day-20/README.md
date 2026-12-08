# Day 20 — Joins, Aggregations, Views, and Indexes

This SQLite lesson uses customers and orders to demonstrate joins, grouping,
aggregate functions, views, indexes, and constraints.

- **Joins:** `INNER` matches rows; `LEFT` keeps every left-side row; `RIGHT`
  keeps every right-side row; `FULL` keeps unmatched rows from both sides.
- **Aggregations:** `GROUP BY` makes one result per customer; `HAVING` filters
  groups. `COUNT`, `SUM`, and `AVG` calculate order statistics.
- **Views and indexes:** A view stores a reusable query. SQLite uses
  B-tree indexes; `UNIQUE` also enforces distinct values and creates an index.
  Other database systems may provide additional index types.
- **Constraints:** `NOT NULL`, `UNIQUE`, and `CHECK` validate values. The
  foreign key links orders to customers; `ON DELETE CASCADE` removes a
  customer's orders when that customer is deleted.

Run with SQLite 3.39 or newer for `RIGHT` and `FULL` joins:

```powershell
sqlite3 day20.db
.read day20.sql
```
