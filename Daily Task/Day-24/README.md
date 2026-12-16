# Day 24 - REST Design Principles

Use this design exercise before implementing the API in Day 25. The example
resource is a task at `/api/tasks`.

## Resource and method design

| Request | Meaning | Success response | Idempotent? |
|---|---|---|---|
| `GET /api/tasks` | List tasks | `200 OK` | Yes |
| `GET /api/tasks/42` | Read one task | `200 OK` | Yes |
| `POST /api/tasks` | Create a task | `201 Created` with `Location` | No |
| `PUT /api/tasks/42` | Replace task 42 | `200 OK` or `204 No Content` | Yes |
| `PATCH /api/tasks/42/status` | Partially update status | `200 OK` | Depends on the patch |
| `DELETE /api/tasks/42` | Delete task 42 | `204 No Content` | Yes |

Use nouns for resource paths (`/tasks`, not `/getTasks`). Use plural
collections, stable identifiers, and query parameters for filtering or
pagination (`/api/tasks?status=OPEN&page=0&size=20`).

## Status-code exercise

- `200` - successful read or update with a response body.
- `201` - resource created; include a `Location` header.
- `204` - successful operation with no response body.
- `400` - malformed request or failed input validation.
- `404` - the requested resource does not exist.
- `409` - request conflicts with current state.
- `415` - unsupported request content type.
- `406` - no representation matches the `Accept` header.
- `500` - unexpected server failure; do not expose stack traces to clients.

## Idempotency

An operation is idempotent when repeating the same request has the same
intended effect as making it once. `PUT /api/tasks/42` sets the same resource
state on each repeat; `DELETE` leaves the resource absent after the first
successful request. `POST` normally creates another resource on each repeat.
Do not claim `PATCH` is idempotent unless the chosen patch operation guarantees
it.

## Statelessness

Each request must carry the information needed to process it. Do not rely on
server-side conversation state to understand a later request. Persisted
resource state is allowed; hidden per-client session state is not required for
the REST interaction.

## Review exercise

For each endpoint you design, write down the resource, method semantics,
request and response representation, status codes, and repeat-request
behavior. Check that:

1. The URI names a resource rather than an action.
2. The method matches the intended state change.
3. Errors use a meaningful 4xx status; unexpected failures use 5xx.
4. `POST` creation returns the created resource and its `Location`.
5. Pagination and filters are query parameters, not new action paths.
