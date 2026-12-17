package com.sabih.minipay.service;

import com.sabih.minipay.api.CreatePaymentRequest;
import com.sabih.minipay.repository.IdempotencyKeyRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class IdempotencyService {

    private final IdempotencyKeyRepository keys;

    public IdempotencyService(IdempotencyKeyRepository keys) {
        this.keys = keys;
    }

    /**
     * Stable SHA-256 of the fields that define a request. Two requests with the same
     * amount, currency and reference must produce the same hash.
     */
    public String hash(CreatePaymentRequest request) {
        String canonical = request.amount() + "|" + request.currency() + "|"
                + (request.reference() == null ? "" : request.reference());
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available on the JVM", e);
        }
    }

    // TODO (Day 3-4): move the "look up or remember this key" logic here so that
    // PaymentService.create stays short. Use `keys` (findByMerchantIdAndKeyValue / save).
    // Optional extra: expire keys after 24 hours with a scheduled cleanup.
}
