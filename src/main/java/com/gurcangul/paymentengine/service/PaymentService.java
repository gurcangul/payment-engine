package com.gurcangul.paymentengine.service;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.validation.PaymentValidator;
import com.gurcangul.paymentengine.validation.ValidationResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * İki pattern'ı birbirine bağlayan uygulama servisi:
 * <ul>
 *   <li><b>Chain of Responsibility</b> ile ödeme doğrulanır.</li>
 *   <li><b>State</b> makinesi ile ödemenin yaşam döngüsü ilerletilir.</li>
 * </ul>
 */
@Service
public class PaymentService {

    private final PaymentValidator validationChain;
    private final Map<String, Payment> store = new ConcurrentHashMap<>();

    public PaymentService(PaymentValidator validationChain) {
        this.validationChain = validationChain;
    }

    /**
     * Ödemeyi oluşturur, doğrulama hattından geçirir ve sonuca göre
     * AUTHORIZED ya da FAILED durumuna taşır.
     */
    public Payment createAndAuthorize(String customerId, BigDecimal amount) {
        Payment payment = new Payment(customerId, amount);

        ValidationResult result = validationChain.validate(payment);
        if (!result.passed()) {
            payment.fail(result.message()); // PENDING -> FAILED
            store.put(payment.getId(), payment);
            throw new PaymentValidationException(result);
        }

        payment.authorize(); // PENDING -> AUTHORIZED
        store.put(payment.getId(), payment);
        return payment;
    }

    public Payment capture(String id) {
        Payment payment = require(id);
        payment.capture(); // AUTHORIZED -> CAPTURED
        return payment;
    }

    public Payment settle(String id) {
        Payment payment = require(id);
        payment.settle(); // CAPTURED -> SETTLED
        return payment;
    }

    public Payment refund(String id) {
        Payment payment = require(id);
        payment.refund(); // CAPTURED/SETTLED -> REFUNDED
        return payment;
    }

    public Payment get(String id) {
        return require(id);
    }

    public Collection<Payment> list() {
        return store.values();
    }

    private Payment require(String id) {
        Payment payment = store.get(id);
        if (payment == null) {
            throw new PaymentNotFoundException(id);
        }
        return payment;
    }
}
