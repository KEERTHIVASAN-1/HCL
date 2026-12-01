# Day 14 — Functional, Streams, Optional/Date-Time, Concurrency & Modern Java

Hostel Management themed study of modern Java (8 → 21). Every demo is small
and prints what it does, so you can read a file top-to-bottom and see the
result at the same time.

## Topics covered (from the training plan)

| Plan item | Where in this project |
|---|---|
| Lambda expressions; functional interfaces (Predicate, Function, Consumer, Supplier); method references | `LambdaBasics.java` |
| Streams API: creation; intermediate & terminal operations; Collectors API; parallel streams awareness | `StreamBasics.java` |
| Optional patterns (avoid null); `java.time` API | `OptionalDateTime.java` |
| Concurrency essentials: `Callable` & `Future`; `CompletableFuture` basics; when to use async | `ConcurrencyBasics.java` |
| Java 9–21 features: records; sealed classes; text blocks; switch expressions; `var`; pattern matching | `ModernJavaFeatures.java` + `HostelModel.java` |

## Files

| File | What it teaches |
|---|---|
| `HostelModel.java` | Records (`Student`, `Warden`, `Room`), a **sealed interface** (`Person`), and a compact constructor with validation. |
| `SampleData.java` | One tiny in-memory data set reused by all demos. |
| `LambdaBasics.java` | Lambdas + the four core functional interfaces + method references. |
| `StreamBasics.java` | Stream creation, lazy intermediate ops, terminal ops, Collectors, parallel streams. |
| `OptionalDateTime.java` | Safe "maybe missing" values with `Optional` + the `java.time` API. |
| `ConcurrencyBasics.java` | `Callable`/`Future`, `CompletableFuture` pipelines, and when async is worth it. |
| `ModernJavaFeatures.java` | `var`, records, sealed + pattern matching, text blocks, switch expressions. |
| `Day14Main.java` | Runs all five demos in order. |

## How to run

From the `Day-14` directory:

```powershell
mvn -q clean package
java -jar target\day14-modern-java-1.0.0.jar
```

Or, without Maven (needs a JDK 21+):

```powershell
javac --release 21 -d out (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp out com.hclhostel.day14.Day14Main
```

## Key ideas to remember

**Lambdas & functional interfaces**

- A lambda is an inline implementation of a functional interface (one abstract method).
- `Predicate<T>` → `test` → `boolean`; `Function<T,R>` → `apply` → `R`;
  `Consumer<T>` → `accept` → `void`; `Supplier<T>` → `get` → `T`.
- A method reference (`Room::freeBeds`, `System.out::println`) is just a shorter lambda
  when you only forward arguments to one method.

**Streams**

- A stream is a lazy pipeline: intermediate ops (`filter`, `map`, `sorted`) build it,
  a terminal op (`collect`, `count`, `sum`, `anyMatch`, `findFirst`) starts the work.
- `Collectors` turn a stream into collections/maps: `toList`, `groupingBy`,
  `partitioningBy`, `joining`, `mapping`.
- `parallelStream()` splits work across cores using a shared pool — only worth it for
  large, CPU-heavy, independent work with no shared mutable state.

**Optional & java.time**

- Return `Optional<T>` instead of `null`, then chain with `map` / `filter` / `orElse` /
  `orElseThrow` / `ifPresent`. Avoid calling `get()` without checking.
- `java.time` types (`LocalDate`, `Duration`, `Period`, `DateTimeFormatter`) are immutable
  and thread-safe — unlike the old `Date`/`Calendar`.

**Concurrency**

- `Callable<T>` + `Future<T>` = run a task elsewhere, fetch its result with `get()`.
- `CompletableFuture` builds non-blocking pipelines: `supplyAsync`, `thenApply`, `thenCombine`.
- Use async for I/O-bound or independent tasks; skip it for tiny CPU-only work.

**Java 9–21**

- Records remove boilerplate for immutable data; a compact constructor validates input.
- A sealed interface limits which types may implement it, which lets a
  pattern-matching `switch` be exhaustive (no `default` needed).
- Text blocks are multi-line strings; switch expressions return a value with arrow syntax;
  `var` infers a local type; pattern matching removes manual casts.

## Expected output (abridged)

```
=== Day 14: Modern Java (Hostel Management) ===

=== 1. Lambda Expressions & Functional Interfaces ===
A-101 has space? true
Label: A-101 (1 free)
  * A-101 (1 free)
  ...
=== 2. Streams API ===
From a list  : 4
Available rooms: [A-101, B-201]
Total free beds: 2
...
=== 3. Optional & Date/Time ===
Found id      : S2
...
=== 4. Concurrency (Callable/Future, CompletableFuture) ===
Future result : Allocated a bed in A-101
...
=== 5. Java 9-21 Key Features ===
var student   : Student[id=S3, name=Meena, email=meena@campus.edu]
...
```

## How this connects to the Hostel Management project

This day is a **reference kit**. When you build the Spring Boot version later, the same
ideas map directly onto real code:

- **Records** → request/response DTOs (e.g. `StudentDto`, `RoomDto`) instead of writing getters/setters.
- **Sealed interface + pattern matching** → model a closed set of outcomes (e.g.
  `AllocationResult` = `Allocated` | `NoBed | `Duplicate`) and handle each in a `switch`.
- **Streams + Collectors** → service-layer queries, e.g. group rooms by block, count free beds.
- **Optional** → `StudentRepository.findByEmail(...)` returning `Optional<Student>`.
- **CompletableFuture** → fire-and-forget side effects such as sending an allocation email.
- **switch expressions / text blocks** → cleaner configuration strings and controller logic.

## Git

```powershell
git add "Daily Task/Day-14"
git commit -m "Day 14: functional interfaces, streams, Optional, concurrency, Java 9-21 features"
```
