package com.hclhostel.assignment10;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class Assignment10Test {
    @Autowired NotificationService first;
    @Autowired NotificationService second;

    @Test
    void seasonalPolicyIsSubstitutable() {
        CheckoutService service = new CheckoutService(new SeasonalDiscount());
        assertEquals(0, new BigDecimal("90.00").compareTo(
            service.total(new BigDecimal("100.00"))));
    }

    @Test
    void factorySelectsSmsStrategy() {
        NotificationFactory factory = new NotificationFactory(
            List.of(new EmailSender(), new SmsProviderAdapter((p, t) -> {})));
        assertInstanceOf(SmsProviderAdapter.class,
            factory.senderFor(NotificationChannel.SMS));
    }

    @Test
    void adapterTranslatesProviderCall() {
        AtomicReference<String> phone = new AtomicReference<>();
        AtomicReference<String> text = new AtomicReference<>();
        SmsProviderAdapter adapter = new SmsProviderAdapter((p, t) -> {
            phone.set(p);
            text.set(t);
        });
        adapter.send("+919999999999", "Checkpoint");
        assertEquals("+919999999999", phone.get());
        assertEquals("Checkpoint", text.get());
    }

    @Test
    void builderRequiresFields() {
        assertThrows(IllegalStateException.class,
            () -> NotificationRequest.builder().recipient("user").build());
    }

    @Test
    void springSingletonIsShared() {
        assertSame(first, second);
    }
}
