# Assignment 8: Testing and Quality

This small Spring Boot project demonstrates the requested testing and quality
topics using a hostel room-allocation API.

## What the project demonstrates

### JUnit 5

- Test structure: focused `@Test` methods.
- Assertions: `assertEquals`, `assertThrows`, and `assertTrue`.
- Lifecycle: `@BeforeAll`, `@BeforeEach`, `@AfterEach`, and `@AfterAll`.
- Parameterized tests: `@ParameterizedTest` with `@CsvSource`.

See `RoomCapacityRulesTest`.

### Mockito

- `@ExtendWith(MockitoExtension.class)`
- `@Mock` repository
- `@InjectMocks` service
- `when(...).thenReturn(...)` stubbing
- `verify(...)` and `verify(..., never())`
- `ArgumentCaptor` to inspect the actual saved entity

See `RoomAllocationServiceTest`.

### Integration testing

- `@SpringBootTest` starts the complete Spring context.
- H2 provides a temporary test database.
- `@AutoConfigureMockMvc` performs HTTP requests without a real server.
- `@WebMvcTest` tests only the controller and mocks its service.
- Testcontainers demonstrates a real PostgreSQL container.

See `RoomAllocationIntegrationTest`, `RoomAllocationControllerTest`, and
`PostgresContainerTest`.

### Clean code and coding standards

- Controller, service, repository, entity, DTO, and exception packages are
  separated.
- Constructor injection makes dependencies explicit.
- Methods and variables have descriptive names.
- Constants replace repeated capacity values.
- External input is validated at the API boundary.
- Exceptions are converted to consistent API errors by
  `GlobalExceptionHandler`.
- SLF4J logs unexpected errors without exposing internal details.

## Run tests

```powershell
cd "D:\hcl\Assignment\Assignment-8"
mvn test
```

Testcontainers skips the PostgreSQL test if Docker is unavailable because the
test uses `disabledWithoutDocker = true`.

## Generate the JaCoCo report

```powershell
mvn verify
```

Open `target/site/jacoco/index.html`.

Coverage is evidence of exercised code, not proof of correctness. Review
branch coverage and test intent, especially validation and exception paths.

## SonarQube scan

The `pom.xml` contains Sonar project identity and JaCoCo report properties.
With a running SonarQube server:

```powershell
mvn verify
mvn sonar:sonar -Dsonar.host.url=http://localhost:9000
```

For a token-protected server:

```powershell
mvn sonar:sonar `
  -Dsonar.host.url=http://localhost:9000 `
  -Dsonar.token=<project-token>
```

Review bugs first, then vulnerabilities, then code smells. Do not suppress a
finding without evidence. Verify every fix with targeted tests and a new scan.

## Copilot test-generation workflow

1. Ask Copilot for a test draft for one behavior.
2. Inspect imports and mock types.
3. Confirm the mock is not the class under test.
4. Check exact stub arguments.
5. Check that `verify` proves required interaction.
6. Assert captor values, not only their type.
7. Remove tests that only exercise framework behavior.
8. Run `mvn test` and review failures.

Treat AI-generated tests as untrusted drafts. A passing test is not enough;
review the test's intent and whether it can detect a real regression.
