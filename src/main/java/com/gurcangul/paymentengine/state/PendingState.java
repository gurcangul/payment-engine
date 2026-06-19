package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * Başlangıç durumu. Doğrulama hattını geçerse AUTHORIZED'a, geçemezse FAILED'a gider.
 */
public final class PendingState extends AbstractPaymentState {

    public static final PendingState INSTANCE = new PendingState();

    private PendingState() {
    }

    @Override
    public PaymentStatus status() {
        return PaymentStatus.PENDING;
    }

    @Override
    public void authorize(Payment payment) {
        payment.transitionTo(AuthorizedState.INSTANCE);
    }

    @Override
    public void fail(Payment payment, String reason) {
        payment.markFailureReason(reason);
        payment.transitionTo(FailedState.INSTANCE);
    }
}
