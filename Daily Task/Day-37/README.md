# Day 37 - Structured Logging and Monitoring Awareness

## Objectives

Understand:

- SLF4J as the logging API and Logback as the runtime implementation;
- log levels and when to use each;
- console/file appenders and rolling policies;
- safe logging content;
- Spring Boot Actuator health endpoints and production metrics.

## SLF4J + Logback

Use SLF4J through a logger:

```java
private static final Logger log = LoggerFactory.getLogger(TaskService.class);

public Task create(CreateTaskRequest request) {
    log.info("Creating task titleLength={}", request.title().length());
    Task saved = repository.save(new Task(request.title(), request.description()));
    log.info("Task created taskId={}", saved.getId());
    return saved;
}
```

Use parameterized placeholders, not string concatenation. The logger may
avoid formatting a message when the level is disabled.

## Log levels

- `TRACE`: very detailed diagnostic flow; usually disabled in production;
- `DEBUG`: developer diagnostics and state useful during investigation;
- `INFO`: expected application lifecycle/business milestones;
- `WARN`: unexpected or degraded condition that does not stop the request;
- `ERROR`: request/system failure requiring investigation or recovery.

Avoid logging an `INFO` line for every loop iteration or database row.

## Appenders and rolling

In `logback-spring.xml`, a console appender is useful for containers because
platform logging captures stdout. A file appender with rolling policies is
useful for local or VM deployments.

```xml
<appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
    <encoder>
        <pattern>%d{ISO8601} %-5level [%thread] %logger{36} traceId=%X{traceId} - %msg%n</pattern>
    </encoder>
</appender>

<root level="INFO">
    <appender-ref ref="CONSOLE"/>
</root>
```

Use environment-specific levels. Keep development `DEBUG` focused, but
production should usually use `INFO` for application packages and `WARN`
for noisy third-party libraries.

## What to log

- request correlation/trace ID;
- operation and result status;
- entity ID when it is not sensitive;
- duration for slow operations;
- dependency failure type and retry outcome;
- validation failure category and field name;
- safe business event: `"Task created"` or `"Payment failed"`.

## What NOT to log

Never log:

- passwords, tokens, API keys, signing secrets, cookies, or authorization headers;
- full payment card details or bank information;
- national ID, passport, phone, address, or other PII unless explicitly authorized;
- raw request/response bodies containing secrets or personal data;
- stack traces containing sensitive request values;
- database connection strings with credentials.

Redact or mask values. Use an allowlist of safe fields instead of logging
whole objects. If a secret appears in a log, rotate/revoke it and remove the
log data according to the organization's retention policy.

## Spring Boot Actuator

Add `spring-boot-starter-actuator`. Expose only required endpoints:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
  endpoint:
    health:
      show-details: when-authorized
```

Common endpoints:

- `/actuator/health`: application and dependency health;
- `/actuator/info`: build/application metadata;
- `/actuator/metrics`: available metric names;
- `/actuator/prometheus`: Prometheus-compatible metrics when the registry is present.

Health endpoints must not expose secrets or detailed dependency errors to
anonymous callers. Protect management endpoints separately from public APIs.

## Production metrics

Monitor:

- request rate, error rate, and latency percentiles (`p95`, `p99`);
- JVM heap/non-heap usage and garbage collection;
- thread count and thread-pool saturation;
- database connection-pool usage and acquisition time;
- CPU and container memory usage;
- service availability and health-check failures;
- business throughput and failed business operations.

An alert should have a threshold, duration, owner, and runbook. Do not alert
on every transient spike. Track error budget or SLOs when the service has a
defined reliability target.

## Exercise

1. Add a Logback console appender and a rolling file appender.
2. Add safe INFO/WARN/ERROR logs to one service.
3. Add a custom MDC trace ID to a request filter.
4. Confirm that a password/token never appears in logs.
5. Add Actuator and expose health, info, and metrics.
6. Identify five production metrics and one alert for each.
