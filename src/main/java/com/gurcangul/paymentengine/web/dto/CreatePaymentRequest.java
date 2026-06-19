package com.gurcangul.paymentengine.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreatePaymentRequest(

        @NotBlank(message = "customerId zorunludur")
        String customerId,

        @NotNull(message = "amount zorunludur")
        @Positive(message = "amount pozitif olmalıdır")
        BigDecimal amount
) {
}
