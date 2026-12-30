package com.hclhostel.day39;
import java.util.*;
public class NotificationFactory {
    private final Map<NotificationChannel, NotificationSender> senders;
    public NotificationFactory(List<NotificationSender> senders) {
        Map<NotificationChannel, NotificationSender> map = new EnumMap<>(NotificationChannel.class);
        senders.forEach(sender -> map.put(sender.channel(), sender));
        this.senders = Map.copyOf(map);
    }
    public NotificationSender senderFor(NotificationChannel channel) {
        return Optional.ofNullable(senders.get(channel))
            .orElseThrow(() -> new IllegalArgumentException("Unsupported channel"));
    }
}
