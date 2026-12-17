# Day 28 - AI-Assisted REST Code Generation and Review

## Objective

Use GitHub Copilot to generate controllers, DTOs, and repository methods, then
review the generated code for REST design violations and missing validation.
Do not accept generated code merely because it compiles.

## Lab exercise

Create the implementation in a copy or a test project, or apply it to the
HostelHub student module. The goal is not to let Copilot modify several modules
unverified. Keep the scope limited to one controller, DTO pair, repository
methods, and focused tests.

Use the HostelHub student and room concepts as the target. Start from
`HostelManagement/hostel-backend` or a small Spring Boot project, and ask
Copilot to generate:

1. a student search/creation DTO;
2. a controller for `GET`, `POST`, and `PATCH` operations;
3. repository methods for derived searches and existence checks; and
4. focused tests for validation and REST status codes.

Example prompt:

```text
In this Spring Boot project, add Student API operations for:
- GET /api/students by optional name and roomId, with pagination;
- POST /api/students;
- PATCH /api/students/{id}.

Use request and response DTOs rather than exposing JPA entities.
Apply Bean Validation, use constructor injection, and keep persistence in
repositories and business rules in a service.
Return appropriate 200, 201, 204, 400, 404, and 409 responses.
Do not change existing endpoint behavior or database entities.
Explain generated repository query names and add focused tests.
```

## Review the generated controller

Check that the controller:

- uses resource-oriented paths and HTTP methods for their semantics;
- uses DTOs for input and output;
- applies `@Valid` to JSON request DTOs;
- uses `201 Created` and `Location` for successful creation;
- uses `204 No Content` only when no response body is appropriate;
- uses `400` for invalid input, `404` for missing resources, and `409` for
  conflicts;
- does not put database/business rules directly in the controller;
- does not expose passwords, entities, internal IDs, or sensitive fields.

A REST violation example is `POST /api/students/delete/{id}` or
`GET /api/students/create`, because actions should not replace HTTP method
semantics and collection actions should use resource-oriented paths.

## Review the generated DTO

Check every external field and:

- required text fields have `@NotBlank`;
- length limits use `@Size`;
- email fields use `@Email`;
- numeric fields use appropriate `@Positive`, `@Min`, or `@NotNull`;
- optional PATCH fields do not receive `@NotBlank` in a way that rejects an
  omitted field accidentally;
- nested collections and objects are validated;
- unknown fields are handled according to project policy;
- request DTO fields differ from response DTO fields when necessary.

A generated DTO may compile while still missing uniqueness rules or cross-field
checks. Bean Validation is useful for field constraints, but uniqueness and
database/state rules belong in the service/repository/exception-handling flow.

## Review repository methods

Check that derived method names match actual entity property names and
relationship paths. For example:

```java
Page<Student> findByNameContainingIgnoreCaseAndRoom_Id(
        String name,
        Long roomId,
        Pageable pageable
);
```

Confirm:

- `Pageable` is present for paged searches;
- sorting is deterministic;
- relationship property names are correct;
- derived query methods do not load unnecessary entities;
- count/exists queries can enforce uniqueness efficiently;
- method names match the Spring Data property traversal rules.

Repository interfaces do not replace service validation or transaction
boundaries.

## AI output review checklist

Before accepting generated code, verify:

1. [ ] The controller route and method match REST semantics.
2. [ ] Request and response DTOs separate the API contract from JPA entities.
3. [ ] `@Valid` is applied to request bodies.
4. [ ] Constraints cover required fields, formats, lengths, and numeric ranges.
5. [ ] Uniqueness and room capacity/state rules are checked in the service.
6. [ ] Missing resources and conflicts map to `404` and `409`.
7. [ ] Pagination parameters and response type are consistent.
8. [ ] Repository property and relationship names match the entities.
9. [ ] Tests cover success, validation failure, not found, and conflict.
10. [ ] No unrelated schema/controller behavior was changed.

## Review a deliberately incomplete AI output

Copilot may produce code that looks complete but contains one or more of these
problems:

- controller has `GET /students/delete/{id}` instead of `DELETE /students/{id}`;
- create returns `200` instead of `201`;
- request DTO has no `@NotBlank`, `@Email`, or length constraints;
- repository uses `findByRoom(Room room)` even though a paged search should
  use `roomId`;
- response DTO exposes the JPA entity or password-like field;
- uniqueness is checked only in a database constraint, but the API has no
  clear `409` handling;
- PATCH treats omitted optional fields as `null` but overwrites them when a
  generated merge implementation is incorrect;
- tests cover only the happy path.

Explain each finding in terms of contract, validation, HTTP semantics,
transaction/state behavior, or test evidence.

## Suggested validation

The folder is now a runnable small Spring Boot task:

```powershell
cd "D:\hcl\Daily Task\Day-28"
mvn test
mvn spring-boot:run
```

The sample uses H2 and exposes `GET /api/students` and `POST /api/students`.
Use it to compare Copilot-generated/expected code with the review checklist.

Run the project tests, then manually test:

- valid create → `201` with `Location`;
- invalid email/blank required field → `400`;
- missing student → `404`;
- duplicate student number/email → `409`;
- valid partial update → `200`;
- paginated search → page metadata and deterministic results.

Compare the result with [Day-25](../Day-25), [Day-26](../Day-26), and
[Day-27](../Day-27). Use Copilot as a generator and reviewer, but keep source
evidence, tests, and the project conventions as the deciding authority.

