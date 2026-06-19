package com.gurcangul.paymentengine.service;

import com.gurcangul.paymentengine.validation.ValidationResult;

/**
 * Doğrulama hattı bir ödemeyi reddettiğinde fırlatılır.
 * Başarısız olan adımın kodunu ve mesajını taşır.
 */
public class PaymentValidationException extends RuntimeException {

    private final String code;

    public PaymentValidationException(ValidationResult result) {
        super(result.message());
        this.code = result.code();
    }

    public String getCode() {
        return code;
    }
}
