package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * Terminal durum: iade edildi. Hiçbir geçişe izin verilmez
 * (tüm metotlar AbstractPaymentState'ten gelen "geçersiz" davranışını kullanır).
 */
public final class RefundedState extends AbstractPaymentState {

    public static final RefundedState INSTANCE = new RefundedState();

    private RefundedState() {
    }

    @Override
    public PaymentStatus status() {
        return PaymentStatus.REFUNDED;
    }
}
