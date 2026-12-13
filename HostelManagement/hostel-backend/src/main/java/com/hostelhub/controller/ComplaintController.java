package com.hostelhub.controller;

import com.hostelhub.dto.ComplaintCreateRequest;
import com.hostelhub.dto.ComplaintResponse;
import com.hostelhub.dto.ComplaintStatusRequest;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.ComplaintService;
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
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    public List<ComplaintResponse> getAll(@AuthenticationPrincipal AuthPrincipal principal) {
        return complaintService.getAll(principal.studentScopeOrNull());
    }

    @GetMapping("/{id}")
    public ComplaintResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return complaintService.getById(id, principal.studentScopeOrNull());
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ComplaintResponse> create(
            @Valid @RequestBody ComplaintCreateRequest request,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        ComplaintResponse response = complaintService.create(principal.studentId(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'WARDEN')")
    public ComplaintResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintStatusRequest request
    ) {
        return complaintService.updateStatus(id, request.status());
    }
}
