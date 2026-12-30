# Assignment 10: Small SOLID and Pattern Task

## Task

Use one small Spring Boot project to demonstrate:

- SOLID: SRP, OCP, LSP, ISP, DIP;
- patterns: Repository, Factory, Singleton, Adapter, Strategy, Builder.

## What to do

1. Run `mvn test`.
2. Read `Assignment10Application.java`.
3. Add one new discount policy and inject it into `CheckoutService` without
   changing `CheckoutService`.
4. Add one new notification sender and have `NotificationFactory` select it.
5. Explain where each SOLID principle appears.
6. Explain why each pattern is useful in this example.

## Included example

- `CheckoutService` depends on `DiscountPolicy` (DIP).
- `RegularDiscount` and `SeasonalDiscount` are substitutable (LSP/OCP).
- `TaskReader` and `TaskWriter` separate client needs (ISP).
- `TaskRepository` and `InMemoryTaskRepository` show Repository.
- `NotificationFactory` selects a strategy by channel.
- Spring's default singleton scope is used for stateless `NotificationService`.
- `SmsProviderAdapter` translates a provider API to `NotificationSender`.
- `EmailSender`/`SmsProviderAdapter` are strategies.
- `NotificationRequest.Builder` validates required fields.

## Run

```powershell
cd "D:\hcl\Assignment\Assignment-10"
mvn test
mvn spring-boot:run
```
