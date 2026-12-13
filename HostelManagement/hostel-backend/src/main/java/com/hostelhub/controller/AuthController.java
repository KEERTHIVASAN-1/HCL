package com.hostelhub.controller;

import com.hostelhub.dto.AuthUserResponse;
import com.hostelhub.dto.ChangePasswordRequest;
import com.hostelhub.dto.CreateAccountRequest;
import com.hostelhub.dto.LoginRequest;
import com.hostelhub.dto.LoginResponse;
import com.hostelhub.entity.Account;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        String token = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7).trim()
                : null;
        authService.logout(token);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public AuthUserResponse currentUser(@AuthenticationPrincipal AuthPrincipal principal) {
        return authService.getCurrentUser(principal);
    }

    @GetMapping("/accounts")
    public java.util.List<AuthUserResponse> getAccounts() {
        return authService.getAccounts();
    }

    @PostMapping("/accounts")
    public ResponseEntity<AuthUserResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request
    ) {
        Account account = authService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(AuthUserResponse.from(account));
    }

    @PutMapping("/accounts/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(id, request.password());
        return ResponseEntity.noContent().build();
    }
}
