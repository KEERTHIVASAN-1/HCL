# Assignment 7: Token-Based Security

Simple Spring Boot example with:

- one public endpoint: `GET /api/public`
- one login endpoint: `POST /api/login`
- two protected endpoints: `GET /api/admin` and `GET /api/student`
- two roles: `ADMIN` and `STUDENT`
- signed JWTs that expire after 15 minutes

## Run

```powershell
cd "Assignment/Assignment-7"
mvn spring-boot:run
```

## Login and request

Admin login:

```powershell
curl -X POST http://localhost:8080/api/login `
  -H "Content-Type: application/json" `
  -d '{\"username\":\"admin\",\"password\":\"admin123\"}'
```

Copy the `token` value and use it:

```powershell
curl http://localhost:8080/api/admin `
  -H "Authorization: Bearer <token>"
```

Student credentials are `student` / `student123`.

The public endpoint needs no token:

```powershell
curl http://localhost:8080/api/public
```

## Login-to-protected-request flow

```text
Client                         Application
  | POST /api/login             |
  | username + password         |
  |---------------------------->|
  |                         AuthenticationManager
  |                         checks username/password
  |                         and loads role
  |<----------------------------|
  | signed JWT (15-minute expiry|
  |
  | GET /api/admin              |
  | Authorization: Bearer JWT   |
  |---------------------------->|
  |                    Resource server:
  |                    1. validates signature
  |                    2. checks expiry
  |                    3. reads role claim
  |                    4. checks ADMIN role
  |<----------------------------|
  | 200 OK or 403 Forbidden     |
```

The login endpoint validates credentials and creates a JWT. The protected endpoint
does not use the login session. It receives the JWT in the `Authorization` header,
validates it, and applies role authorization.

## Token expiry and signature validation

- `JwtService` creates a token with `issuedAt` and `expiresAt`.
- The token expires 15 minutes after creation.
- `NimbusJwtDecoder` validates the HMAC signature using the configured secret.
- Spring's resource server rejects an expired token. A client must log in again
  when the access token expires.
- The `role` claim is converted to `ROLE_ADMIN` or `ROLE_STUDENT`, and
  `hasRole(...)` decides whether the endpoint is allowed.

## Refresh-token risks

This example does not use refresh tokens. If refresh tokens are added:

- A stolen refresh token can create new access tokens for a long time.
- Refresh tokens should be long-lived, random, stored securely, and rotated on
  every use.
- Old refresh tokens should be revoked after rotation.
- Refresh-token endpoints need rate limiting and replay detection.
- A refresh token should not carry user roles directly; the server should load
  the current account and roles when issuing a new access token.

## Sample security configuration review

The current configuration is a learning sample, not production-ready. Possible
weaknesses or missing controls:

1. **Hard-coded demo secret:** `application.properties` contains a fallback
   secret. Production must use a long random secret from a secure environment.
2. **No issuer/audience validation:** the token has no issuer or audience claim,
   so another token with the same secret could be accepted.
3. **No refresh-token flow:** this avoids refresh-token theft, but users must log
   in again after the 15-minute access token expires.
4. **No token revocation:** a valid token remains usable until expiry.
5. **No login rate limit or lockout:** repeated password guesses are not blocked.
6. **In-memory users:** users and passwords are reset when the application
   restarts; production needs a database and secure password storage.
7. **No HTTPS enforcement:** production should require TLS so bearer tokens are
   not exposed on the network.
8. **No key rotation:** changing the secret invalidates all tokens and there is
   no key identifier (`kid`) or key-management process.
9. **No security logging/monitoring:** failed login and authorization attempts
   should be logged and monitored.
