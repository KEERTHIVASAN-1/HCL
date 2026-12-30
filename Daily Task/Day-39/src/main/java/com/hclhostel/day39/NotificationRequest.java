package com.hclhostel.day39;
public record NotificationRequest(String recipient, String message, NotificationChannel channel) {
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String recipient, message;
        private NotificationChannel channel;
        public Builder recipient(String value) { recipient = value; return this; }
        public Builder message(String value) { message = value; return this; }
        public Builder channel(NotificationChannel value) { channel = value; return this; }
        public NotificationRequest build() {
            if (recipient == null || message == null || channel == null)
                throw new IllegalStateException("recipient, message and channel are required");
            return new NotificationRequest(recipient, message, channel);
        }
    }
}
