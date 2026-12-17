# Mini Payment API

A small payment service built to learn the problems that payment infrastructure has to solve:
creating a payment exactly once, keeping an auditable ledger, and notifying merchants reliably.

**Stack:** Java 21, Spring Boot 3, PostgreSQL 16, Flyway, Docker Compose, JUnit 5, Testcontainers, GitHub Actions.

## What it does

| Concern            | How it is handled                                                                                          |
| ------------------ | ---------------------------------------------------------------------------------------------------------- |
| Duplicate requests | `Idempotency-Key` header plus a unique constraint on `(merchant_id, key_value)`                            |
| Money              | Integer minor units (`BIGINT`), never floating point                                                       |
| Auditability       | Double-entry ledger: every payment event writes balanced debit and credit rows                             |
| State changes      | Explicit state machine: `CREATED -> PAID -> REFUNDED`, `CREATED -> FAILED`                                 |
| Lost updates       | Optimistic locking with a `version` column                                                                 |
| Webhooks           | Outbox table written in the payment transaction, delivered by a background worker with exponential backoff |
| Parallel work      | One virtual thread per webhook delivery (Java 21)                                                          |

## Architecture

```
            +-----------+      +----------------+      +--------------+
  client -> | Controller| ---> | PaymentService | ---> | PostgreSQL   |
            +-----------+      +----------------+      |  payments    |
                                  |       |            |  ledger      |
                                  |       |            |  idempotency |
                                  |       +----------> |  outbox      |
                                  |                    +------^-------+
                                  v                           |
                           Idempotency / Ledger /      +------+--------+
                           WebhookOutbox services      | WebhookWorker |--> merchant URL
                                                       | (retry+backoff)|
                                                       +---------------+
```

## API

All requests need `X-Merchant-Id`. Creating a payment also needs `Idempotency-Key`.

| Method | Path                            | Description                                                           |
| ------ | ------------------------------- | --------------------------------------------------------------------- |
| POST   | `/api/v1/payments`              | Create a payment. `201` when new, `200` when the same key is replayed |
| GET    | `/api/v1/payments/{id}`         | Fetch a payment                                                       |
| POST   | `/api/v1/payments/{id}/confirm` | `CREATED` to `PAID` (simulated customer payment)                      |
| POST   | `/api/v1/payments/{id}/refund`  | `PAID` to `REFUNDED`                                                  |
| GET    | `/api/v1/payments/{id}/ledger`  | Ledger entries of a payment                                           |

Errors use RFC 9457 problem responses: `404` not found, `409` invalid state change,
`422` idempotency key reused with a different body, `400` validation.

Example:

```bash
curl -i -X POST localhost:8080/api/v1/payments \
  -H 'Content-Type: application/json' \
  -H 'X-Merchant-Id: merchant-1' \
  -H 'Idempotency-Key: order-42-attempt-1' \
  -d '{"amount": 150000, "currency": "IDR", "reference": "order-42"}'
```

## Run it

```bash
docker compose up -d db          # PostgreSQL only
mvn spring-boot:run
# or run everything in containers:
docker compose up --build
```

Run the tests (the Testcontainers test needs Docker and is skipped without it):

```bash
mvn verify
```
