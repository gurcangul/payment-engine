package com.gurcangul.paymentengine.state;

import com.gurcangul.paymentengine.domain.Payment;
import com.gurcangul.paymentengine.domain.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * State makinesinin birim testi: geçerli geçişler ilerler, geçersiz geçişler
 * {@link IllegalStateTransitionException} fırlatır.
 */
class PaymentStateTest {

    private Payment newPayment() {
        return new Payment("CUST-1", new BigDecimal("1000.00"));
    }

    @Test
    void odemePendingDurumundaBaslar() {
        assertThat(newPayment().getStatus()).isEqualTo(PaymentStatus.PENDING);
    }

    @Test
    void mutluYolPendingdenRefundeKadarIlerler() {
        Payment payment = newPayment();

        payment.authorize();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.AUTHORIZED);

        payment.capture();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CAPTURED);

        payment.settle();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SETTLED);

        payment.refund();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
    }

    @Test
    void gecisGecmisiKaydedilir() {
        Payment payment = newPayment();
        payment.authorize();
        payment.capture();

        assertThat(payment.getHistory()).containsExactly(
                PaymentStatus.PENDING,
                PaymentStatus.AUTHORIZED,
                PaymentStatus.CAPTURED);
    }

    @Test
    void pendingDurumundaCaptureGecersizdir() {
        Payment payment = newPayment();

        assertThatThrownBy(payment::capture)
                .isInstanceOf(IllegalStateTransitionException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    void settledOdemeTekrarTahsilEdilemez() {
        Payment payment = newPayment();
        payment.authorize();
        payment.capture();
        payment.settle();

        assertThatThrownBy(payment::capture)
                .isInstanceOf(IllegalStateTransitionException.class);
    }

    @Test
    void refundedTerminalDurumdurBaskaGecisKabulEtmez() {
        Payment payment = newPayment();
        payment.authorize();
        payment.capture();
        payment.refund();

        assertThatThrownBy(payment::refund)
                .isInstanceOf(IllegalStateTransitionException.class);
    }

    @Test
    void basarisizlikSebebiyleBirlikteFailedDurumunaGecer() {
        Payment payment = newPayment();
        payment.fail("Yetersiz bakiye");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(payment.getFailureReason()).isEqualTo("Yetersiz bakiye");
    }
}
