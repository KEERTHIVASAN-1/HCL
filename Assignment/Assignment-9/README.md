# Assignment 9: Small Logging and Actuator Task

## Task

Create one small Spring Boot endpoint that:

1. uses SLF4J/Logback;
2. adds an MDC trace ID to each request;
3. logs safe fields only;
4. exposes `/actuator/health` and `/actuator/metrics`;
5. protects metrics with HTTP Basic in the included security configuration.

## What to do

- Run `mvn test`.
- Run `mvn spring-boot:run`.
- Call `POST /tasks?title=Checkpoint` with `X-Trace-ID: demo-1`.
- Call `POST /tasks?title=` and observe the WARN log.
- Open `/actuator/health`.
- Inspect console/file logs.
- Confirm that no password, token, cookie, authorization header, PII, or
  secret appears in the output.

## Safe logging

Log only:

- trace ID;
- operation name;
- title length;
- task ID;
- reason category such as `blank-title`.

Do not log full request bodies, passwords, JWTs, cookies, authorization
headers, PII, or secrets.

## Production metrics

In your submission note, name:

- request error rate and latency (`p95`/`p99`);
- JVM heap and GC;
- database pool usage;
- CPU/container memory;
- service availability.

Give each metric a threshold, alert owner, and runbook action.

## Run

```powershell
cd "D:\hcl\Assignment\Assignment-9"
mvn test
mvn spring-boot:run
```
