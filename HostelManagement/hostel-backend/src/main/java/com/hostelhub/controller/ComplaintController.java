package com.hostelhub.controller;

import com.hostelhub.dto.ComplaintCreateRequest;
import com.hostelhub.dto.ComplaintResponse;
import com.hostelhub.dto.ComplaintStatusRequest;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.ComplaintService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Complaints", description = "Student complaint submission and status management")
@SecurityRequirement(name = "bearerAuth")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    @Operation(summary = "List complaints", description = "Results are scoped to the authenticated user where applicable.")
    public List<ComplaintResponse> getAll(@AuthenticationPrincipal AuthPrincipal principal) {
        return complaintService.getAll(principal.studentScopeOrNull());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a complaint")
    public ComplaintResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return complaintService.getById(id, principal.studentScopeOrNull());
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Submit a complaint", description = "Requires the STUDENT role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Complaint submitted"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "403", description = "The caller is not a student")
    })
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
    @Operation(summary = "Update complaint status", description = "Requires the ADMIN or WARDEN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Complaint status updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Complaint does not exist"),
            @ApiResponse(responseCode = "403", description = "The caller cannot update complaint status")
    })
    public ComplaintResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintStatusRequest request
    ) {
        return complaintService.updateStatus(id, request.status());
    }
}
