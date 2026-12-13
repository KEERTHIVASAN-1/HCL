package com.hostelhub.controller;

import com.hostelhub.dto.FeeCreateRequest;
import com.hostelhub.dto.FeeResponse;
import com.hostelhub.dto.PaymentCreateRequest;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.FeeService;
import jakarta.validation.Valid;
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
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    @GetMapping
    public List<FeeResponse> getAll(@AuthenticationPrincipal AuthPrincipal principal) {
        return feeService.getAll(principal.studentScopeOrNull());
    }

    @GetMapping("/{id}")
    public FeeResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return feeService.getById(id, principal.studentScopeOrNull());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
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
    public ResponseEntity<FeeResponse> recordPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentCreateRequest request
    ) {
        return ResponseEntity.status(201).body(feeService.recordOfflinePayment(id, request));
    }
}
