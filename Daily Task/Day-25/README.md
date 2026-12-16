# Day 25 - RESTful API Development

This Spring Boot application exposes an in-memory task resource. It demonstrates
controllers, request mapping, DTOs, path variables, query parameters, and JSON
content negotiation.

## Run and test

```powershell
cd "D:\hcl\Daily Task\Day-25"
mvn clean test
mvn spring-boot:run
```

The API is available at `http://localhost:8080/api/tasks`. Data is held in
memory and resets when the process restarts.

## Endpoints

| Method and path | Behavior |
|---|---|
| `GET /api/tasks?status=OPEN` | List tasks, optionally filtered by status |
| `GET /api/tasks/{id}` | Read one task |
| `POST /api/tasks` | Create a task and return `201` with `Location` |
| `PUT /api/tasks/{id}` | Replace all task fields |
| `PATCH /api/tasks/{id}/status` | Change only the status |
| `DELETE /api/tasks/{id}` | Delete a task and return `204` |

Example request:

```http
POST /api/tasks
Content-Type: application/json
Accept: application/json

{
  "title": "Review the API",
  "description": "Check request and response shapes",
  "status": "OPEN"
}
```

The controller declares JSON as its response representation. An incompatible
`Accept` header produces `406 Not Acceptable`; an unsupported request
`Content-Type` produces `415 Unsupported Media Type`.

Compare the method semantics and status codes with the Day 24 design exercise.
