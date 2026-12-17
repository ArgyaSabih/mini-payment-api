package com.sabih.minipay.webhook;

import com.sabih.minipay.repository.WebhookDeliveryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;

/**
 * Background worker that delivers webhooks from the outbox table.
 * Today poll() does nothing, so the application starts cleanly while you build the rest.
 */
@Component
public class WebhookDispatcher {

    private static final Logger log = LoggerFactory.getLogger(WebhookDispatcher.class);

    private final WebhookDeliveryRepository deliveries;
    private final ExecutorService webhookExecutor;
    private final String webhookUrl;
    private final int maxAttempts;
    private final long baseBackoffSeconds;

    public WebhookDispatcher(WebhookDeliveryRepository deliveries,
                             ExecutorService webhookExecutor,
                             @Value("${minipay.webhook.url}") String webhookUrl,
                             @Value("${minipay.webhook.max-attempts}") int maxAttempts,
                             @Value("${minipay.webhook.base-backoff-seconds}") long baseBackoffSeconds) {
        this.deliveries = deliveries;
        this.webhookExecutor = webhookExecutor;
        this.webhookUrl = webhookUrl;
        this.maxAttempts = maxAttempts;
        this.baseBackoffSeconds = baseBackoffSeconds;
    }

    /**
     * TODO (Day 5):
     * <ol>
     *   <li>Load due deliveries with
     *       deliveries.findTop50ByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(PENDING, now).</li>
     *   <li>Submit one task per delivery to webhookExecutor. Each task POSTs the payload to
     *       webhookUrl (use Spring's RestClient) with a short timeout.</li>
     *   <li>On HTTP 2xx call markDelivered(). On any failure call
     *       markFailedAttempt(error, now + baseBackoffSeconds * 2^attempts, maxAttempts)
     *       so the retry delay doubles each time (exponential backoff).</li>
     *   <li>Save the result. Think about what happens if two application instances poll
     *       at the same moment (hint: SELECT ... FOR UPDATE SKIP LOCKED) and write that
     *       down in the README, even if you do not implement it.</li>
     * </ol>
     */
    @Scheduled(fixedDelayString = "${minipay.webhook.poll-ms}")
    public void poll() {
        log.trace("WebhookDispatcher.poll is not implemented yet (url={}, maxAttempts={}, backoff={}s)",
                webhookUrl, maxAttempts, baseBackoffSeconds);
    }
}
