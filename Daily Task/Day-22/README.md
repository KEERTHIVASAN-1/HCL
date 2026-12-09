# Day 22 - Generating and Validating SQL with Copilot

This lesson shows how to review AI-generated SQL instead of assuming it is
correct. The exercises use a small course-registration database and cover
joins, aggregations, `GROUP BY`, `HAVING`, and duplicate-safe calculations.

## AI-assisted workflow

1. Give Copilot a clear schema and the exact question to answer.
2. Review table names, join keys, join type, and aggregate functions.
3. Compare the generated query with an independent validation query.
4. Test it against edge cases such as students with no courses.
5. Check that repeated rows in one table do not inflate totals or averages.

## Join and aggregation checks

- Use `INNER JOIN` when only matching rows are required.
- Use `LEFT JOIN` when every row from the left table must remain.
- Join each foreign key to its matching primary key.
- Include non-aggregated `SELECT` columns in `GROUP BY`.
- Use `HAVING` for conditions on aggregate values.
- Use `DISTINCT` in `COUNT` only when counting unique values is intended.
- Verify each result with counts or independent totals.

## Exercise

The script creates:

- `students`
- `courses`
- `enrollments`

It demonstrates:

- An AI-style join that correctly lists a student's courses.
- A join that incorrectly produces one row per student instead of one course
  registration count.
- An incorrect aggregation that may multiply course amounts across duplicate
  registrations.
- A corrected aggregation.
- Validation queries that use independent conditions or totals.

## Run the SQL

Python includes SQLite, so no separate SQLite package is required:

```powershell
cd "D:\hcl\Daily Task\Day-22"
python -c "import sqlite3; c=sqlite3.connect('day22.db'); c.executescript(open('day22.sql', encoding='utf-8').read()); c.close()"
```
