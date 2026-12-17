package com.sabih.minipay.repository;

import com.sabih.minipay.domain.WebhookDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface WebhookDeliveryRepository extends JpaRepository<WebhookDelivery, UUID> {

    /** Deliveries that are due now. Backed by idx_webhook_due. */
    List<WebhookDelivery> findTop50ByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
            WebhookDelivery.Status status, Instant now);
}
