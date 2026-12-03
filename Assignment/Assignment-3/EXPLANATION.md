# Assignment 3 - Git and Student Records

This assignment uses the student-record application in this directory to
demonstrate Git repository setup, branching, merging, conflict resolution,
Java/Maven ignore rules, and remote synchronization.

The application starts by listing three sample students. The feature branch
adds lookup by student ID.

See [GIT_WORKFLOW.md](GIT_WORKFLOW.md) for the branch and merge evidence,
including the deliberate conflict and its resolution.

## Run the application

From this directory, using JDK 21 or newer:

```powershell
java StudentRecordApp.java
java StudentRecordApp.java S02
```

The `.gitignore` includes Java class files, Maven's `target/` build folder,
and common IDE/OS files. This small example does not need Maven to run.
