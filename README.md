# payment-engine

Fintech odaklı, çalışan bir **ödeme motoru** demosu. İki tasarım desenini gerçek bir
bankacılık senaryosu üzerinde gösterir:

- **Chain of Responsibility** → ödeme doğrulama hattı (limit → bakiye → KYC → fraud)
- **State** → ödeme durum makinesi (`PENDING → AUTHORIZED → CAPTURED → SETTLED → REFUNDED`)

> Bu repo, [gurcangul.com/blog](https://gurcangul.com/blog) üzerindeki tasarım deseni
> yazı serisinin uygulamalı kaynağıdır.

## Teknoloji

Java 17 · Spring Boot 3.2 · Spring Web · Bean Validation · JUnit 5 · Maven

## Neden bu iki desen?

Ödeme akışı, tasarım desenlerini doğal kılan iki problemi aynı anda içerir:

| Problem | Naif çözüm | Bu projedeki desen |
|---|---|---|
| Bir ödeme **birçok kuraldan** sırayla geçmeli | iç içe `if/else` bloğu | Chain of Responsibility |
| Bir ödeme **belirli durumlar** arasında geçebilmeli, gerisi yasak | her yerde `switch(status)` | State |

## Mimari

```
web/         REST katmanı (PaymentController, DTO'lar, GlobalExceptionHandler)
service/     PaymentService — iki deseni birbirine bağlar
validation/  Chain of Responsibility
  PaymentValidator (handler tabanı)
  ├─ LimitValidator     işlem limiti
  ├─ BalanceValidator   bakiye yeterliliği
  ├─ KycValidator       KYC uyumu
  └─ FraudValidator     risk skoru
state/       State pattern
  PaymentState (arayüz) + AbstractPaymentState (geçersiz geçiş => exception)
  ├─ PendingState ─ AuthorizedState ─ CapturedState ─ SettledState ─ RefundedState
  └─ FailedState
domain/      Payment (context), Customer, CustomerRepository (bellek-içi)
```

## Durum geçişleri

```
                +--> FAILED (terminal)
                |
PENDING --authorize--> AUTHORIZED --capture--> CAPTURED --settle--> SETTLED
                |                                   |                   |
                +--> FAILED                         +------refund------>+--> REFUNDED (terminal)
```

Geçersiz bir geçiş (örn. `SETTLED` bir ödemeyi tekrar `capture` etmek) `409 Conflict`
ile reddedilir.

## Çalıştırma

```bash
mvn spring-boot:run
# uygulama http://localhost:8080 üzerinde
```

Test:

```bash
mvn test
```

## Tohumlanmış demo müşterileri

| Müşteri | Bakiye | KYC | Risk | Beklenen sonuç |
|---|---|---|---|---|
| `CUST-1` | 100.000 | ✅ | 10 | tüm kontrolleri geçer |
| `CUST-2` | 250 | ✅ | 15 | `INSUFFICIENT_BALANCE` |
| `CUST-3` | 100.000 | ❌ | 20 | `KYC_REQUIRED` |
| `CUST-4` | 100.000 | ✅ | 95 | `FRAUD_SUSPECTED` |

## API örnekleri

Başarılı ödeme oluştur ve yaşam döngüsünü ilerlet:

```bash
# 1) Oluştur + yetkilendir  -> AUTHORIZED
curl -s -X POST localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST-1","amount":1000}'
# { "id":"PAY-xxxxxxxx", "status":"AUTHORIZED", "history":["PENDING","AUTHORIZED"], ... }

# 2) Tahsil et -> CAPTURED
curl -s -X POST localhost:8080/api/payments/PAY-xxxxxxxx/capture

# 3) Mutabakat -> SETTLED
curl -s -X POST localhost:8080/api/payments/PAY-xxxxxxxx/settle

# 4) İade -> REFUNDED
curl -s -X POST localhost:8080/api/payments/PAY-xxxxxxxx/refund
```

Doğrulama hattının reddi (limit aşımı):

```bash
curl -s -X POST localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST-1","amount":60000}'
# 422 -> { "code":"LIMIT_EXCEEDED", ... }
```

## Endpoint'ler

| Metot | Yol | Açıklama |
|---|---|---|
| `POST` | `/api/payments` | Ödeme oluştur + doğrula + yetkilendir |
| `POST` | `/api/payments/{id}/capture` | AUTHORIZED → CAPTURED |
| `POST` | `/api/payments/{id}/settle` | CAPTURED → SETTLED |
| `POST` | `/api/payments/{id}/refund` | CAPTURED/SETTLED → REFUNDED |
| `GET` | `/api/payments/{id}` | Tek ödeme |
| `GET` | `/api/payments` | Tüm ödemeler |

## Yol haritası

Aynı motora eklenmek üzere planlanan diğer desenler: **Strategy** (komisyon hesaplama),
**Command** (denetim günlüğü / audit log), **Adapter** (ödeme sağlayıcı entegrasyonları).
