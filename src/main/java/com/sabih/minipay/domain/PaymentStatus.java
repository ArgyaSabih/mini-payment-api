package com.sabih.minipay.domain;

/**
 * Payment lifecycle. The allowed transitions live here, in one place, so the
 * service layer never has to repeat them.
 *
 * <pre>
 * CREATED --> PAID --> REFUNDED
 *    \
 *     --> FAILED
 * </pre>
 */
public enum PaymentStatus {
    CREATED,
    PAID,
    FAILED,
    REFUNDED;

    public boolean canTransitionTo(PaymentStatus next) {
        return switch (this) {
            case CREATED -> next == PAID || next == FAILED;
            case PAID -> next == REFUNDED;
            case FAILED, REFUNDED -> false;
        };
    }
}
