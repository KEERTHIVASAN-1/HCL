package com.hclhostel.day39;
public interface NotificationSender {
    NotificationChannel channel();
    void send(String recipient, String message);
}
