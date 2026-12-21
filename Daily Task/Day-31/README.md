# Day 31 - Review AI-Generated Security Code

## Goal

Treat AI-generated authentication code as a draft. Check it for security flaws
before accepting it, even if it compiles and returns `200`.

## Deliberately flawed AI sample

```java
http
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/login").permitAll()
        .requestMatchers("/api/admin").hasRole("ADMIN")
        .anyRequest().permitAll())
    .csrf(csrf -> csrf.disable());
```

The code is simple but unsafe.

## Review findings

1. **Any request is public**
   - `anyRequest().permitAll()` exposes every endpoint not listed.
   - Fix: use `anyRequest().authenticated()`.

2. **No JWT resource-server configuration**
   - The application does not read or validate a bearer JWT.
   - Fix: configure `oauth2ResourceServer(...jwt(...))`.

3. **No signature or expiry validation**
   - A user could forge or reuse a token.
   - Fix: configure a `JwtDecoder` with the expected HMAC/RSA key and verify
     `exp`.

4. **No role claim conversion**
   - A JWT `role` claim may not become a Spring `ROLE_*` authority.
   - Fix: use a `JwtAuthenticationConverter`.

5. **Hard-coded secret**
   - A secret in source code can be copied into builds and repositories.
   - Fix: read a long random secret from environment/secret manager.

6. **No stateless session policy**
   - Server sessions may be created unnecessarily.
   - Fix: use `SessionCreationPolicy.STATELESS`.

7. **No refresh-token rotation**
   - A stolen refresh token can be reused indefinitely.
   - Fix: one-time use, rotation, revoke old token, and replay detection.

8. **No login protection**
   - Password guessing has no rate limit or lockout.
   - Fix: rate limiting, temporary lockout, monitoring, and alerting.

9. **No HTTPS requirement**
   - Bearer tokens can be exposed on an unencrypted network.
   - Fix: require TLS in production and use secure proxy configuration.

10. **No issuer/audience validation**
    - A token signed by the same key for another application could be accepted.
    - Fix: validate `iss` and `aud`, or use a trusted identity provider.

## Review exercise

For each finding, ask:

1. What attack does this allow?
2. Which security rule is missing?
3. What specific configuration change fixes it?
4. How can a test prove the fix?

Example test:

```text
GET /api/student with an ADMIN access token
Expected: 403 Forbidden

GET /api/admin with no token
Expected: 401 Unauthorized

GET /api/admin with an expired token
Expected: 401 Unauthorized

GET /api/public with no token
Expected: 200 OK
```

## Final review checklist

- [ ] Public endpoints are explicitly listed.
- [ ] Every other endpoint requires authentication.
- [ ] Role rules are tested for both allowed and denied users.
- [ ] JWT signature, expiry, issuer, and audience are validated.
- [ ] Secret keys come from secure configuration.
- [ ] Sessions are stateless.
- [ ] Refresh tokens rotate and old tokens are revoked.
- [ ] Login attempts are rate limited.
- [ ] HTTPS is required in production.
- [ ] Security logs and monitoring exist.

The complete corrected configuration is implemented in [Day-30](../Day-30).
