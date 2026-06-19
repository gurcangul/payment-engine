package com.gurcangul.paymentengine.domain;

/**
 * Bir ödemenin geçebileceği tüm durumlar.
 * Geçişler State pattern ile yönetilir (bkz. {@code state} paketi):
 *
 * PENDING -> AUTHORIZED -> CAPTURED -> SETTLED -> REFUNDED
 *    \            \
 *     +------------+--> FAILED
 */
public enum PaymentStatus {
    PENDING,
    AUTHORIZED,
    CAPTURED,
    SETTLED,
    REFUNDED,
    FAILED
}
