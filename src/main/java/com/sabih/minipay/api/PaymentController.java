package com.sabih.minipay.api;

import com.sabih.minipay.service.CreateResult;
import com.sabih.minipay.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Thin HTTP layer: parse the request, call the service, shape the response.
 * Business rules belong in the service, not here.
 */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    /** 201 for a new payment, 200 when the same Idempotency-Key is replayed. */
    @PostMapping
    public ResponseEntity<PaymentResponse> create(
            @RequestHeader("X-Merchant-Id") String merchantId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreatePaymentRequest request) {
        CreateResult result = service.create(merchantId, idempotencyKey, request);
        return ResponseEntity.status(result.replayed() ? 200 : 201)
                .body(PaymentResponse.from(result.payment()));
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@PathVariable UUID id) {
        return PaymentResponse.from(service.get(id));
    }

    /** Simulates the customer completing the payment: CREATED to PAID. */
    @PostMapping("/{id}/confirm")
    public PaymentResponse confirm(@PathVariable UUID id) {
        return PaymentResponse.from(service.confirm(id));
    }

    /** PAID to REFUNDED. */
    @PostMapping("/{id}/refund")
    public PaymentResponse refund(@PathVariable UUID id) {
        return PaymentResponse.from(service.refund(id));
    }

    @GetMapping("/{id}/ledger")
    public List<LedgerEntryResponse> ledger(@PathVariable UUID id) {
        return service.ledger(id).stream().map(LedgerEntryResponse::from).toList();
    }
}
