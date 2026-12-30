# Day 36 - Backend Checkpoint: REST API with JWT, Validation, and JPA

## Objective

Build a focused Spring Boot REST API that demonstrates:

- JWT authentication and authorization;
- Bean Validation for external input;
- JPA persistence with a relational database;
- consistent HTTP status codes and error responses;
- a small integration test suite.

Use a new Spring Boot project or a named package in the existing shopping
project. Keep the exercise small: one domain entity, one repository, one
service, and one controller.

## Suggested domain

Use `Task` or `Product` with fields such as:

- `id`;
- `name`/`title`;
- `description`;
- `status`;
- `createdAt`.

For a task API, `POST /api/tasks` creates a task, `GET /api/tasks` lists
tasks, `GET /api/tasks/{id}` reads one task, and `PUT /api/tasks/{id}`
updates it.

## JWT authentication

Use Spring Security and a JWT library. A login endpoint can return a signed
token, while protected endpoints require `Authorization: Bearer <token>`.

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        String token = jwtService.generateToken(authentication.getName());
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
```

Keep secrets in environment variables or a secrets manager. Never commit a
real JWT signing key. Use a sufficiently long secret or an asymmetric key
pair for production.

## Validation

Validate request DTOs at the API boundary:

```java
public record CreateTaskRequest(
    @NotBlank @Size(max = 100) String title,
    @Size(max = 500) String description,
    @NotNull TaskStatus status
) {
}
```

Use `@Valid` on controller request bodies. Add a global
`@RestControllerAdvice` that converts validation failures into a stable
`400` response. Do not expose stack traces or internal database messages.

## JPA persistence

Use a repository interface and a service layer:

```java
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(TaskStatus status);
}

@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(CreateTaskRequest request) {
        Task task = new Task(request.title(), request.description(), request.status());
        return repository.save(task);
    }
}
```

Use constructor injection, transactions for write operations, and a
repository query method instead of hand-written SQL when the JPA method
name expresses the query.

## Checkpoint acceptance criteria

- unauthenticated requests to protected endpoints return `401`;
- authenticated requests with insufficient role return `403`;
- invalid request DTOs return `400` with field-level validation messages;
- a valid create request returns `201` and a persisted entity;
- `GET` by a missing ID returns `404`;
- JPA persistence survives a new application context or database query;
- passwords and JWT signing secrets are not logged or committed;
- the test suite covers login, protected access, validation, persistence,
  and not-found behavior.

## Run

```powershell
mvn test
mvn spring-boot:run
```

Use H2 for fast tests and PostgreSQL for a local integration check. Keep
database credentials and JWT secrets in environment variables.
