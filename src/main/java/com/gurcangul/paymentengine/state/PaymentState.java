package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.domain.PaymentStatus;

/**
 * State pattern arayüzü. Her somut durum, o durumda hangi geçişlerin geçerli
 * olduğunu kendisi bilir. Geçersiz geçişler {@link IllegalStateTransitionException}
 * ile reddedilir.
 */
public interface PaymentState {

    /** Bu state'in karşılık geldiği enum değeri. */
    PaymentStatus status();

    void authorize(Payment payment);

    void capture(Payment payment);

    void settle(Payment payment);

    void refund(Payment payment);

    void fail(Payment payment, String reason);
}
