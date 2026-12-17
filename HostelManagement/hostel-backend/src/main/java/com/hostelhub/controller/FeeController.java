package com.hostelhub.controller;

import com.hostelhub.dto.FeeCreateRequest;
import com.hostelhub.dto.FeeResponse;
import com.hostelhub.dto.PaymentCreateRequest;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.FeeService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/fees")
@Tag(name = "Fees", description = "Student fee records and payments")
@SecurityRequirement(name = "bearerAuth")
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    @GetMapping
    @Operation(summary = "List fees", description = "Results are scoped to the authenticated user where applicable.")
    public List<FeeResponse> getAll(@AuthenticationPrincipal AuthPrincipal principal) {
        return feeService.getAll(principal.studentScopeOrNull());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a fee record")
    public FeeResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return feeService.getById(id, principal.studentScopeOrNull());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a fee record", description = "Requires the ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Fee record created"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Student does not exist"),
            @ApiResponse(responseCode = "403", description = "The caller is not an administrator")
    })
    public ResponseEntity<FeeResponse> create(@Valid @RequestBody FeeCreateRequest request) {
        FeeResponse response = feeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PostMapping("/{id}/payments")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Record an offline fee payment", description = "Requires the ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment recorded"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Fee record does not exist"),
            @ApiResponse(responseCode = "403", description = "The caller is not an administrator")
    })
    public ResponseEntity<FeeResponse> recordPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentCreateRequest request
    ) {
        return ResponseEntity.status(201).body(feeService.recordOfflinePayment(id, request));
    }
}
