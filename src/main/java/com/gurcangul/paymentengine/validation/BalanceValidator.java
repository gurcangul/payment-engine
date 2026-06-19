package com.gurcangul.paymentengine.validation;

import com.gurcangul.paymentengine.domain.Customer;
import com.gurcangul.paymentengine.domain.CustomerRepository;
import com.gurcangul.paymentengine.domain.Payment;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 2. halka: Müşterinin bakiyesi işlem tutarını karşılıyor mu?
 * (Müşteri bulunamazsa zincir burada kırılır.)
 */
@Component
public class BalanceValidator extends PaymentValidator {

    private final CustomerRepository customers;

    public BalanceValidator(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    protected ValidationResult check(Payment payment) {
        Optional<Customer> customer = customers.findById(payment.getCustomerId());
        if (customer.isEmpty()) {
            return ValidationResult.fail("CUSTOMER_NOT_FOUND",
                    "Müşteri bulunamadı: " + payment.getCustomerId());
        }
        if (customer.get().balance().compareTo(payment.getAmount()) < 0) {
            return ValidationResult.fail("INSUFFICIENT_BALANCE", "Yetersiz bakiye.");
        }
        return ValidationResult.ok();
    }
}
