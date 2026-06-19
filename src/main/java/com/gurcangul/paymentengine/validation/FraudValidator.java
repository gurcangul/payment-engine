package com.gurcangul.paymentengine.validation;

import com.gurcangul.paymentengine.domain.CustomerRepository;
import com.gurcangul.paymentengine.domain.Payment;
import org.springframework.stereotype.Component;

/**
 * 4. halka: Basit fraud (dolandırıcılık) kontrolü.
 * Risk skoru eşiği aşan müşterilerin işlemi reddedilir. Gerçek sistemde burası
 * bir skorlama servisi / kural motoru çağrısı olur.
 */
@Component
public class FraudValidator extends PaymentValidator {

    private static final int RISK_THRESHOLD = 80;

    private final CustomerRepository customers;

    public FraudValidator(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    protected ValidationResult check(Payment payment) {
        int riskScore = customers.findById(payment.getCustomerId())
                .map(c -> c.riskScore())
                .orElse(100);
        if (riskScore >= RISK_THRESHOLD) {
            return ValidationResult.fail("FRAUD_SUSPECTED",
                    "Yüksek risk skoru nedeniyle işlem reddedildi (skor: " + riskScore + ").");
        }
        return ValidationResult.ok();
    }
}
