# Day 33 - Integration Testing and API Testing

## Objective

Use `@SpringBootTest`, MockMvc, and a Testcontainers PostgreSQL smoke test.

## Implemented examples

- `ShoppingApiIntegrationTest` loads the full Spring context, uses H2, and
  sends real HTTP requests through MockMvc;
- `PostgresContainerTest` starts PostgreSQL in Docker and runs a simple SQL
  query. It is skipped automatically when Docker is unavailable.

## Run

```powershell
cd "D:\hcl\shopping"
mvn test
```

Run the container test only when Docker is available:

```powershell
mvn -Dtest=PostgresContainerTest test
```

## API test checklist

- `POST /api/products` returns `201` and the created product;
- `GET /api/products` returns the persisted product;
- invalid product input returns `400` with a useful message;
- a Testcontainers test proves that the configured PostgreSQL image can start
  and answer a SQL query.

## Integration-test boundary

The H2 test validates Spring wiring, JSON serialization, controller
exception handling, JPA persistence, and HTTP status/response shape.
Testcontainers validates a real PostgreSQL connection independently of the
application context.
