package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * Terminal durum: ödeme başarısız. Hiçbir geçişe izin verilmez.
 */
public final class FailedState extends AbstractPaymentState {

    public static final FailedState INSTANCE = new FailedState();

    private FailedState() {
    }

    @Override
    public PaymentStatus status() {
        return PaymentStatus.FAILED;
    }
}
