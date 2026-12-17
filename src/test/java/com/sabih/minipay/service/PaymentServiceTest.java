package com.sabih.minipay.service;

import com.sabih.minipay.api.CreatePaymentRequest;
import com.sabih.minipay.domain.IdempotencyKeyRecord;
import com.sabih.minipay.domain.Payment;
import com.sabih.minipay.error.IdempotencyConflictException;
import com.sabih.minipay.repository.IdempotencyKeyRepository;
import com.sabih.minipay.repository.LedgerEntryRepository;
import com.sabih.minipay.repository.PaymentRepository;
import com.sabih.minipay.repository.WebhookDeliveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * These tests describe the behaviour you are about to build (write the test first, then the code).
 * Remove the @Disabled line of a test when you start on that method.
 */
class PaymentServiceTest {

    private PaymentRepository payments;
    private IdempotencyKeyRepository keys;
    private IdempotencyService idempotency;
    private PaymentService service;

    @BeforeEach
    void setUp() {
        payments = Mockito.mock(PaymentRepository.class);
        keys = Mockito.mock(IdempotencyKeyRepository.class);
        idempotency = new IdempotencyService(keys);
        service = new PaymentService(
                payments,
                Mockito.mock(LedgerEntryRepository.class),
                idempotency,
                new LedgerService(Mockito.mock(LedgerEntryRepository.class)),
                new WebhookOutbox(Mockito.mock(WebhookDeliveryRepository.class)));
    }

    @Test
    @Disabled("Day 3-4: enable after implementing PaymentService.create")
    void createStoresANewPaymentTheFirstTime() {
        var request = new CreatePaymentRequest(10_000L, "IDR", "order-1");
        when(keys.findByMerchantIdAndKeyValue("m1", "key-1")).thenReturn(Optional.empty());
        when(payments.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateResult result = service.create("m1", "key-1", request);

        assertThat(result.replayed()).isFalse();
        assertThat(result.payment().getAmount()).isEqualTo(10_000L);
        verify(keys).save(any(IdempotencyKeyRecord.class));
    }

    @Test
    @Disabled("Day 3-4: enable after implementing PaymentService.create")
    void createReplaysTheStoredPaymentForTheSameKeyAndBody() {
        var request = new CreatePaymentRequest(10_000L, "IDR", "order-1");
        Payment existing = new Payment("m1", 10_000L, "IDR", "order-1");
        var record = new IdempotencyKeyRecord("m1", "key-1", idempotency.hash(request), existing.getId());
        when(keys.findByMerchantIdAndKeyValue("m1", "key-1")).thenReturn(Optional.of(record));
        when(payments.findById(existing.getId())).thenReturn(Optional.of(existing));

        CreateResult result = service.create("m1", "key-1", request);

        assertThat(result.replayed()).isTrue();
        assertThat(result.payment().getId()).isEqualTo(existing.getId());
        verify(payments, never()).save(any(Payment.class));
    }

    @Test
    @Disabled("Day 3-4: enable after implementing PaymentService.create")
    void createRejectsTheSameKeyWithADifferentBody() {
        var original = new CreatePaymentRequest(10_000L, "IDR", "order-1");
        var tampered = new CreatePaymentRequest(99_999L, "IDR", "order-1");
        var record = new IdempotencyKeyRecord("m1", "key-1", idempotency.hash(original), new Payment("m1", 1L, "IDR", null).getId());
        when(keys.findByMerchantIdAndKeyValue("m1", "key-1")).thenReturn(Optional.of(record));

        assertThatThrownBy(() -> service.create("m1", "key-1", tampered))
                .isInstanceOf(IdempotencyConflictException.class);
    }

    @Test
    @Disabled("Day 4: write this test yourself - confirm() must flip CREATED to PAID, write two balanced ledger entries and enqueue one webhook")
    void confirmMovesToPaidAndWritesBalancedLedgerAndWebhook() {
        // TODO: arrange a CREATED payment, call service.confirm(id), then assert on status,
        // on the two LedgerEntry rows (one DEBIT, one CREDIT, same amount) and on the outbox row.
    }

    @Test
    @Disabled("Day 4: write this test yourself - confirming twice must fail with InvalidStateException")
    void confirmingAnAlreadyPaidPaymentIsRejected() {
        // TODO
    }
}
