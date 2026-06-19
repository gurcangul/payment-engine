package com.gurcangul.paymentengine.domain;

import com.gurcangul.paymentengine.state.PaymentState;
import com.gurcangul.paymentengine.state.PendingState;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * State pattern'ın <b>context</b> nesnesi.
 * <p>
 * Ödeme, durum geçişi mantığını kendi içinde {@code if/switch} ile tutmaz;
 * o anki {@link PaymentState} nesnesine devreder. {@code authorize()},
 * {@code capture()} gibi çağrılar mevcut duruma yönlendirilir; geçersiz bir
 * geçiş istendiğinde ilgili state {@code IllegalStateTransitionException} fırlatır.
 */
public class Payment {

    private final String id;
    private final String customerId;
    private final BigDecimal amount;
    private final Instant createdAt;

    private PaymentState state;
    private String failureReason;
    private final List<PaymentStatus> history = new ArrayList<>();

    public Payment(String customerId, BigDecimal amount) {
        this.id = "PAY-" + UUID.randomUUID().toString().substring(0, 8);
        this.customerId = customerId;
        this.amount = amount;
        this.createdAt = Instant.now();
        // Her ödeme PENDING durumunda hayata başlar.
        this.state = PendingState.INSTANCE;
        this.history.add(PaymentStatus.PENDING);
    }

    // --- State pattern: dış dünyanın çağırdığı niyet metotları --------------
    // Davranış o anki duruma göre değişir; Payment "nasıl" olduğunu bilmez.

    public void authorize()          { state.authorize(this); }
    public void capture()            { state.capture(this); }
    public void settle()             { state.settle(this); }
    public void refund()             { state.refund(this); }
    public void fail(String reason)  { state.fail(this, reason); }

    /**
     * State nesnelerinin geçişi gerçekleştirmek için çağırdığı tek nokta.
     * Geçiş geçmişi burada kaydedilir.
     */
    public void transitionTo(PaymentState newState) {
        this.state = newState;
        this.history.add(newState.status());
    }

    public void markFailureReason(String reason) {
        this.failureReason = reason;
    }

    // --- Getter'lar ---------------------------------------------------------

    public PaymentStatus getStatus()      { return state.status(); }
    public String getId()                 { return id; }
    public String getCustomerId()         { return customerId; }
    public BigDecimal getAmount()         { return amount; }
    public Instant getCreatedAt()         { return createdAt; }
    public String getFailureReason()      { return failureReason; }
    public List<PaymentStatus> getHistory() { return Collections.unmodifiableList(history); }
}
