package com.gurcangul.paymentengine.service;

public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(String id) {
        super("Ödeme bulunamadı: " + id);
    }
}
