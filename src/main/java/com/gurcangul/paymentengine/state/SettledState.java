package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * Mutabakat tamamlandı (para hesaba geçti). Yalnızca iade edilebilir.
 */
public final class SettledState extends AbstractPaymentState {

    public static final SettledState INSTANCE = new SettledState();

    private SettledState() {
    }

    @Override
    public PaymentStatus status() {
        return PaymentStatus.SETTLED;
    }

    @Override
    public void refund(Payment payment) {
        payment.transitionTo(RefundedState.INSTANCE);
    }
}
