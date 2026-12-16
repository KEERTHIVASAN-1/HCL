# Day 26 - Validation, Error Handling, and API Documentation

This Spring Boot API demonstrates Jakarta Bean Validation, `@Valid`,
`@RestControllerAdvice`, RFC 9457 `ProblemDetail` responses, and generated
OpenAPI documentation.

## Run and test

```powershell
cd "D:\hcl\Daily Task\Day-26"
mvn clean test
mvn spring-boot:run
```

Open Swagger UI at `http://localhost:8080/swagger-ui/index.html` or inspect the
OpenAPI document at `http://localhost:8080/api-docs`.

## Validation and errors

`CreateTaskRequest` rejects a blank title and limits title and description
lengths. The controller applies constraints with `@Valid`. The advice
translates validation failures and unknown task IDs to stable
`application/problem+json` responses with field-specific errors where
appropriate.

Try:

```http
POST /api/tasks
Content-Type: application/json

{"title":" ","description":"too short a title"}
```

Expect `400 Bad Request`, a Problem Details `title` and `detail`, and an
`errors` object identifying `title`.

## OpenAPI exercise

Compare the generated schema with the controller and DTOs. Confirm that the
endpoint paths, request schema, response schema, and status codes match the
implementation. Do not treat generated documentation as proof that validation
or error behavior works; the MockMvc tests verify those separately.
