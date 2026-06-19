package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * Tutar bloke edildi (provizyon). Tahsil edilebilir veya başarısız işaretlenebilir.
 */
public final class AuthorizedState extends AbstractPaymentState {

    public static final AuthorizedState INSTANCE = new AuthorizedState();

    private AuthorizedState() {
    }

    @Override
    public PaymentStatus status() {
        return PaymentStatus.AUTHORIZED;
    }

    @Override
    public void capture(Payment payment) {
        payment.transitionTo(CapturedState.INSTANCE);
    }

    @Override
    public void fail(Payment payment, String reason) {
        payment.markFailureReason(reason);
        payment.transitionTo(FailedState.INSTANCE);
    }
}
