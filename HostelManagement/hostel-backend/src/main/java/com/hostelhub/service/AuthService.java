package com.hostelhub.service;

import com.hostelhub.dto.AuthUserResponse;
import com.hostelhub.dto.CreateAccountRequest;
import com.hostelhub.dto.LoginRequest;
import com.hostelhub.dto.LoginResponse;
import com.hostelhub.entity.Account;
import com.hostelhub.entity.AccountRole;
import com.hostelhub.entity.AuthSession;
import com.hostelhub.entity.Student;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.exception.InvalidCredentialsException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.AccountRepository;
import com.hostelhub.repository.AuthSessionRepository;
import com.hostelhub.repository.StudentRepository;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.security.BearerTokenAuthenticationFilter;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private static final Duration SESSION_LIFETIME = Duration.ofHours(8);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AccountRepository accountRepository,
            AuthSessionRepository authSessionRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.accountRepository = accountRepository;
        this.authSessionRepository = authSessionRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        Account account = accountRepository.findByEmailIgnoreCase(request.email())
                .filter(candidate -> passwordEncoder.matches(
                        request.password(),
                        candidate.getPasswordHash()
                ))
                .orElseThrow(InvalidCredentialsException::new);

        Instant now = Instant.now();
        authSessionRepository.deleteByExpiresAtBefore(now);
        String token = newOpaqueToken();
        authSessionRepository.save(new AuthSession(
                BearerTokenAuthenticationFilter.hash(token),
                account,
                now,
                now.plus(SESSION_LIFETIME)
        ));
        return new LoginResponse(token, AuthUserResponse.from(account));
    }

    public void logout(String token) {
        if (token != null && !token.isBlank()) {
            authSessionRepository.deleteByTokenHash(BearerTokenAuthenticationFilter.hash(token));
        }
    }

    public Account createAccount(CreateAccountRequest request) {
        String email = request.email().trim().toLowerCase();
        if (accountRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with that email already exists.");
        }

        Student student = null;
        if (request.role() == AccountRole.STUDENT) {
            if (request.studentId() == null) {
                throw new BusinessRuleViolationException(
                        "A student account must be linked to a student record."
                );
            }
            student = studentRepository.findById(request.studentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Student with ID " + request.studentId() + " was not found."
                    ));
            if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, student.getId())) {
                throw new BusinessRuleViolationException(
                        "A student account email cannot belong to another student record."
                );
            }
        } else if (request.studentId() != null) {
            throw new BusinessRuleViolationException(
                    "Only student accounts can be linked to a student record."
            );
        }

        Account account = new Account(
                email,
                request.displayName().trim(),
                passwordEncoder.encode(request.password()),
                request.role()
        );
        account.setStudent(student);
        return accountRepository.save(account);
    }

    public void changePassword(Long accountId, String password) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account with ID " + accountId + " was not found."
                ));
        account.setPasswordHash(passwordEncoder.encode(password));
        accountRepository.save(account);
        authSessionRepository.deleteByAccount_Id(accountId);
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getCurrentUser(AuthPrincipal principal) {
        Account account = accountRepository.findById(principal.accountId())
                .orElseThrow(() -> new ResourceNotFoundException("The account was not found."));
        return AuthUserResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<AuthUserResponse> getAccounts() {
        return accountRepository.findAll().stream()
                .map(AuthUserResponse::from)
                .toList();
    }

    private String newOpaqueToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }
}
