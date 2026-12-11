import sqlite3
from pathlib import Path


SQL_FILE = Path(__file__).with_name("hostel_management.sql")


def print_results(cursor: sqlite3.Cursor, query_number: int) -> None:
    if cursor.description is None:
        return

    columns = [column[0] for column in cursor.description]
    rows = cursor.fetchall()
    print(f"\nQuery {query_number}:")
    print(" | ".join(columns))
    print("-" * (len(" | ".join(columns))))
    for row in rows:
        print(" | ".join(str(value) if value is not None else "NULL" for value in row))
    if not rows:
        print("(no rows)")


def run_sql(connection: sqlite3.Connection) -> None:
    sql_text = SQL_FILE.read_text(encoding="utf-8")
    statement_lines = []
    query_number = 0

    for line in sql_text.splitlines():
        statement_lines.append(line)
        statement = "\n".join(statement_lines)
        if not sqlite3.complete_statement(statement):
            continue

        statement_lines.clear()
        if not statement.strip():
            continue

        cursor = connection.execute(statement)
        if cursor.description is not None:
            query_number += 1
            print_results(cursor, query_number)

    if any(line.strip() and not line.lstrip().startswith("--") for line in statement_lines):
        raise ValueError("The SQL file ends with an incomplete statement.")


def main() -> None:
    if sqlite3.sqlite_version_info < (3, 39, 0):
        raise RuntimeError(
            "SQLite 3.39 or newer is required for RIGHT JOIN and FULL OUTER JOIN; "
            f"found {sqlite3.sqlite_version}."
        )

    print("Hostel Management Database (SQLite, in memory)")
    connection = sqlite3.connect(":memory:", isolation_level=None)
    try:
        connection.execute("PRAGMA foreign_keys = ON")
        run_sql(connection)
        print("\nAssignment queries completed.")
    finally:
        connection.close()


if __name__ == "__main__":
    main()
