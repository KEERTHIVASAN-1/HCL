# Git Workflow Evidence

The application lives in the existing `KEERTHIVASAN-1/HCL` repository under
`Assignment/Assignment-3`; no nested Git repository was created.

## Feature branch and merge

The application scaffold was committed first. The search feature was then
implemented on `feature/search-students`, committed, and merged into
`assignment-3/student-record-app`:

```text
8d30901 Add student record application scaffold
e14e821 Add student lookup by ID
2969aa1 Merge student ID lookup feature
```

Running the app with an ID searches case-insensitively and reports either the
matching student or a not-found message.

## Deliberate merge conflict

Two branches independently edited the same README line:

- `conflict/build-docs` changed it to `Build command: ...`.
- `conflict/usage-docs` changed it to `Package command: ...`.

Merging the second branch into the first produced this Git output:

```text
Auto-merging Assignment/Assignment-3/README.md
CONFLICT (content): Merge conflict in Assignment/Assignment-3/README.md
Automatic merge failed; fix conflicts and then commit the result.
```

The conflict was resolved by combining the wording into
`Build/package command: mvn clean package`, then staging and committing the
README. The resolved branch was merged into `assignment-3/student-record-app`.
The project was later simplified to a single Java source file, so the current
README uses `java StudentRecordApp.java` instead of Maven commands.

```text
2eccbfa Clarify application build command
d8436fc Clarify application package command
a487ef1 Resolve README wording merge conflict
c80286c Merge resolved documentation conflict
```

## Remote push and pull

The remote demonstration uses the dedicated `assignment-3/student-record-app`
branch; it does not push to or modify the remote `main` branch.

The branch was pushed with `git push -u origin assignment-3/student-record-app`:

```text
branch 'assignment-3/student-record-app' set up to track 'origin/assignment-3/student-record-app'.
To https://github.com/KEERTHIVASAN-1/HCL.git
 * [new branch]      assignment-3/student-record-app -> assignment-3/student-record-app
```

From a new local branch based on `origin/main`, `git pull origin
assignment-3/student-record-app` fetched and fast-forwarded the assignment:

```text
From https://github.com/KEERTHIVASAN-1/HCL
 * branch            assignment-3/student-record-app -> FETCH_HEAD
Updating 8c3e7c9..75452da
Fast-forward
 6 files changed, 187 insertions(+)
```
