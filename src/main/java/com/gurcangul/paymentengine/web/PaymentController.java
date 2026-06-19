package com.gurcangul.paymentengine.web;

import com.gurcangul.paymentengine.service.PaymentService;
import com.gurcangul.paymentengine.web.dto.CreatePaymentRequest;
import com.gurcangul.paymentengine.web.dto.PaymentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** Ödemeyi oluşturur ve doğrulama hattından geçirip yetkilendirir. */
    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
        var payment = paymentService.createAndAuthorize(request.customerId(), request.amount());
        return ResponseEntity.status(HttpStatus.CREATED).body(PaymentResponse.from(payment));
    }

    @PostMapping("/{id}/capture")
    public PaymentResponse capture(@PathVariable String id) {
        return PaymentResponse.from(paymentService.capture(id));
    }

    @PostMapping("/{id}/settle")
    public PaymentResponse settle(@PathVariable String id) {
        return PaymentResponse.from(paymentService.settle(id));
    }

    @PostMapping("/{id}/refund")
    public PaymentResponse refund(@PathVariable String id) {
        return PaymentResponse.from(paymentService.refund(id));
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@PathVariable String id) {
        return PaymentResponse.from(paymentService.get(id));
    }

    @GetMapping
    public List<PaymentResponse> list() {
        return paymentService.list().stream().map(PaymentResponse::from).toList();
    }
}
