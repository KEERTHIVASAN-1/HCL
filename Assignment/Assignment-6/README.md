# Assignment 6 - Spring Boot REST API Design

## Objective

Develop a Spring Boot REST service for managing student records and document
the API. The HostelHub implementation demonstrates controller, service,
repository, entity, and DTO separation.

## Requirements and implementation

| Requirement | HostelHub implementation |
| --- | --- |
| REST service | Spring Boot controllers in `hostel-backend/src/main/java/com/hostelhub/controller` |
| Responsibility separation | Controller → service → repository; JPA entities in `entity`; API request/response types in `dto` |
| HTTP operations | `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` are used where appropriate |
| Bean Validation | DTO/entity constraints and `@Valid` on request parameters |
| Centralized errors | `@RestControllerAdvice` is a REST-specific form of `@ControllerAdvice` |
| OpenAPI | Springdoc/OpenAPI configuration and Swagger UI annotations |

## Project structure and key code

### Controller

[StudentController.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/controller/StudentController.java)

- Base path: `/api/students`
- `GET /api/students` — list students
- `GET /api/students/{id}` — get one student
- `POST /api/students` — create a student
- `PUT /api/students/{id}` — replace editable student fields
- `PUT /api/students/{studentId}/room/{roomId}` — assign a room
- `DELETE /api/students/{id}` — delete a student
- `DELETE /api/students/{studentId}/room` — remove a room assignment

Use `PATCH` for partial updates in modules such as complaint status and
application review:

- `PATCH /api/complaints/{id}/status`
- `PATCH /api/applications/{id}/review`

These paths may be reviewable in their respective controllers.

### Service

[StudentService.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/service/StudentService.java)

The service contains business rules, including uniqueness checks, room
capacity checks, room assignment, update, and delete behavior. Constructor
injection supplies repositories and `EntityValidator`.

### Repository

[StudentRepository.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/repository/StudentRepository.java)

The repository extends `JpaRepository<Student, Long>` and declares lookup,
existence, count, and relationship queries.

### Entity

[Student.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/entity/Student.java)

The JPA entity maps the `student` table and the relationship to `room`.

### DTO

[StudentRequest.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/dto/StudentRequest.java)

This request DTO defines the external create/update JSON contract and
converts it to a `Student` entity through `toEntity()`.

[StudentResponse.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/dto/StudentResponse.java)

This response DTO controls the JSON returned to clients and maps an entity
to an API response.

The request flow is:

```text
HTTP JSON -> StudentRequest -> @Valid -> Controller -> Service ->
Student entity -> Repository -> StudentResponse -> HTTP JSON
```

## Validation

Example constraints in `StudentRequest`:

- `studentNumber`, `name`, and `email` must not be blank.
- String fields have maximum lengths.
- `email` must have a valid email format.
- `yearOfStudy` must be at least 1.

Controllers use `@Valid @RequestBody` on create/update operations. Validation
errors are handled centrally instead of by controller-specific try/catch code.

## Centralized exception handling

[GlobalExceptionHandler.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/exception/GlobalExceptionHandler.java)

The application uses `@RestControllerAdvice`, a REST-specific specialization
of `@ControllerAdvice`. `@ExceptionHandler` methods map exceptions to HTTP
responses:

- `404 Not Found` — resource not found
- `400 Bad Request` — validation or malformed request
- `409 Conflict` — duplicate or business-rule violation
- `401 Unauthorized` — authentication failure
- `500 Internal Server Error` — unexpected server error

[ApiErrorResponse.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/dto/ApiErrorResponse.java)
provides the structured error response with timestamp, status, error, message,
and request path.

## Constructor dependency injection

For example, `StudentController` declares `StudentService` and `RoomService`
as final fields and receives them through its constructor. `StudentService`
receives repositories and `EntityValidator` through its constructor. Spring
Boot resolves these beans automatically; field injection and `@Autowired` are
not required.

This makes dependencies explicit, supports loose coupling, and makes the
components easier to test.

## OpenAPI documentation

[OpenApiConfig.java](../../HostelManagement/hostel-backend/src/main/java/com/hostelhub/config/OpenApiConfig.java)
defines API metadata and a Bearer security scheme. Controller classes and
operations use Springdoc tags and `@Operation`, `@ApiResponse`, and
`@SecurityRequirement` annotations.

When the backend is running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

The Swagger UI shows generated endpoint paths, DTO request/response schemas,
HTTP operations, and protected-operation security requirements.

## Short review demonstration

1. Start the HostelHub backend and open Swagger UI.
2. Log in with `POST /api/auth/login`.
3. Click **Authorize**, enter the returned bearer token, and run an authorized
   request such as `GET /api/students`.
4. Create a student with `POST /api/students`.
5. Read or update the created student using `GET /api/students/{id}` or
   `PUT /api/students/{id}`.
6. Demonstrate `PATCH` on a complaint status or application review endpoint.
7. Delete or vacate a student where permitted.
8. Show an invalid request for `400`, a missing ID for `404`, and a duplicate
   value for `409`.

## Run the completed assignment

```powershell
cd "D:\hcl\Assignment\Assignment-6"
mvn test
mvn spring-boot:run
```

Open:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

The project uses an in-memory H2 database and is runnable independently of
HostelHub. It currently includes request/response DTOs, JPA entity and
repository, constructor-injected service/controller, create/read/update/PATCH/
delete operations, Bean Validation, centralized error handling, tests, and
OpenAPI configuration.

## Conclusion

The implementation separates API contracts, controllers, business logic,
persistence, and JPA entities. Bean Validation validates input, controller
advice centralizes errors, constructor injection manages dependencies, and
OpenAPI provides readable endpoint/request/response documentation.
