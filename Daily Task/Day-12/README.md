# Day 12 — Assessment 1: Core Java Checkpoint

This plain Java console application extends the Hostel Management exercises
with two in-memory workflows: student registration and bed allocation.

## Workflows

- Register a student with a unique ID, name, and email.
- Allocate one available bed to a registered student. A student can have only
  one allocation, and each bed can be assigned only once.

The sample inventory contains rooms A-101 (2 beds), A-102 (1 bed), and
B-201 (2 beds). Data is kept in memory and resets when the program exits.

## Core Java concepts

The application uses input validation, loops, conditions, a `Scanner`,
encapsulated model classes, inheritance, method overriding, runtime
polymorphism, overloaded registration methods, custom checked exceptions,
`try-catch-finally`, `ArrayList`, `LinkedHashMap`, and `HashMap`.

## Compile and run

From this directory, with a JDK installed:

```powershell
javac --release 21 -Xlint:all -d out src\main\java\com\hclhostel\assessment\HostelModel.java src\main\java\com\hclhostel\assessment\HostelService.java src\main\java\com\hclhostel\assessment\Main.java
java -cp out com.hclhostel.assessment.Main
```
