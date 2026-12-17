package com.sabih.minipay;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the whole application against a real PostgreSQL in Docker, so the Flyway migration
 * and the JPA mappings are checked together. Skipped automatically when Docker is not running.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
class PaymentApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    TestRestTemplate http;

    @Test
    void applicationStartsAndIsHealthy() {
        var response = http.getForEntity("/actuator/health", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
    }

    @Test
    @Disabled("Day 3-4: POST /api/v1/payments twice with the same Idempotency-Key and assert 201 then 200 with the same id")
    void sameIdempotencyKeyReturnsTheSamePayment() {
        // TODO
    }

    @Test
    @Disabled("Day 5: fire 20 identical requests in parallel (ExecutorService) and assert exactly one payment row exists")
    void concurrentRequestsWithTheSameKeyCreateOnePayment() {
        // TODO
    }
}
