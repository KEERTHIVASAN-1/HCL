package com.hostelhub.dto;

import com.hostelhub.entity.NotificationRecord;
import java.time.Instant;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        Instant createdAt,
        Instant readAt
) {

    public static NotificationResponse from(NotificationRecord notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}
