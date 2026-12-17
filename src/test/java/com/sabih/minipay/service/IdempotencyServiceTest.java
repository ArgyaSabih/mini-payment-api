package com.sabih.minipay.service;

import com.sabih.minipay.api.CreatePaymentRequest;
import com.sabih.minipay.repository.IdempotencyKeyRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;

class IdempotencyServiceTest {

    private final IdempotencyService service =
            new IdempotencyService(Mockito.mock(IdempotencyKeyRepository.class));

    @Test
    void sameRequestGivesSameHash() {
        var a = new CreatePaymentRequest(10_000L, "IDR", "order-1");
        var b = new CreatePaymentRequest(10_000L, "IDR", "order-1");
        assertThat(service.hash(a)).isEqualTo(service.hash(b)).hasSize(64);
    }

    @Test
    void differentAmountGivesDifferentHash() {
        var a = new CreatePaymentRequest(10_000L, "IDR", "order-1");
        var b = new CreatePaymentRequest(10_001L, "IDR", "order-1");
        assertThat(service.hash(a)).isNotEqualTo(service.hash(b));
    }

    @Test
    void missingReferenceIsHandled() {
        var a = new CreatePaymentRequest(10_000L, "IDR", null);
        assertThat(service.hash(a)).hasSize(64);
    }
}
