# Day 27 - Spring Data JPA and AI-Assisted Review (17.12.2026)

This Spring Boot API uses H2 and Spring Data JPA to manage students assigned to
rooms. It demonstrates repositories, derived queries, pagination and sorting,
entity relationships, transactions, validation, and schema generation.

## Run and test

```powershell
cd "D:\hcl\Daily Task\Day-27"
mvn clean test
mvn spring-boot:run
```

The in-memory H2 database is populated with sample rooms and students when the
application starts. Data is reset when it stops.

## API examples

```http
GET /api/students?page=0&size=10&sort=name,asc
GET /api/students?name=asha&roomId=1&page=0&size=10&sort=email,asc
GET /api/students/1
POST /api/students
Content-Type: application/json

{"name":"Sam Lee","email":"sam@example.test","roomId":1}
```

The repository derives queries from method names. `Pageable` carries page and
sort information from the request into Spring Data. The entity relationship is
`Room` one-to-many `Student`, with the foreign key owned by `Student.room`.
Service methods mark reads as `@Transactional(readOnly = true)` and writes as
`@Transactional`; DTO mapping happens inside those transactions so lazy room
data is available without Open Session in View.

Hibernate creates and drops the demo schema with `ddl-auto=create-drop`.
This is suitable for a disposable exercise database, not production schema
management.

## Copilot review exercise

Ask Copilot to generate a repository query, DTO, or controller method, then
review the result against the code and tests. Example prompt:

```text
Add a pageable student search by room ID and a case-insensitive name fragment.
Return a response DTO, not a JPA entity. Keep database access in the service,
validate request data, preserve the existing transaction boundaries, and add
focused repository tests. Explain any query or fetch implications.
```

Before accepting generated code, check:

- HTTP methods, paths, status codes, and DTO boundaries.
- `@Valid` constraints and clear error responses.
- Correct derived-query property paths and relationship ownership.
- Pagination limits and deterministic sorting.
- Transaction boundaries and lazy-loading behavior.
- No accidental entity exposure, N+1 query, or broad exception fallback.
