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

I resolved the conflict by combining the intent into
`Build/package command: mvn clean package`, staged the README, and committed
the resolution. The resolved conflict branch was then merged into
`assignment-3/student-record-app`.

```text
2eccbfa Clarify application build command
d8436fc Clarify application package command
a487ef1 Resolve README wording merge conflict
c80286c Merge resolved documentation conflict
```

## Remote push and pull

The remote demonstration uses the dedicated `assignment-3/student-record-app`
branch; it does not push to or modify the remote `main` branch.
