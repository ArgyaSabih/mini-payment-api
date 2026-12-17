package com.sabih.minipay.service;

import com.sabih.minipay.api.CreatePaymentRequest;
import com.sabih.minipay.domain.LedgerEntry;
import com.sabih.minipay.domain.Payment;
import com.sabih.minipay.repository.LedgerEntryRepository;
import com.sabih.minipay.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Core business logic. The methods below are deliberately unfinished: each one
 * has a TODO that says what to build and on which day of the plan (docs/PLAN-ID.md).
 * Until a method is implemented its endpoint answers HTTP 501.
 */
@Service
@Transactional
public class PaymentService {

    private final PaymentRepository payments;
    private final LedgerEntryRepository ledger;
    private final IdempotencyService idempotency;
    private final LedgerService ledgerService;
    private final WebhookOutbox outbox;

    public PaymentService(PaymentRepository payments,
                          LedgerEntryRepository ledger,
                          IdempotencyService idempotency,
                          LedgerService ledgerService,
                          WebhookOutbox outbox) {
        this.payments = payments;
        this.ledger = ledger;
        this.idempotency = idempotency;
        this.ledgerService = ledgerService;
        this.outbox = outbox;
    }

    /**
     * TODO (Day 3-4): create a payment exactly once per (merchantId, idempotencyKey).
     * <ol>
     *   <li>Hash the request with {@link IdempotencyService#hash(CreatePaymentRequest)}.</li>
     *   <li>If the key already exists: same hash returns the stored payment with replayed=true,
     *       a different hash throws IdempotencyConflictException.</li>
     *   <li>Otherwise save a new Payment (status CREATED) and the idempotency record.</li>
     *   <li>Two identical requests arriving at the same time must not create two payments.
     *       The unique constraint uq_idempotency is your safety net: catch
     *       DataIntegrityViolationException and re-read the winner.</li>
     * </ol>
     */
    public CreateResult create(String merchantId, String idempotencyKey, CreatePaymentRequest request) {
        throw new UnsupportedOperationException("TODO Day 3-4: implement PaymentService.create");
    }

    /** TODO (Day 3): load a payment or throw NotFoundException. */
    @Transactional(readOnly = true)
    public Payment get(UUID id) {
        throw new UnsupportedOperationException("TODO Day 3: implement PaymentService.get");
    }

    /**
     * TODO (Day 4): CREATED to PAID. Use Payment#transitionTo, post ledger entries with
     * {@link LedgerService#recordPayment(Payment)} and enqueue a "payment.paid" webhook with
     * {@link WebhookOutbox#enqueue(Payment, String)}. All three must commit together or not at all.
     */
    public Payment confirm(UUID id) {
        throw new UnsupportedOperationException("TODO Day 4: implement PaymentService.confirm");
    }

    /** TODO (Day 4): PAID to REFUNDED, with reversing ledger entries and a "payment.refunded" webhook. */
    public Payment refund(UUID id) {
        throw new UnsupportedOperationException("TODO Day 4: implement PaymentService.refund");
    }

    /** TODO (Day 4): ledger entries of a payment, oldest first. */
    @Transactional(readOnly = true)
    public List<LedgerEntry> ledger(UUID paymentId) {
        throw new UnsupportedOperationException("TODO Day 4: implement PaymentService.ledger");
    }
}
