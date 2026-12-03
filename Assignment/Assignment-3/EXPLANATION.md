# Assignment 3 - Git and Student Records

This assignment uses the student-record application in this directory to
demonstrate Git repository setup, branching, merging, conflict resolution,
Java/Maven ignore rules, and remote synchronization.

The application starts by listing three sample students. The feature branch
adds lookup by student ID.

See [GIT_WORKFLOW.md](GIT_WORKFLOW.md) for the branch and merge evidence,
including the deliberate conflict and its resolution.

## Run the application

From this directory:

```powershell
mvn clean package
java -jar target\student-record-app-1.0.0.jar
java -jar target\student-record-app-1.0.0.jar S02
```

`target/` and compiled Java classes are excluded by `.gitignore`.
