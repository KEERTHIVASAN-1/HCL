package com.hclhostel.day39;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class NotificationFactoryTest {
    @Test void selectsSmsStrategy() {
        NotificationFactory factory = new NotificationFactory(List.of(new EmailSender(), new SmsSender()));
        assertInstanceOf(SmsSender.class, factory.senderFor(NotificationChannel.SMS));
    }
    @Test void builderRequiresFields() {
        assertThrows(IllegalStateException.class,
            () -> NotificationRequest.builder().recipient("user").build());
    }
}
