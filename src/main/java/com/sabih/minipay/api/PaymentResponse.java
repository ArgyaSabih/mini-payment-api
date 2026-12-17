package com.sabih.minipay.api;

import com.sabih.minipay.domain.Payment;

import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        String merchantId,
        long amount,
        String currency,
        String status,
        String reference,
        Instant createdAt,
        Instant updatedAt) {

    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getId(), p.getMerchantId(), p.getAmount(), p.getCurrency(),
                p.getStatus().name(), p.getReference(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
