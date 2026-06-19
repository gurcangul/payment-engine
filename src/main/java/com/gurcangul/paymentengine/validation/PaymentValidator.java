package com.gurcangul.paymentengine.validation;

import com.gurcangul.paymentengine.domain.Payment;

/**
 * Chain of Responsibility'nin <b>handler</b> tabanı.
 * <p>
 * Her doğrulayıcı yalnızca kendi kontrolünü ({@link #check}) bilir. Zincirin
 * nasıl kurulduğunu ({@code setNext}) ve akışın nasıl ilerlediğini ({@code validate})
 * bu taban sınıf yönetir: bir adım başarısız olursa zincir orada kırılır, aksi
 * halde istek bir sonraki halkaya iletilir.
 */
public abstract class PaymentValidator {

    private PaymentValidator next;

    /** Zinciri kurar; bir sonraki halkayı döndürür ki çağrılar zincirlenebilsin. */
    public PaymentValidator setNext(PaymentValidator next) {
        this.next = next;
        return next;
    }

    /** Zinciri baştan sona çalıştırır. İlk başarısız adımın sonucunu döndürür. */
    public final ValidationResult validate(Payment payment) {
        ValidationResult result = check(payment);
        if (!result.passed()) {
            return result; // başarısız -> zincir burada durur
        }
        if (next != null) {
            return next.validate(payment); // başarılı -> bir sonraki halkaya devret
        }
        return ValidationResult.ok(); // zincirin sonu, hepsi geçti
    }

    /** Somut doğrulayıcının tek sorumluluğu: kendi kontrolünü yapmak. */
    protected abstract ValidationResult check(Payment payment);
}
