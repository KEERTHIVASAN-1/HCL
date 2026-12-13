package com.hostelhub.dto;

import com.hostelhub.entity.FeeStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record FeeResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentNumber,
        String title,
        BigDecimal amount,
        BigDecimal paidAmount,
        BigDecimal balance,
        LocalDate dueDate,
        FeeStatus status,
        Instant createdAt,
        List<FeePaymentResponse> payments
) {
}
