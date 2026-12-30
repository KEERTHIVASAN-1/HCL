package com.hclhostel.day39;
public class EmailSender implements NotificationSender {
    public NotificationChannel channel() { return NotificationChannel.EMAIL; }
    public void send(String recipient, String message) { /* email adapter would send here */ }
}
