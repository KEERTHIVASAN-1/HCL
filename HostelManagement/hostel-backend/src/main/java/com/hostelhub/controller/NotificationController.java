package com.hostelhub.controller;

import com.hostelhub.dto.NotificationResponse;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.NotificationService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> getAll(
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return notificationService.getForAccount(principal.accountId());
    }

    @PutMapping("/{id}/read")
    public NotificationResponse markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return notificationService.markRead(principal.accountId(), id);
    }
}
