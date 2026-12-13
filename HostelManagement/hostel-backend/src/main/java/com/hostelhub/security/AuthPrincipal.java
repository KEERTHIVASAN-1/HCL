package com.hostelhub.security;

import com.hostelhub.entity.Account;
import com.hostelhub.exception.ResourceNotFoundException;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public record AuthPrincipal(
        Long accountId,
        String email,
        String displayName,
        String role,
        Long studentId,
        String studentNumber
) {

    public static AuthPrincipal from(Account account) {
        Long studentId = account.getStudent() == null ? null : account.getStudent().getId();
        String studentNumber = account.getStudent() == null
                ? null
                : account.getStudent().getStudentNumber();
        return new AuthPrincipal(
                account.getId(),
                account.getEmail(),
                account.getDisplayName(),
                account.getRole().name(),
                studentId,
                studentNumber
        );
    }

    public Collection<? extends GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    public Long studentScopeOrNull() {
        if (!"STUDENT".equals(role)) {
            return null;
        }
        if (studentId == null) {
            throw new ResourceNotFoundException("Student profile was not found.");
        }
        return studentId;
    }
}
