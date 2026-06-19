package com.gurcangul.paymentengine.domain;

import java.math.BigDecimal;

/**
 * Doğrulama hattının (Chain of Responsibility) ihtiyaç duyduğu müşteri verisi.
 *
 * @param id       müşteri kimliği
 * @param balance  kullanılabilir bakiye
 * @param kycVerified KYC (Know Your Customer) doğrulaması tamamlandı mı
 * @param riskScore  0-100 arası basit risk skoru (fraud kontrolü için)
 */
public record Customer(
        String id,
        BigDecimal balance,
        boolean kycVerified,
        int riskScore
) {
}
