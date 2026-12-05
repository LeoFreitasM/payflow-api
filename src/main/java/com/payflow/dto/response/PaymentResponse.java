package com.payflow.dto.response;

import com.payflow.entity.Payment;
import com.payflow.enums.PaymentMethod;
import com.payflow.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id, BigDecimal amount, String currency, String description,
        PaymentMethod method, PaymentStatus status, String providerPaymentId,
        String pixCode, String reference, LocalDateTime createdAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getAmount(), payment.getCurrency(),
                payment.getDescription(), payment.getMethod(), payment.getStatus(),
                payment.getProviderPaymentId(), payment.getPixCode(),
                payment.getReference(), payment.getCreatedAt());
    }
}
