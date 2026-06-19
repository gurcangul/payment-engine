package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * Mevcut durumda izin verilmeyen bir geçiş istendiğinde fırlatılır.
 * Örn. SETTLED bir ödemeyi tekrar {@code capture()} etmeye çalışmak.
 */
public class IllegalStateTransitionException extends RuntimeException {

    public IllegalStateTransitionException(PaymentStatus from, String action) {
        super("'" + from + "' durumundaki bir ödeme için '" + action + "' işlemi geçersiz.");
    }
}
