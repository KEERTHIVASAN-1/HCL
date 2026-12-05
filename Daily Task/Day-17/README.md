# Day 17 — AI-Assisted Debugging & Stack Trace Interpretation

This lab uses GitHub Copilot as a debugging assistant for a small Hostel
Management failure. Copilot can suggest a diagnosis, but the developer must
verify the evidence against source code and tests.

## Run

```powershell
cd "D:\hcl\Daily Task\Day-17"
mvn clean package
java -jar target\day17-ai-debugging-1.0.0.jar
java -jar target\day17-ai-debugging-1.0.0.jar --legacy-bug
```

## What it demonstrates

- `HostelAllocationService` rejects blank room IDs and rooms with no beds.
- `--legacy-bug` reproduces a `NullPointerException` caused by dereferencing a
  missing room lookup.
- The normal run uses the safe lookup and allocates `S02` to `A-101`.
- `StackTraceAnalyzer` extracts the exception chain and first application frame
  for Copilot prompts or log review.

## Copilot debugging workflow

1. Reproduce the problem with `--legacy-bug`.
2. Copy the full trace, relevant source, and one-line reproduction.
3. Ask Copilot:

   ```text
   Explain this Java stack trace using only the evidence in the pasted code.
   Identify the exception, source line, likely root cause, and safest fix.
   Do not guess about code that is not shown. Suggest a focused regression test.
   ```

4. Compare the answer with the source and debugger variables.
5. Apply the smallest fix, not a broad catch or ignored exception.
6. Run the tests and rerun both modes.

## Stack trace interpretation checklist

- Read the top exception and message first.
- Read `Caused by:` sections from outer exception to root cause.
- Identify the application frame nearest the failure.
- Distinguish a confirmed fact from Copilot speculation.
- Verify that input, object state, and control flow match the line shown.
- Add or run a regression test before concluding the fix works.

## Example NPE

```text
java.lang.NullPointerException: Cannot invoke "Room.availableBeds()" because "room" is null
    at com.hclhostel.day17.HostelAllocationService.allocate(HostelAllocationService.java:...)
    at com.hclhostel.day17.Day17Main.main(Day17Main.java:...)
```

Interpretation:

- The `room` variable is null when `allocate` calls `room.availableBeds()`.
- The likely cause is a lookup for a room that does not exist in the map.
- The fix is to validate the lookup result before dereferencing it.
- A unit test should cover the missing-room case and assert a clear exception.

The room may be absent because the caller supplied an unknown room ID or because
the room map is incomplete. Confirm which one happened before changing data or code.
