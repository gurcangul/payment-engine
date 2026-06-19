package com.gurcangul.paymentengine.validation;

/**
 * Bir doğrulama adımının sonucu.
 *
 * @param passed  kontrol geçti mi
 * @param code    makine-okunur sonuç kodu (örn. INSUFFICIENT_BALANCE)
 * @param message insan-okunur açıklama
 */
public record ValidationResult(boolean passed, String code, String message) {

    public static ValidationResult ok() {
        return new ValidationResult(true, "OK", "Tüm kontroller geçti");
    }

    public static ValidationResult fail(String code, String message) {
        return new ValidationResult(false, code, message);
    }
}
