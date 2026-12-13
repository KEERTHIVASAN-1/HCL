package com.hostelhub.controller;

import com.hostelhub.dto.ApplicationCreateRequest;
import com.hostelhub.dto.ApplicationResponse;
import com.hostelhub.dto.ApplicationReviewRequest;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.AccommodationApplicationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/applications")
public class AccommodationApplicationController {

    private final AccommodationApplicationService applicationService;

    public AccommodationApplicationController(
            AccommodationApplicationService applicationService
    ) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public List<ApplicationResponse> getAll(@AuthenticationPrincipal AuthPrincipal principal) {
        return applicationService.getAll(principal.studentScopeOrNull());
    }

    @GetMapping("/{id}")
    public ApplicationResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return applicationService.getById(id, principal.studentScopeOrNull());
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApplicationResponse> create(
            @Valid @RequestBody ApplicationCreateRequest request,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        ApplicationResponse response =
                applicationService.create(principal.studentId(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'WARDEN')")
    public ApplicationResponse review(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationReviewRequest request
    ) {
        return applicationService.review(id, request);
    }
}
