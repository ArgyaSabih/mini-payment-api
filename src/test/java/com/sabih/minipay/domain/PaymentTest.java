package com.sabih.minipay.domain;

import com.sabih.minipay.error.InvalidStateException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTest {

    private Payment newPayment() {
        return new Payment("merchant-1", 10_000L, "IDR", "order-42");
    }

    @Test
    void startsAsCreated() {
        Payment p = newPayment();
        assertThat(p.getStatus()).isEqualTo(PaymentStatus.CREATED);
        assertThat(p.getId()).isNotNull();
    }

    @Test
    void allowedTransitionUpdatesStatusAndTimestamp() {
        Payment p = newPayment();
        var before = p.getUpdatedAt();

        p.transitionTo(PaymentStatus.PAID);

        assertThat(p.getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(p.getUpdatedAt()).isAfterOrEqualTo(before);
    }

    @Test
    void invalidTransitionIsRejected() {
        Payment p = newPayment();

        assertThatThrownBy(() -> p.transitionTo(PaymentStatus.REFUNDED))
                .isInstanceOf(InvalidStateException.class)
                .hasMessageContaining("CREATED")
                .hasMessageContaining("REFUNDED");
        assertThat(p.getStatus()).isEqualTo(PaymentStatus.CREATED);
    }
}
