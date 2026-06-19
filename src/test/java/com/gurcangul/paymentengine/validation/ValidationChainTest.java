package com.gurcangul.paymentengine.validation;

import com.gurcangul.paymentengine.domain.CustomerRepository;
import com.gurcangul.paymentengine.domain.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Chain of Responsibility hattının saf birim testi (Spring olmadan).
 * Tohumlanmış müşteri verisiyle her halkanın doğru noktada zinciri kırdığını doğrular.
 */
class ValidationChainTest {

    private PaymentValidator chain;

    @BeforeEach
    void setUp() {
        CustomerRepository customers = new CustomerRepository();
        LimitValidator limit = new LimitValidator(new BigDecimal("50000.00"));
        BalanceValidator balance = new BalanceValidator(customers);
        KycValidator kyc = new KycValidator(customers);
        FraudValidator fraud = new FraudValidator(customers);

        limit.setNext(balance).setNext(kyc).setNext(fraud);
        chain = limit;
    }

    @Test
    void tumKontrolleriGecenOdemeKabulEdilir() {
        ValidationResult result = chain.validate(new Payment("CUST-1", new BigDecimal("1000.00")));

        assertThat(result.passed()).isTrue();
        assertThat(result.code()).isEqualTo("OK");
    }

    @Test
    void limitiAsanOdemeIlkHalkadaReddedilir() {
        ValidationResult result = chain.validate(new Payment("CUST-1", new BigDecimal("60000.00")));

        assertThat(result.passed()).isFalse();
        assertThat(result.code()).isEqualTo("LIMIT_EXCEEDED");
    }

    @Test
    void yetersizBakiyeReddedilir() {
        // CUST-2 bakiyesi 250, tutar 1000
        ValidationResult result = chain.validate(new Payment("CUST-2", new BigDecimal("1000.00")));

        assertThat(result.passed()).isFalse();
        assertThat(result.code()).isEqualTo("INSUFFICIENT_BALANCE");
    }

    @Test
    void kycDogrulamasiOlmayanReddedilir() {
        // CUST-3 kycVerified = false
        ValidationResult result = chain.validate(new Payment("CUST-3", new BigDecimal("1000.00")));

        assertThat(result.passed()).isFalse();
        assertThat(result.code()).isEqualTo("KYC_REQUIRED");
    }

    @Test
    void yuksekRiskliMusteriFraudKontrolundeReddedilir() {
        // CUST-4 riskScore = 95
        ValidationResult result = chain.validate(new Payment("CUST-4", new BigDecimal("1000.00")));

        assertThat(result.passed()).isFalse();
        assertThat(result.code()).isEqualTo("FRAUD_SUSPECTED");
    }

    @Test
    void bilinmeyenMusteriReddedilir() {
        ValidationResult result = chain.validate(new Payment("YOK", new BigDecimal("100.00")));

        assertThat(result.passed()).isFalse();
        assertThat(result.code()).isEqualTo("CUSTOMER_NOT_FOUND");
    }
}
