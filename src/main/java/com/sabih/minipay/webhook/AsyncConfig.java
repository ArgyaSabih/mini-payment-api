package com.sabih.minipay.webhook;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class AsyncConfig {

    /**
     * One virtual thread per delivery. Webhook calls spend most of their time waiting on
     * the network, which is exactly the workload virtual threads (Java 21) are built for.
     * Be ready to explain when you would use a fixed thread pool instead.
     */
    @Bean(destroyMethod = "close")
    public ExecutorService webhookExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
