package com.gurcangul.paymentengine.validation;

import com.gurcangul.paymentengine.domain.Payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 1. halka: İşlem tutarı, işlem başına limiti aşıyor mu?
 * Müşteri verisine ihtiyaç duymadığı için zincirin başına konur (ucuz kontrol önce).
 */
@Component
public class LimitValidator extends PaymentValidator {

    private final BigDecimal perTransactionLimit;

    public LimitValidator(@Value("${payment.per-transaction-limit}") BigDecimal perTransactionLimit) {
        this.perTransactionLimit = perTransactionLimit;
    }

    @Override
    protected ValidationResult check(Payment payment) {
        if (payment.getAmount().compareTo(perTransactionLimit) > 0) {
            return ValidationResult.fail(
                    "LIMIT_EXCEEDED",
                    "İşlem tutarı, işlem başına limiti (" + perTransactionLimit + ") aşıyor.");
        }
        return ValidationResult.ok();
    }
}
