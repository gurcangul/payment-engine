package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * Tutar tahsil edildi. Mutabakata (settle) gidebilir veya iade (refund) edilebilir.
 */
public final class CapturedState extends AbstractPaymentState {

    public static final CapturedState INSTANCE = new CapturedState();

    private CapturedState() {
    }

    @Override
    public PaymentStatus status() {
        return PaymentStatus.CAPTURED;
    }

    @Override
    public void settle(Payment payment) {
        payment.transitionTo(SettledState.INSTANCE);
    }

    @Override
    public void refund(Payment payment) {
        payment.transitionTo(RefundedState.INSTANCE);
    }
}
