package com.gurcangul.paymentengine.domain;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demo amaçlı bellek-içi müşteri deposu. Gerçek projede JPA/JDBC repository olur.
 * Doğrulama hattının deterministik çalışması için sabit veriyle tohumlanmıştır.
 */
@Repository
public class CustomerRepository {

    private final Map<String, Customer> customers = new ConcurrentHashMap<>();

    public CustomerRepository() {
        // KYC tamam, yüksek bakiye, düşük risk -> tüm kontrolleri geçer
        save(new Customer("CUST-1", new BigDecimal("100000.00"), true, 10));
        // KYC tamam ama düşük bakiye -> BalanceValidator'da takılır
        save(new Customer("CUST-2", new BigDecimal("250.00"), true, 15));
        // KYC eksik -> KycValidator'da takılır
        save(new Customer("CUST-3", new BigDecimal("100000.00"), false, 20));
        // Yüksek risk -> FraudValidator'da takılır
        save(new Customer("CUST-4", new BigDecimal("100000.00"), true, 95));
    }

    public void save(Customer customer) {
        customers.put(customer.id(), customer);
    }

    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }
}
