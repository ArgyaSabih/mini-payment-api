package com.sabih.minipay.error;

/** The requested action is not allowed from the payment's current status. */
public class InvalidStateException extends RuntimeException {
    public InvalidStateException(String message) {
        super(message);
    }
}
