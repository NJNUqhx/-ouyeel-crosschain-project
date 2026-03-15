package com.ouyeel.bcp.cross.evidence.application.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "retry")
public class BlockchainRetryConfig {

    // 重试队列前缀
    private String retryQueuePrefix = "retryQueue:";

    // 应用ID
    @Value("#{applicationID}")
    private String applicationID;

    // 死信队列名称
    private String deadLetterQueue = "deadLetterQueue";

    // 默认分片数量
    private int defaultShardCount = 4;

    // 批量处理任务数量
    private int batchSize = 10;

    // 是否持久化到数据库
    private boolean persistToDB = true;

    // 最大重试时间（小时）
    private int maxRetryHours = 48;

    // 死信队列清理间隔（毫秒）
    private long deadLetterCleanInterval = 36000000; // 10小时

    // 基础退避时间（秒）
    private long baseRetryIntervalSeconds = 20;  // 默认20秒

    // 最大重试间隔（秒）
    private long maxRetryIntervalSeconds = 1800; // 默认30分钟

    // getter和setter方法
    public String getRetryQueuePrefix() {
        return applicationID + retryQueuePrefix;
    }

    public void setRetryQueuePrefix(String retryQueuePrefix) {
        this.retryQueuePrefix = retryQueuePrefix;
    }

    public String getDeadLetterQueue() {
        return deadLetterQueue;
    }

    public void setDeadLetterQueue(String deadLetterQueue) {
        this.deadLetterQueue = deadLetterQueue;
    }

    public int getDefaultShardCount() {
        return defaultShardCount;
    }

    public void setDefaultShardCount(int defaultShardCount) {
        this.defaultShardCount = defaultShardCount;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public boolean isPersistToDB() {
        return persistToDB;
    }

    public void setPersistToDB(boolean persistToDB) {
        this.persistToDB = persistToDB;
    }

    public int getMaxRetryHours() {
        return maxRetryHours;
    }

    public void setMaxRetryHours(int maxRetryHours) {
        this.maxRetryHours = maxRetryHours;
    }

    public long getDeadLetterCleanInterval() {
        return deadLetterCleanInterval;
    }

    public void setDeadLetterCleanInterval(long deadLetterCleanInterval) {
        this.deadLetterCleanInterval = deadLetterCleanInterval;
    }


    public long getBaseRetryIntervalSeconds() {
        return baseRetryIntervalSeconds;
    }

    public void setBaseRetryIntervalSeconds(long baseRetryIntervalSeconds) {
        this.baseRetryIntervalSeconds = baseRetryIntervalSeconds;
    }

    public long getMaxRetryIntervalSeconds() {
        return maxRetryIntervalSeconds;
    }

    public void setMaxRetryIntervalSeconds(long maxRetryIntervalSeconds) {
        this.maxRetryIntervalSeconds = maxRetryIntervalSeconds;
    }
}