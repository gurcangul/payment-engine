package com.gurcangul.paymentengine.validation;

import com.gurcangul.paymentengine.domain.CustomerRepository;
import com.gurcangul.paymentengine.domain.Payment;
import org.springframework.stereotype.Component;

/**
 * 3. halka: Müşterinin KYC (Know Your Customer) doğrulaması tamamlanmış mı?
 * Yasal uyum gereği doğrulanmamış müşteri işlem yapamaz.
 */
@Component
public class KycValidator extends PaymentValidator {

    private final CustomerRepository customers;

    public KycValidator(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    protected ValidationResult check(Payment payment) {
        boolean verified = customers.findById(payment.getCustomerId())
                .map(c -> c.kycVerified())
                .orElse(false);
        if (!verified) {
            return ValidationResult.fail("KYC_REQUIRED",
                    "Müşterinin KYC doğrulaması tamamlanmamış.");
        }
        return ValidationResult.ok();
    }
}
