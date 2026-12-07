# Day 19 — Relational Databases and CRUD

This lesson uses a small hostel database to show how tables are related and how
to add, find, change, and remove data. The examples use simple SQLite-compatible
SQL.

## Tables and relationship

- `rooms` stores each room once.
- `students` stores each student and the ID of their room.
- `rooms.room_id` is the primary key. `students.room_id` is a foreign key that
  refers to it.
- One room can have many students. Each student in this example belongs to one
  room.

Keeping room details in `rooms` means we do not repeat the room number, floor,
and fee for every student.

## Normalization

Normalization organizes data to reduce repetition and avoid update mistakes.

- **1NF:** Each column contains one value per row. For example, a student has
  one `name` value, not a list of names in one cell.
- **2NF:** Every non-key column depends on the whole primary key. These tables
  use a single-column primary key, so there are no partial-key dependencies.
- **3NF:** Non-key columns depend on the key, not on another non-key column.
  Room details depend on `room_id`, so they belong in `rooms`, not `students`.

## When to use an RDBMS

Use a relational database management system (RDBMS) when data is structured,
has clear relationships, and needs reliable queries or updates. It is useful
for systems such as student records, orders, bookings, and payments. A
relational database can enforce keys and constraints so, for example, a student
cannot refer to a room that does not exist.

## Run the SQL

With SQLite installed, run these commands from this folder:

```powershell
sqlite3 day19.db
.read day19.sql
```

The script creates the tables and sample data, then demonstrates the SQL
operations. It is intended for a new `day19.db` database.
