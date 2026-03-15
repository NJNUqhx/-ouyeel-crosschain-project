package com.ouyeel.bcp.cross.evidence.application.retry;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncTransaction;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.query.criteria.internal.expression.function.AggregationFunction;

import javax.persistence.Column;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChainRetryTask implements Serializable {
    private int id;
    private String taskId;                // 任务ID，用于唯一标识
    private AsyncTransaction transaction;     // 上链数据
    private int retryCount;              // 重试次数
    private LocalDateTime createTime;    // 任务创建时间
    private LocalDateTime updateTime;    // 任务更新时间
    private LocalDateTime lastRetryTime; // 最近一次重试时间
    private LocalDateTime nextRetryTime; // 下一次重试时间（用于指数退避）
    // 构造函数：初始化任务
    public ChainRetryTask(String taskId, AsyncTransaction tx) {
        this.taskId = taskId;
        this.transaction = tx;
        this.retryCount = 0;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        this.lastRetryTime = LocalDateTime.now();
        this.nextRetryTime = LocalDateTime.now();
    }

    // 指数退避基础时间（单位：秒）
    private static volatile long BaseRetryIntervalSeconds = 20;

    // 最大重试间隔（单位：秒）
    private static volatile long MaxRetryIntervalSeconds = 1800;

    // 计算达到最大重试间隔所需的重试次数
    private static volatile int MAX_BACKOFF_RETRIES = calculateMaxBackoffRetries();
    // 最大重试时间（单位：小时）
    private static volatile long MAX_RETRY_HOURS = 48; // 48小时

    // 设置最大重试时间
    public static synchronized void setMaxRetryHours(long hours) {
        MAX_RETRY_HOURS = hours;
    }

    // 添加静态setter方法
    public static synchronized void setRetryIntervals(long baseInterval, long maxInterval) {
        BaseRetryIntervalSeconds = baseInterval;
        MaxRetryIntervalSeconds = maxInterval;
        MAX_BACKOFF_RETRIES = calculateMaxBackoffRetries();
    }
    /**
     * 计算达到最大重试间隔所需的最小重试次数。
     * 返回满足 BASE_RETRY_INTERVAL_SECONDS * 2^retryCount >= MAX_RETRY_INTERVAL_SECONDS 的最小 retryCount。
     * 使用整数运算和位操作优化计算。
     * @return 最小重试次数
     * @throws IllegalStateException 如果重试间隔参数无效
     */
    private static int calculateMaxBackoffRetries() {
        // 参数验证
        if (BaseRetryIntervalSeconds <= 0) {
            throw new IllegalStateException("Base retry interval must be positive");
        }
        if (MaxRetryIntervalSeconds <= BaseRetryIntervalSeconds) {
            throw new IllegalStateException("Max retry interval must be greater than base interval");
        }

        // 使用向上取整避免精度丢失
        long ratio = (MaxRetryIntervalSeconds + BaseRetryIntervalSeconds - 1) / BaseRetryIntervalSeconds;

        // 检查比率是否过大
        if (ratio > (1L << 62)) {
            throw new IllegalStateException("Ratio too large for backoff calculation");
        }

        // 使用高效的log2计算
        int maxRetries = 63 - Long.numberOfLeadingZeros(ratio);
        if ((1L << maxRetries) > ratio) {
            maxRetries--;
        }

        // 确保非负
        return Math.max(0, maxRetries);
    }

    // 计算下一次重试时间（指数退避）
    public void calculateNextRetryTime() {
        long intervalSeconds = retryCount >= MAX_BACKOFF_RETRIES ? MaxRetryIntervalSeconds : BaseRetryIntervalSeconds * (long) Math.pow(2, retryCount);
        intervalSeconds = Math.min(intervalSeconds, MaxRetryIntervalSeconds); // 限制最大间隔
        this.nextRetryTime = LocalDateTime.now().plusSeconds(intervalSeconds);
    }



    // 检查任务是否过期（超过最大重试时间）
    public boolean isExpired() {
        LocalDateTime now = LocalDateTime.now();
        java.time.Duration duration = java.time.Duration.between(createTime, now);
        return duration.toHours() >= MAX_RETRY_HOURS;
    }
}