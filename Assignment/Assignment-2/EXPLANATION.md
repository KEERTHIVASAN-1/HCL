# Assignment 2 - Streams, Optional, and Reports

This assignment contains Questions 3, 4, and 5. They reuse the `Student`
record and sample data from Question 1 in Assignment 1.

## Question 3 - Stream pipeline

- `filter()` selects passing students; `mapToInt()` extracts their marks.
- `count()`, `max()`, and `average()` are terminal operations that run each
  pipeline.
- `max()` and `average()` return optional numeric values, so the example uses
  `orElse()` to provide a fallback.

## Question 4 - Optional search

The search returns `Optional<Student>` instead of `null`.

- `ifPresent()` acts only when a student is found.
- `map()` gets the student's name, and `orElse()` provides a not-found message.
- `orElseThrow()` reports an error when the requested student must exist.

## Question 5 - Grades and report

- The switch expression converts each mark range into a grade.
- The text block keeps the multi-line report template readable.
- `String.formatted()` inserts the generated student rows into that template.

## How to run

From the parent `Assignment` directory, compile the shared student class and
the three question files into one output folder:

```powershell
javac --release 21 -d out Assignment-1\Q1_Students.java Assignment-2\Q3_StreamPipeline.java Assignment-2\Q4_OptionalSearch.java Assignment-2\Q5_ReportAndGrades.java
java -cp out Q3_StreamPipeline
java -cp out Q4_OptionalSearch
java -cp out Q5_ReportAndGrades
```
