package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.Payment;

/**
 * Tüm geçişleri varsayılan olarak "geçersiz" kabul eden temel sınıf.
 * <p>
 * Somut durumlar yalnızca <b>izin verdikleri</b> geçişleri override eder;
 * geri kalan her şey otomatik olarak {@link IllegalStateTransitionException}
 * fırlatır. Böylece her state sınıfı sadece kendi geçerli geçişlerini içerir.
 */
public abstract class AbstractPaymentState implements PaymentState {

    @Override
    public void authorize(Payment payment) {
        throw illegal("authorize");
    }

    @Override
    public void capture(Payment payment) {
        throw illegal("capture");
    }

    @Override
    public void settle(Payment payment) {
        throw illegal("settle");
    }

    @Override
    public void refund(Payment payment) {
        throw illegal("refund");
    }

    @Override
    public void fail(Payment payment, String reason) {
        throw illegal("fail");
    }

    protected IllegalStateTransitionException illegal(String action) {
        return new IllegalStateTransitionException(status(), action);
    }
}
