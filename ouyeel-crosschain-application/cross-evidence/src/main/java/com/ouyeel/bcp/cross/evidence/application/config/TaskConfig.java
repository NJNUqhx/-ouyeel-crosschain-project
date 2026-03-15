package com.ouyeel.bcp.cross.evidence.application.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "task")
public class TaskConfig {
    private int resultSendInterval = 10000; // 默认10秒
    private int callTaskExecuteInterval = 10000; // 默认10秒
    private int resultSendMaxRetentionHours = 24; // 默认24小时

    // 使用短横线命名法的getter和setter，匹配application.properties中的配置项名称

    // 原始的getter和setter，用于Java代码中访问
    public int getResultSendInterval() {
        return resultSendInterval;
    }

    public void setResultSendInterval(int resultSendInterval) {
        this.resultSendInterval = resultSendInterval;
    }

    public int getCallTaskExecuteInterval() {
        return callTaskExecuteInterval;
    }

    public void setCallTaskExecuteInterval(int callTaskExecuteInterval) {
        this.callTaskExecuteInterval = callTaskExecuteInterval;
    }

    public int getResultSendMaxRetentionHours() {
        return resultSendMaxRetentionHours;
    }

    public void setResultSendMaxRetentionHours(int resultSendMaxRetentionHours) {
        this.resultSendMaxRetentionHours = resultSendMaxRetentionHours;
    }

    // 使用短横线命名法的getter和setter，匹配application.properties中的配置项名称
    public int getResult_send_interval() {
        return resultSendInterval;
    }

    public void setResult_send_interval(int resultSendInterval) {
        this.resultSendInterval = resultSendInterval;
    }

    public int getCall_task_execute_interval() {
        return callTaskExecuteInterval;
    }

    public void setCall_task_execute_interval(int callTaskExecuteInterval) {
        this.callTaskExecuteInterval = callTaskExecuteInterval;
    }
}
