package com.ouyeel.bcp.cross.router.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 线程池配置
 */
@Configuration
@EnableAsync
public class AsyncTaskThreadPoolConfig {

    @Value("${async.task.executor.core-pool-size:16}")
    private int corePoolSize;

    @Value("${async.task.executor.max-pool-size:32}")
    private int maxPoolSize;

    @Value("${async.task.executor.queue-capacity:5000}")
    private int queueCapacity;


    @Bean(name = "taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("AsyncTask-");
        executor.setKeepAliveSeconds(60);
        executor.initialize();
        return executor;
    }
}