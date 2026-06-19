package com.gurcangul.paymentengine.validation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Doğrulayıcıları sıraya dizip zinciri kurar. Sıralama burada tek noktada
 * tanımlı olduğu için akışı değiştirmek = bu metottaki sırayı değiştirmek.
 *
 * Limit -> Bakiye -> KYC -> Fraud
 */
@Configuration
public class ValidationChainConfig {

    @Bean
    public PaymentValidator validationChain(LimitValidator limit,
                                            BalanceValidator balance,
                                            KycValidator kyc,
                                            FraudValidator fraud) {
        limit.setNext(balance).setNext(kyc).setNext(fraud);
        return limit; // zincirin başı
    }
}
