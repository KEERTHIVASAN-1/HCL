# Day 23 - Spring Core and Spring Boot Fundamentals

This runnable Spring Boot lesson demonstrates IoC, constructor injection,
singleton and prototype scopes, bean lifecycle callbacks, Java configuration,
component annotations, auto-configuration, starters, and externalized settings.

## Run

```powershell
cd "D:\hcl\Daily Task\Day-23"
mvn clean test
mvn spring-boot:run
```

In another terminal, request `http://localhost:8080/api/lesson`.

Run with the development YAML profile:

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=development"
```

Or build and run with the production profile:

```powershell
mvn package
java -jar target\day23-spring-core-boot-1.0.0.jar --spring.profiles.active=production
```

## Concepts to inspect

- `@SpringBootApplication` enables component scanning and Boot
  auto-configuration. The web starter supplies Spring MVC and an embedded
  server without manually wiring either.
- `GreetingService` is a singleton `@Service` created and injected by Spring
  through its constructor. `TimeConfiguration` contributes a `Clock` with
  `@Bean`.
- `PrototypeProbe` uses prototype scope. `ObjectProvider` requests a new
  instance each time; the test verifies the identities differ.
- `@PostConstruct` and `@PreDestroy` show singleton bean lifecycle callbacks.
  Spring does not automatically invoke destruction callbacks for prototype
  beans.
- `application.properties` supplies defaults. Profile-specific YAML files
  override values and the server port for `development` and `production`.
- `LessonProperties` binds `lesson.*` settings to a typed record.

Compare annotation-driven beans (`@Service`, `@Component`) with explicit Java
configuration (`@Configuration`, `@Bean`). Try adding a second profile and
observe the bound properties.
