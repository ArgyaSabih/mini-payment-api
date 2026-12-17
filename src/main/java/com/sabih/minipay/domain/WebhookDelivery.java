package com.sabih.minipay.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "webhook_deliveries")
public class WebhookDelivery {

    public enum Status { PENDING, DELIVERED, FAILED }

    @Id
    private UUID id;

    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    @Column(name = "event_type", nullable = false, length = 32)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "last_error")
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected WebhookDelivery() {
        // required by JPA
    }

    public WebhookDelivery(UUID paymentId, String eventType, String payload) {
        this.id = UUID.randomUUID();
        this.paymentId = paymentId;
        this.eventType = eventType;
        this.payload = payload;
        this.status = Status.PENDING;
        this.attempts = 0;
        this.createdAt = Instant.now();
        this.nextAttemptAt = this.createdAt;
    }

    public void markDelivered() {
        this.attempts++;
        this.status = Status.DELIVERED;
        this.lastError = null;
    }

    /** Schedules another attempt, or gives up once maxAttempts is reached. */
    public void markFailedAttempt(String error, Instant nextAttempt, int maxAttempts) {
        this.attempts++;
        this.lastError = error;
        if (this.attempts >= maxAttempts) {
            this.status = Status.FAILED;
        } else {
            this.nextAttemptAt = nextAttempt;
        }
    }

    public UUID getId() { return id; }
    public UUID getPaymentId() { return paymentId; }
    public String getEventType() { return eventType; }
    public String getPayload() { return payload; }
    public Status getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public Instant getNextAttemptAt() { return nextAttemptAt; }
    public String getLastError() { return lastError; }
}
