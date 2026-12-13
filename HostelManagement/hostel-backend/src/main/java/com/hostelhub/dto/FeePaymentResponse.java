package com.hostelhub.dto;

import com.hostelhub.entity.FeePayment;
import com.hostelhub.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.Instant;

public record FeePaymentResponse(
        Long id,
        BigDecimal amount,
        PaymentMethod method,
        String reference,
        Instant paidAt
) {

    public static FeePaymentResponse from(FeePayment payment) {
        return new FeePaymentResponse(
                payment.getId(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getReference(),
                payment.getPaidAt()
        );
    }
}
