package com.sabih.minipay.error;

/** The same Idempotency-Key was reused with a different request body. */
public class IdempotencyConflictException extends RuntimeException {
    public IdempotencyConflictException(String message) {
        super(message);
    }
}
