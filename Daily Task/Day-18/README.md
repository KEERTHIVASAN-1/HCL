# Day 18 — Maven, IDE Debugging, and AI-Assisted Stack Trace Analysis

A small Hostel Management task combining Maven project structure, POM profiles,
IDE debugging tools, JUnit testing, and Copilot-assisted exception analysis.

The program has two Java source files:

- `ResidentDirectory.java` — resident lookup and validation.
- `Day18Main.java` — runnable entry point and Copilot prompt.

## Run

```powershell
cd "D:\hcl\Daily Task\Day-18"
mvn clean compile
mvn test
mvn package

java -jar target\day18-default.jar
java -jar target\day18-default.jar --defect S99
java -jar target\day18-default.jar S03

mvn -Pdevelopment package
java -jar target\day18-development.jar

mvn -Pproduction package
java -jar target\day18-production.jar
```

## Maven components

- Standard `pom.xml`, `src/main/java`, and `src/test/java` directories.
- JUnit Jupiter `5.11.4` is the external test dependency.
- `compile` compiles source, `test` runs JUnit, and `package` creates a JAR.
- The `development` and `production` profiles change only the JAR name.

## IDE debugging exercise

Set a breakpoint in `ResidentDirectory.findResident` and run `Day18Main` with
argument `S02`.

- **Conditional breakpoint:** break only when `residentId` equals `"S02"`.
- **Logpoint:** log `residentId` and the returned resident name.
- **Step over:** execute the stream line without entering library code.
- **Step into:** enter `findResident`.
- **Step out:** return to `main`.
- **Watch:** inspect `residentId`, `residentId.strip()`, and `firstMatch`.
- **Call stack:** inspect `main` and `findResident` frames.
- **Hot code replace:** change the not-found message while paused and apply it
  if supported by the IDE.

Logical defect:

```java
public Resident findResidentDefective(String residentId) {
    return residents.stream()
            .filter(...)
            .findFirst()
            .orElseThrow();
}
```

Run `--defect S99`. The debugger shows `residentId`, the stream result, and an
`Optional.empty` or `NoSuchElementException`. The correct method validates the
input and uses an explicit `IllegalArgumentException` with the unknown ID.

## Copilot stack-trace exercise

Run:

```powershell
java -jar target\day18-default.jar --defect S99
```

Paste the exception and relevant source into Copilot with:

```text
Explain this Java exception using only the pasted source and stack trace.
Identify the exception type, first application frame, likely source, likely
root cause, and safest next debugging step. Do not guess beyond the evidence.
```

Compare the answer with the debugger:

- Exception type: `NoSuchElementException`.
- Message: no detail message.
- First application frame: `findResidentDefective`.
- Likely source: `orElseThrow()` on an empty optional.
- Root cause: unknown resident ID `S99`.
- Next step: inspect `residentId.strip()` and the stream/filter result.

## Expected output

```text
Day 18: Maven, Debugging, and Copilot
Found: Ravi in room B-201
```

The four JUnit tests should pass.
