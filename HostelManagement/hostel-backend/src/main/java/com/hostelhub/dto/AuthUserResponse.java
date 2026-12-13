package com.hostelhub.dto;

import com.hostelhub.entity.Account;

public record AuthUserResponse(
        Long id,
        String email,
        String name,
        String role,
        Long studentId,
        String studentNumber
) {

    public static AuthUserResponse from(Account account) {
        Long studentId = account.getStudent() == null ? null : account.getStudent().getId();
        String studentNumber = account.getStudent() == null
                ? null
                : account.getStudent().getStudentNumber();
        return new AuthUserResponse(
                account.getId(),
                account.getEmail(),
                account.getDisplayName(),
                account.getRole().name(),
                studentId,
                studentNumber
        );
    }
}
