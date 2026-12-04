# Day 16 — Maven Project Structure & IDE Debugging

A small Hostel Management example for learning Maven basics and Java debugging.

## Project structure

- `pom.xml` — Maven project settings, dependencies, plugins, and profiles.
- `src/main/java` — application source code.
- `src/test/java` — test code.
- `target` — generated build files.

## POM and dependencies

The POM identifies the project with its group, artifact, and version. It sets
Java 21 and uses JUnit 5 as a **test-only dependency**, so it is used for tests
but not needed to run the application.

## Maven lifecycle

Run these commands from this directory:

```powershell
mvn clean
mvn validate
mvn compile
mvn test
mvn package
```

`clean` removes old build files. The other commands check the project, compile
source, run tests, and package the JAR. Run the app with:

```powershell
java -jar target\day16-default.jar
java -jar target\day16-default.jar S01
```

## Profiles

Profiles let Maven apply different build settings:

```powershell
mvn -Pdevelopment package
mvn -Pproduction package
```

The profile changes the JAR name to `day16-development.jar` or
`day16-production.jar`.

## IDE debugging

Open the Maven project and debug `Day16Main` with program argument `S02`.
Set a breakpoint inside `findResident`, then try:

- **Conditional breakpoint:** pause only when `id` is `"S02"`.
- **Logpoint:** print `id` without pausing.
- **Step over / in / out:** move to the next line, enter a method, or return to its caller.
- **Watch variables:** inspect `id` and `resident`.
- **Call stack:** see which methods led to the breakpoint.
- **Hot code replace:** change a method while debugging and apply the edit if supported.

## Expected output

```text
Day 16: Maven and IDE Debugging
Found: Ravi in room B-201
```
