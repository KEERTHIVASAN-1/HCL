# Day 39 - Key Design Patterns with Spring Examples

## Objective

Know when to use these patterns:

- Repository;
- Factory;
- Singleton;
- Adapter;
- Strategy;
- Builder.

A pattern is useful only when it solves a real variation or boundary. Avoid
adding a pattern because the name sounds sophisticated.

## Repository

Use Repository to isolate persistence and provide a collection-like domain
API.

```java
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(TaskStatus status);
}
```

`TaskService` depends on `TaskRepository`, not `EntityManager` or SQL. The
repository pattern centralizes query behavior and makes service tests easier
with a mock/fake.

Use when: persistence details should be hidden behind domain-oriented
operations.

Avoid when: a simple `JpaRepository` is already the only abstraction and
adding a duplicate interface creates no value.

## Factory

Use Factory to create objects whose construction depends on a runtime choice
or complex rules.

```java
@Component
public class NotificationFactory {

    private final Map<NotificationChannel, NotificationSender> senders;

    public NotificationFactory(List<NotificationSender> senders) {
        this.senders = senders.stream()
            .collect(toMap(NotificationSender::channel, identity()));
    }

    public NotificationSender senderFor(NotificationChannel channel) {
        return Optional.ofNullable(senders.get(channel))
            .orElseThrow(() -> new IllegalArgumentException("Unsupported channel"));
    }
}
```

Use when: creation has rules, configuration, or a runtime type selection.

Avoid when: constructor injection and `new` are already clear.

## Singleton

Use Singleton for one shared instance with no per-request state.

Spring's default bean scope is singleton:

```java
@Service
public class TaskService {
    // Spring creates one shared bean instance by default.
}
```

Spring singleton is a container-managed singleton, not the Java
`static INSTANCE` pattern. It is appropriate for stateless services,
repositories, and configuration objects.

Use when: one stateless shared service is appropriate.

Avoid when: the object contains mutable user/request state. In that case use
request/session scope or pass state explicitly.

## Adapter

Use Adapter to translate one interface into another.

```java
@Component
public class StripePaymentAdapter implements PaymentGateway {

    private final StripeClient stripe;

    public StripePaymentAdapter(StripeClient stripe) {
        this.stripe = stripe;
    }

    @Override
    public void charge(BigDecimal amount) {
        stripe.createCharge(amount.movePointRight(2).intValue());
    }
}
```

The application speaks `PaymentGateway`; the adapter translates to Stripe's
SDK. This keeps vendor-specific types and exceptions out of business
services.

Use when: integrating a third-party API or legacy system behind a project
interface.

Avoid when: the third-party API already matches the application's contract.

## Strategy

Use Strategy when behavior changes by a selected algorithm/policy.

```java
public interface ShippingCalculator {
    BigDecimal calculate(Order order);
}

@Component
public class StandardShipping implements ShippingCalculator {
    public BigDecimal calculate(Order order) {
        return new BigDecimal("5.00");
    }
}

@Component
public class ExpressShipping implements ShippingCalculator {
    public BigDecimal calculate(Order order) {
        return new BigDecimal("15.00");
    }
}
```

Inject a selected `ShippingCalculator` or use a resolver/factory. Strategy
replaces a large `if/switch` where each branch is a different algorithm.

Use when: algorithms vary and should be independently tested/replaced.

Avoid when: there are only two trivial branches that are unlikely to grow.

## Builder

Use Builder for complex object construction with many optional fields or
validation rules.

```java
Task task = Task.builder()
    .title("Prepare checkpoint")
    .description("Complete REST API exercise")
    .status(TaskStatus.OPEN)
    .build();
```

Use when: constructors have many parameters, optional fields, or invariant
checks that are hard to express clearly.

Avoid when: a record/constructor with a few required fields is clearer.
Lombok builders can hide validation; prefer explicit validation or a
domain factory when invariants are important.

## Pattern selection checklist

1. Is the problem persistence isolation? Use Repository.
2. Is object creation complex or runtime-selected? Use Factory.
3. Is one stateless shared instance appropriate? Use Spring Singleton.
4. Must the application speak a different third-party interface? Use Adapter.
5. Does an algorithm/policy vary independently? Use Strategy.
6. Is construction complex with optional fields/invariants? Use Builder.

## Exercise

Create a small notification module:

- `NotificationSender` is the application interface;
- `EmailSender` and `SmsSender` are strategies;
- `NotificationFactory` selects the sender;
- `TwilioSmsAdapter` adapts a third-party SMS client;
- `NotificationRepository` persists delivery attempts;
- `NotificationRequest` uses a builder for optional metadata.

Write tests for selection, adapter translation, and strategy behavior.
