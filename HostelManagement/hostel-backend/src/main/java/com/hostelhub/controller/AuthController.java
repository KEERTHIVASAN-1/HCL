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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Authentication", description = "Login, logout, current-user, and account administration")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Log in",
            description = "Public endpoint. Returns a bearer token; use it in Swagger UI's Authorize dialog."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login succeeded"),
            @ApiResponse(responseCode = "400", description = "Email or password format is invalid"),
            @ApiResponse(responseCode = "401", description = "Credentials are incorrect")
    })
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    @Operation(summary = "Log out", description = "Invalidates the bearer token supplied in Authorization.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Logged out"),
            @ApiResponse(responseCode = "401", description = "Authentication is required")
    })
    @SecurityRequirement(name = "bearerAuth")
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
    @Operation(summary = "Get the authenticated account")
    @SecurityRequirement(name = "bearerAuth")
    public AuthUserResponse currentUser(@AuthenticationPrincipal AuthPrincipal principal) {
        return authService.getCurrentUser(principal);
    }

    @GetMapping("/accounts")
    @Operation(summary = "List accounts", description = "Requires the ADMIN role.")
    @SecurityRequirement(name = "bearerAuth")
    public java.util.List<AuthUserResponse> getAccounts() {
        return authService.getAccounts();
    }

    @PostMapping("/accounts")
    @Operation(summary = "Create an account", description = "Requires the ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "409", description = "Account conflicts with existing data")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<AuthUserResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request
    ) {
        Account account = authService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(AuthUserResponse.from(account));
    }

    @PutMapping("/accounts/{id}/password")
    @Operation(summary = "Change an account password", description = "Requires the ADMIN role.")
    @ApiResponse(responseCode = "204", description = "Password changed")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(id, request.password());
        return ResponseEntity.noContent().build();
    }
}
