package com.sabih.minipay.service;

import com.sabih.minipay.domain.Payment;
import com.sabih.minipay.repository.WebhookDeliveryRepository;
import org.springframework.stereotype.Service;

/**
 * Outbox pattern: instead of calling the merchant's URL inside the payment transaction
 * (slow, can fail, cannot be rolled back), write a row to webhook_deliveries in the same
 * transaction. A background worker (WebhookDispatcher) delivers it later.
 */
@Service
public class WebhookOutbox {

    private final WebhookDeliveryRepository deliveries;

    public WebhookOutbox(WebhookDeliveryRepository deliveries) {
        this.deliveries = deliveries;
    }

    /**
     * TODO (Day 4-5): save a PENDING WebhookDelivery for this payment.
     * The payload is a small JSON string, for example
     * {"id":"...","status":"PAID","amount":10000,"currency":"IDR"}.
     */
    public void enqueue(Payment payment, String eventType) {
        throw new UnsupportedOperationException("TODO Day 4-5: implement WebhookOutbox.enqueue");
    }
}
