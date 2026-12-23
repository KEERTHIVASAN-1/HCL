# Day 35 - SonarQube and AI-Assisted Test Generation

## SonarQube

The shopping project contains Sonar properties for project identity and JaCoCo
coverage. With a running SonarQube server:

```powershell
cd "D:\hcl\shopping"
mvn verify
mvn sonar:sonar -Dsonar.host.url=http://localhost:9000
```

Use a project token when the server requires authentication:

```powershell
mvn sonar:sonar `
  -Dsonar.host.url=http://localhost:9000 `
  -Dsonar.token=<project-token>
```

Review findings in this order:

1. bugs that can change behavior or fail at runtime;
2. vulnerabilities and security-sensitive data flow;
3. code smells that hide defects or make behavior hard to test;
4. duplicated or unnecessarily complex code.

Do not "fix" a finding by suppressing it without evidence. Verify each change
with targeted tests and a new Sonar scan.

## AI test-generation workflow

Ask Copilot for a test draft, but treat the draft as untrusted:

1. identify the behavior and acceptance criteria;
2. ask for a focused test class;
3. inspect imports and mock types;
4. remove tests that only exercise framework behavior;
5. verify that stubs use the exact arguments the production code sends;
6. check that `verify` proves required interaction;
7. review captors for actual values, not just type matches;
8. run `mvn test` and inspect failures.

## Critical review of generated mocks

Common generated-test mistakes:

- mocking the class under test;
- returning a default `null` without a stub;
- verifying a method that is not required by the behavior;
- using `any()` so broadly that the test cannot detect wrong arguments;
- asserting only that no exception occurred;
- making a test pass because a mock method is never called;
- adding a captor without asserting the captured values.

The final decision is test evidence and production behavior, not how polished
the generated test looks.
