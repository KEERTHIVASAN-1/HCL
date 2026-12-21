# Day 30 - JWT Authentication

This is a small, runnable Spring Boot example.

## Run

```powershell
cd "D:\hcl\Daily Task\Day-30"
mvn spring-boot:run
```

## Login

```powershell
curl -X POST http://localhost:8080/api/login `
  -H "Content-Type: application/json" `
  -d '{\"username\":\"admin\",\"password\":\"admin123\"}'
```

The response contains:

- `accessToken`: expires in 15 minutes;
- `refreshToken`: single-use token used to create a new pair.

Student credentials are `student` / `student123`.

## Protected request

```powershell
curl http://localhost:8080/api/admin `
  -H "Authorization: Bearer <accessToken>"
```

Use `/api/student` for the STUDENT role.

## Refresh

```powershell
curl -X POST http://localhost:8080/api/refresh `
  -H "Content-Type: application/json" `
  -d '{\"refreshToken\":\"<refreshToken>\"}'
```

The old refresh token is removed. A new access token and refresh token are
returned. Reusing the old token fails.

## JWT structure

A JWT has three Base64URL parts:

```text
header.payload.signature
```

The example's payload includes:

- `sub`: username;
- `iat`: issued time;
- `exp`: expiry time;
- `role`: `ADMIN` or `STUDENT`.

The signature proves that the token was created by the server and was not
changed.

## Login flow

```text
Client -> POST /api/login
       -> AuthenticationManager checks username/password
       -> creates access JWT + refresh token
       <- returns both tokens

Client -> GET /api/admin with Bearer access JWT
       -> resource server checks signature and expiry
       -> role claim becomes ROLE_ADMIN
       -> hasRole("ADMIN") passes
       <- 200 OK
```

## Stateless authentication

The server does not keep an HTTP session. Every protected request carries its
JWT. This is why the security configuration uses
`SessionCreationPolicy.STATELESS`.

## Refresh-token risks

- A stolen refresh token can create new access tokens.
- Refresh tokens must be random, securely stored, and rotated.
- The sample stores refresh tokens in memory for learning only.
- Production should hash refresh tokens, store them in a database, revoke them
  on logout/password change, and add rate limiting/replay detection.
- Do not put passwords or sensitive account data in a JWT.

## Files

All application code is deliberately kept in one Java file:

- `Day30Application.java`: security, JWT service, login, refresh, and endpoints.
- `pom.xml`: required Spring Security and JWT dependencies.
- `application.properties`: local secret configuration.
