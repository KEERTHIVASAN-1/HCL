package com.hostelhub.controller;

import com.hostelhub.dto.ApplicationCreateRequest;
import com.hostelhub.dto.ApplicationResponse;
import com.hostelhub.dto.ApplicationReviewRequest;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.AccommodationApplicationService;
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
@RequestMapping("/api/applications")
@Tag(name = "Accommodation applications", description = "Student applications and staff review")
@SecurityRequirement(name = "bearerAuth")
public class AccommodationApplicationController {

    private final AccommodationApplicationService applicationService;

    public AccommodationApplicationController(
            AccommodationApplicationService applicationService
    ) {
        this.applicationService = applicationService;
    }

    @GetMapping
    @Operation(summary = "List accommodation applications", description = "Results are scoped to the authenticated user where applicable.")
    public List<ApplicationResponse> getAll(@AuthenticationPrincipal AuthPrincipal principal) {
        return applicationService.getAll(principal.studentScopeOrNull());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an accommodation application")
    public ApplicationResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return applicationService.getById(id, principal.studentScopeOrNull());
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Submit an accommodation application", description = "Requires the STUDENT role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Application submitted"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "403", description = "The caller is not a student")
    })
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
    @Operation(summary = "Review an application", description = "Requires the ADMIN or WARDEN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application reviewed"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Application does not exist"),
            @ApiResponse(responseCode = "403", description = "The caller cannot review applications")
    })
    public ApplicationResponse review(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationReviewRequest request
    ) {
        return applicationService.review(id, request);
    }
}
