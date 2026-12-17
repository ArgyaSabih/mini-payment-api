package com.sabih.minipay.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.sabih.minipay.domain.PaymentStatus.CREATED;
import static com.sabih.minipay.domain.PaymentStatus.FAILED;
import static com.sabih.minipay.domain.PaymentStatus.PAID;
import static com.sabih.minipay.domain.PaymentStatus.REFUNDED;
import static org.assertj.core.api.Assertions.assertThat;

/** Example of a table-driven test: one method, many cases. Copy this style for new rules. */
class PaymentStatusTest {

    @ParameterizedTest(name = "{0} -> {1} allowed={2}")
    @CsvSource({
            "CREATED,PAID,true",
            "CREATED,FAILED,true",
            "CREATED,REFUNDED,false",
            "CREATED,CREATED,false",
            "PAID,REFUNDED,true",
            "PAID,FAILED,false",
            "PAID,CREATED,false",
            "FAILED,PAID,false",
            "REFUNDED,PAID,false"
    })
    void transitions(PaymentStatus from, PaymentStatus to, boolean allowed) {
        assertThat(from.canTransitionTo(to)).isEqualTo(allowed);
    }

    @ParameterizedTest
    @CsvSource({"CREATED", "PAID", "FAILED", "REFUNDED"})
    void nothingMovesBackToCreated(PaymentStatus from) {
        assertThat(from.canTransitionTo(CREATED)).isFalse();
        // keep the static imports honest so a typo in the enum fails compilation
        assertThat(new PaymentStatus[]{CREATED, PAID, FAILED, REFUNDED}).hasSize(4);
    }
}
