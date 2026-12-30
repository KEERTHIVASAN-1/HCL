# Day 38 - SOLID Principles with Java/Spring Examples

## Objective

Apply SOLID to a Spring application:

- **S**ingle Responsibility;
- **O**pen/Closed;
- **L**iskov Substitution;
- **I**nterface Segregation;
- **D**ependency Inversion.

SOLID is a design guide, not a rule to create an interface or class for every
line of code. Prefer a clear boundary when behavior varies or dependencies
must be substituted.

## Single Responsibility

A class should have one reason to change.

```java
@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(CreateTaskRequest request) {
        return repository.save(new Task(request.title()));
    }
}
```

`TaskService` owns task business operations. `TaskController` owns HTTP
mapping, while `TaskRepository` owns persistence. Do not put JWT parsing,
email delivery, and database SQL in one controller.

## Open/Closed

Open for extension, closed for modification.

```java
public interface DiscountPolicy {
    BigDecimal apply(BigDecimal amount);
}

@Component
public class RegularDiscount implements DiscountPolicy {
    public BigDecimal apply(BigDecimal amount) {
        return amount;
    }
}

@Component
public class SeasonalDiscount implements DiscountPolicy {
    public BigDecimal apply(BigDecimal amount) {
        return amount.multiply(new BigDecimal("0.90"));
    }
}
```

Inject `DiscountPolicy` and add a new policy implementation without changing
the service's core logic. Avoid a growing `if/switch` over policy names.

## Liskov Substitution

A subtype must be usable anywhere its base type is expected without
breaking the base contract.

```java
public interface NotificationSender {
    void send(String recipient, String message);
}
```

`EmailSender` and `SmsSender` can replace `NotificationSender` only if both
honor the contract: recipient is valid, message is delivered or an exception
is thrown, and no implementation silently does nothing.

Do not create a subtype that throws `UnsupportedOperationException` for a
method inherited from the base contract. Prefer a narrower interface when
some implementations cannot support a method.

## Interface Segregation

Clients should not depend on methods they do not use.

```java
public interface TaskReader {
    Optional<Task> findById(Long id);
    List<Task> findAll();
}

public interface TaskWriter {
    Task save(Task task);
    void deleteById(Long id);
}
```

A reporting service can depend on `TaskReader`; a command service can depend
on `TaskWriter`. A single large `TaskRepository` interface is acceptable
when every client uses most methods, but a fat interface creates unnecessary
coupling.

## Dependency Inversion

High-level policy should depend on abstractions, not low-level details.

```java
@Service
public class OrderService {
    private final PaymentGateway paymentGateway;

    public OrderService(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    public void pay(Order order) {
        paymentGateway.charge(order.total());
    }
}

public interface PaymentGateway {
    void charge(BigDecimal amount);
}
```

The service depends on `PaymentGateway`, while a Stripe/Azure/Mock adapter
implements it. Spring injects the selected implementation. The service does
not import Stripe SDK classes.

## Review checklist

1. Does each class have one clear responsibility?
2. Can behavior be added with a new implementation instead of editing a
   central `if`/`switch`?
3. Does every implementation satisfy the interface contract?
4. Does any client depend on methods it never uses?
5. Does a high-level service depend on an abstraction rather than a
   framework/SDK implementation?
