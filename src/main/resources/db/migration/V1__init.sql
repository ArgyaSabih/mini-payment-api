-- Amounts are stored in minor units (for example sen for IDR), never as floating point.

CREATE TABLE payments (
    id          UUID         PRIMARY KEY,
    merchant_id VARCHAR(64)  NOT NULL,
    amount      BIGINT       NOT NULL CHECK (amount > 0),
    currency    VARCHAR(3)   NOT NULL,
    status      VARCHAR(16)  NOT NULL,
    reference   VARCHAR(64),
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,
    version     BIGINT       NOT NULL DEFAULT 0
);
CREATE INDEX idx_payments_merchant ON payments (merchant_id, created_at DESC);

-- One row per (merchant, Idempotency-Key). The unique constraint is what makes
-- two concurrent identical requests safe: the second insert fails.
CREATE TABLE idempotency_keys (
    id           BIGSERIAL    PRIMARY KEY,
    merchant_id  VARCHAR(64)  NOT NULL,
    key_value    VARCHAR(128) NOT NULL,
    request_hash VARCHAR(64)  NOT NULL,
    payment_id   UUID         NOT NULL REFERENCES payments (id),
    created_at   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_idempotency UNIQUE (merchant_id, key_value)
);

-- Double-entry ledger: for every payment event the debits equal the credits.
CREATE TABLE ledger_entries (
    id         BIGSERIAL   PRIMARY KEY,
    payment_id UUID        NOT NULL REFERENCES payments (id),
    account    VARCHAR(32) NOT NULL,
    direction  VARCHAR(6)  NOT NULL CHECK (direction IN ('DEBIT', 'CREDIT')),
    amount     BIGINT      NOT NULL CHECK (amount > 0),
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_ledger_payment ON ledger_entries (payment_id);

-- Outbox for webhooks: written in the same transaction as the status change,
-- delivered later by a background worker with retries.
CREATE TABLE webhook_deliveries (
    id              UUID        PRIMARY KEY,
    payment_id      UUID        NOT NULL REFERENCES payments (id),
    event_type      VARCHAR(32) NOT NULL,
    payload         JSONB       NOT NULL,
    status          VARCHAR(16) NOT NULL,
    attempts        INT         NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ NOT NULL,
    last_error      TEXT,
    created_at      TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_webhook_due ON webhook_deliveries (status, next_attempt_at);
