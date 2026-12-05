# Assignment 4 — Maven Project and AI-Assisted Debugging

## Submission details

- **Assignment number:** 4
- **Student name:** ____________________
- **Roll number:** ____________________
- **Problem statement:** Build a standard Maven Java project, use an external
  testing dependency, identify a logical defect through debugging, and interpret
  a supplied stack trace.
- **Approach:** Use JUnit 5 for focused tests, inspect the defective bed
  calculation with IDE breakpoints and variable values, then apply the correct
  subtraction and confirm the correction with tests.

## 1. Maven project structure

```text
Assignment-4/
├── pom.xml
├── README.md
├── SUPPLIED_STACK_TRACE.txt
└── src/
    ├── main/java/com/hclhostel/assignment4/
    │   ├── Assignment4Main.java
    │   └── BedAvailabilityCalculator.java
    └── test/java/com/hclhostel/assignment4/
        └── BedAvailabilityCalculatorTest.java
```

The project follows Maven's standard source layout.

## 2. External dependency

JUnit Jupiter `5.11.4` is declared in `pom.xml` with test scope. It is required
to compile and run repeatable automated unit tests. It is not added to the
application JAR because JUnit is needed only during testing.

## 3. Maven lifecycle

Run these commands from this directory:

```powershell
mvn compile
mvn test
mvn package
```

The package creates:

```text
target\assignment-4-ai-debugging-1.0.0.jar
```

Run the corrected and defective versions:

```powershell
java -jar target\assignment-4-ai-debugging-1.0.0.jar
java -jar target\assignment-4-ai-debugging-1.0.0.jar --defect
java -jar target\assignment-4-ai-debugging-1.0.0.jar --invalid
```

## 4. Logical defect, breakpoint debugging, and correction

The defect is in `BedAvailabilityCalculator.defectiveCalculation()`:

```java
return capacity - occupiedBeds + 1;
```

For capacity `4` and `1` occupied bed, this incorrectly returns `4`.

### Debugging procedure

1. Set a breakpoint in `Assignment4Main` at the `availableBeds` assignment.
2. Run the program with `--defect`.
3. Step into `defectiveCalculation()`.
4. Inspect `capacity`, `occupiedBeds`, and the expression result.
5. Confirm the expected result is `4 - 1 = 3`, while the actual expression
   produces `4 - 1 + 1 = 4`.

The corrected implementation is:

```java
return capacity - occupiedBeds;
```

The correction is in `calculateAvailableBeds()`. The defective method is kept
only to demonstrate the before-debugging behavior; the normal program calls the
correct method.

## 5. Supplied stack trace analysis

The supplied trace is in `SUPPLIED_STACK_TRACE.txt`.

- **Exception type:** `java.lang.IllegalArgumentException`.
- **Likely source:** `BedAvailabilityCalculator.validate()` line 25, where
  occupied beds are compared with room capacity.
- **Confirmed by the message:** the caller supplied 5 occupied beds for a room
  with capacity 4.
- **Likely root cause:** invalid input reached the calculation; the guard
  correctly rejected it.
- **Next debugging step:** set a breakpoint in `validate()` and inspect
  `capacity` and `occupiedBeds`, then verify that the caller never supplies
  an occupied-bed count greater than the room capacity.

Copilot prompt:

```text
Explain this stack trace using the pasted source and exception only.
Identify the exception type, source line, likely root cause, and next
debugging step. Do not guess beyond the evidence shown.
```

## Output evidence

Expected corrected output:

```text
Assignment 4: Maven + AI-Assisted Debugging
Capacity: 4
Occupied: 1
Available: 3
```

Expected defective output:

```text
Assignment 4: Maven + AI-Assisted Debugging
Capacity: 4
Occupied: 1
Available: 4
```

JUnit test evidence:

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

## Learning reflection

- Maven's standard structure makes source, tests, build settings, and generated
  files easy to locate.
- JUnit 5 provides repeatable tests for normal and edge cases.
- Breakpoints and variable inspection verify the defect instead of relying on
  an assumption.
- Stack-trace messages identify the exception, while source and debugger state
  are needed to identify the root cause and correct next step.
