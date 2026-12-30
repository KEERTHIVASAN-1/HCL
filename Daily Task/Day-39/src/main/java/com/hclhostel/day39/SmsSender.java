package com.hclhostel.day39;
public class SmsSender implements NotificationSender {
    public NotificationChannel channel() { return NotificationChannel.SMS; }
    public void send(String recipient, String message) { /* SMS adapter would send here */ }
}
