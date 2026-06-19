package com.gurcangul.paymentengine.web.dto;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.domain.PaymentStatus;

import java.math.BigDecimal;
import java.util.List;

public record PaymentResponse(
        String id,
        String customerId,
        BigDecimal amount,
        PaymentStatus status,
        List<PaymentStatus> history,
        String failureReason
) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getCustomerId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getHistory(),
                payment.getFailureReason()
        );
    }
}
