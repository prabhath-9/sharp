package com.sharp.config;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Thread pool backing {@code @Async} work (notifications, audit logging, report
 * generation). Backed by an {@link java.util.concurrent.ExecutorService}.
 */
@Configuration
public class AsyncConfig {

    @Bean(name = "sharpTaskExecutor")
    public Executor sharpTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("sharp-async-");
        executor.initialize();
        return executor;
    }
}
