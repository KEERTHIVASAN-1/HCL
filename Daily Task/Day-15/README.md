# Day 15 — Immutable Collections & Modern APIs

A small Hostel Management example for `List.of()`, `Map.of()`, modern `String`
methods, and reviewing a stream pipeline.

## Run

From this directory:

```powershell
mvn -q clean package
java -jar target\day15-immutable-collections-1.0.0.jar
```

## What to notice

- `List.of()` and `Map.of()` create unmodifiable collections.
- `strip()` trims Unicode whitespace; `isBlank()` detects empty or whitespace-only names.
- `repeat()` repeats a string.
- The stream cleans names, removes blank names and residents without a known room, then sorts the remaining names.
- The result is checked against an expected list. When reviewing generated functional code, confirm each filter matches the requirement, the order of transformations is sensible, and the final result is correct.

## Copilot practice

Ask Copilot: “Write a stream pipeline that lists sorted, nonblank resident names
only for rooms with beds.” Compare its answer with `Day15Main.java`: check the
room filter, `strip()` before `isBlank()`, sorting, and the expected result.
