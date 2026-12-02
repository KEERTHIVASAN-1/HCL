Assignment 1 - Students and Functional Interfaces

This assignment contains Questions 1 and 2.

## Question 1 - Student records

`Student` is a record, a compact way to define an immutable data holder. Java
automatically provides its constructor, accessors, and common methods such as
`toString()`. `List.of()` creates the sample list of 12 students.

## Question 2 - Functional interfaces

- `Predicate<Student>` tests whether a student's marks are at least 50.
- `Function<Student, String>` converts a student into a display line.
- `Consumer<String>` prints each line.
- The stream connects them with `filter()`, `map()`, and `forEach()`.

## How to run

From the `Assignment-1` directory:

```powershell
javac --release 21 Q1_Students.java Q2_FunctionalInterfaces.java
java Q1_Students
java Q2_FunctionalInterfaces
```
