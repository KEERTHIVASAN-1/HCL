package com.hclhostel.assignment10;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@SpringBootApplication
public class Assignment10Application {
    public static void main(String[] args) {
        SpringApplication.run(Assignment10Application.class, args);
    }
}

interface DiscountPolicy {
    BigDecimal apply(BigDecimal amount);
}

@Component @Primary
class RegularDiscount implements DiscountPolicy {
    public BigDecimal apply(BigDecimal amount) { return amount; }
}

@Component
class SeasonalDiscount implements DiscountPolicy {
    public BigDecimal apply(BigDecimal amount) {
        return amount.multiply(new BigDecimal("0.90"));
    }
}

@Service
class CheckoutService {
    private final DiscountPolicy policy;
    CheckoutService(DiscountPolicy policy) { this.policy = policy; }
    BigDecimal total(BigDecimal amount) { return policy.apply(amount); }
}

record Task(Long id, String title) {}

interface TaskReader {
    Optional<Task> findById(Long id);
    List<Task> findAll();
}

interface TaskWriter {
    Task save(Task task);
    void deleteById(Long id);
}

interface TaskRepository extends TaskReader, TaskWriter {}

@Repository
class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> data = new HashMap<>();
    private long nextId = 1;

    public Optional<Task> findById(Long id) { return Optional.ofNullable(data.get(id)); }
    public List<Task> findAll() { return List.copyOf(data.values()); }
    public Task save(Task task) {
        Task saved = new Task(nextId++, task.title());
        data.put(saved.id(), saved);
        return saved;
    }
    public void deleteById(Long id) { data.remove(id); }
}

enum NotificationChannel { EMAIL, SMS }

interface NotificationSender {
    NotificationChannel channel();
    void send(String recipient, String message);
}

@Component
class EmailSender implements NotificationSender {
    public NotificationChannel channel() { return NotificationChannel.EMAIL; }
    public void send(String recipient, String message) {}
}

interface SmsProvider {
    void sendSms(String phone, String text);
}

@Component
class SmsProviderAdapter implements NotificationSender {
    private final SmsProvider provider;
    SmsProviderAdapter(SmsProvider provider) { this.provider = provider; }
    public NotificationChannel channel() { return NotificationChannel.SMS; }
    public void send(String recipient, String message) {
        provider.sendSms(recipient, message);
    }
}

@Component
class SmsProviderStub implements SmsProvider {
    public void sendSms(String phone, String text) {}
}

@Component
class NotificationFactory {
    private final Map<NotificationChannel, NotificationSender> senders;
    NotificationFactory(List<NotificationSender> list) {
        Map<NotificationChannel, NotificationSender> map =
            new EnumMap<>(NotificationChannel.class);
        list.forEach(sender -> map.put(sender.channel(), sender));
        this.senders = Map.copyOf(map);
    }
    NotificationSender senderFor(NotificationChannel channel) {
        return Optional.ofNullable(senders.get(channel))
            .orElseThrow(() -> new IllegalArgumentException("Unsupported channel"));
    }
}

@Service
class NotificationService {
    // Spring's default singleton scope is appropriate because this service is stateless.
    String status() { return "ready"; }
}

record NotificationRequest(String recipient, String message,
                           NotificationChannel channel) {
    static Builder builder() { return new Builder(); }

    static class Builder {
        private String recipient;
        private String message;
        private NotificationChannel channel;
        Builder recipient(String value) { recipient = value; return this; }
        Builder message(String value) { message = value; return this; }
        Builder channel(NotificationChannel value) { channel = value; return this; }
        NotificationRequest build() {
            if (recipient == null || recipient.isBlank()
                || message == null || message.isBlank() || channel == null) {
                throw new IllegalStateException("required fields missing");
            }
            return new NotificationRequest(recipient, message, channel);
        }
    }
}
