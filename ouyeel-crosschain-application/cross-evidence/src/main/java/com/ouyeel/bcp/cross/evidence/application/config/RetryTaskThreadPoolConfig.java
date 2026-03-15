package com.ouyeel.bcp.cross.evidence.application.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
class RetryTaskThreadPoolConfig {

    @Value("${retry.executor.core-pool-size:8}")
    private int corePoolSize;

    @Bean(name = "retryTaskExecutor")
    public Executor retryTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(corePoolSize);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("RetryTask-");
        executor.initialize();
        return executor;
    }
}