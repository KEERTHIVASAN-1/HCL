# Day 29 - Authentication and Authorization

## Simple meaning

- **Authentication** answers: "Who is this user?"
- **Authorization** answers: "Can this user use this endpoint?"
- **Authentication** happens before **authorization**.

## Spring Security filter chain

```text
HTTP request
   |
   v
Security filter chain
   |
   +-- BearerTokenAuthenticationFilter
   |      Reads "Authorization: Bearer <JWT>"
   |      Verifies the JWT and creates an authentication
   |
   +-- AuthorizationFilter
          Checks endpoint rules such as hasRole("ADMIN")
   |
   +-- Controller
          Runs only when authentication and authorization pass
```

The filter chain is an ordered list of security filters. Each filter can:

- allow the request to continue;
- stop it with `401 Unauthorized`; or
- stop it with `403 Forbidden`.

## Important status codes

- `401 Unauthorized`: no valid login/JWT was provided.
- `403 Forbidden`: valid JWT exists, but the role cannot use the endpoint.

## Security configuration

The Day 30 project configures:

```java
.requestMatchers("/api/public", "/api/login", "/api/refresh").permitAll()
.requestMatchers("/api/admin").hasRole("ADMIN")
.requestMatchers("/api/student").hasRole("STUDENT")
.anyRequest().authenticated()
```

The configuration also:

- disables CSRF because the API uses stateless bearer tokens;
- uses stateless sessions;
- validates JWT signatures and expiry;
- maps the JWT `role` claim to `ROLE_ADMIN` or `ROLE_STUDENT`.

## Authentication vs authorization example

```text
Student JWT -> GET /api/admin
   Authentication succeeds because the JWT is valid.
   Authorization fails because the role is STUDENT.
   Result: 403 Forbidden.
```

## Day 30 implementation

The runnable code is in [Day-30](../Day-30). It demonstrates login, JWT
validation, protected endpoints, role checks, and refresh-token rotation.
