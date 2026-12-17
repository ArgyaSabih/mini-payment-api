package com.sabih.minipay.service;

import com.sabih.minipay.domain.Payment;

/** Result of a create call. replayed is true when an earlier request with the same key is returned. */
public record CreateResult(Payment payment, boolean replayed) {
}
