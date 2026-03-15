package com.ouyeel.bcp.cross.evidence.application.retry;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "chain_retry_task") // 明确指定表名
public class ChainRetryTaskEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "INT AUTO_INCREMENT COMMENT '自增主键ID'")
    private Integer id;

    @Column(name = "task_id", nullable = false, unique = true,
            columnDefinition = "VARCHAR(128) COMMENT '业务唯一任务ID'")
    private String taskId;

    @Column(name = "transaction",nullable = false, columnDefinition = "JSON COMMENT '上链数据，存储JSON格式的交易信息'")
    private String transaction;

    @Column(name = "retry_count", nullable = false,columnDefinition = "INT DEFAULT 0 COMMENT '重试次数'")
    private Integer retryCount = 0;

    @Column(name = "create_time", nullable = false, updatable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '任务创建时间'")
    private LocalDateTime createTime;

    @Column(name = "update_time", nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间'")
    private LocalDateTime updateTime;

    @Column(name = "last_retry_time", nullable = false,columnDefinition = "DATETIME COMMENT '最近一次重试时间'")
    private LocalDateTime lastRetryTime;

    @Column(name = "next_retry_time", nullable = false,columnDefinition = "DATETIME COMMENT '下一次重试时间（用于指数退避）'")
    private LocalDateTime nextRetryTime;


    // 添加JPA审计字段的预持久化和预更新处理
    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }

    // 构造方法
    public ChainRetryTaskEntity() {
    }

    public ChainRetryTaskEntity(String taskId, String transaction, int retryCount,LocalDateTime updateTime,
                                LocalDateTime createTime, LocalDateTime lastRetryTime,
                                LocalDateTime nextRetryTime) {
        this.taskId = taskId;
        this.transaction = transaction;
        this.retryCount = retryCount;
        this.updateTime = updateTime;
        this.createTime = createTime;
        this.lastRetryTime = lastRetryTime;
        this.nextRetryTime = nextRetryTime;
    }
    // 全参数构造方法（根据需要）
    public ChainRetryTaskEntity(int  id,String taskId, String transaction, int retryCount,LocalDateTime updateTime,
                                LocalDateTime createTime, LocalDateTime lastRetryTime,
                                LocalDateTime nextRetryTime) {
        this.id = id;
        this.taskId = taskId;
        this.transaction = transaction;
        this.retryCount = retryCount;
        this.updateTime = updateTime;
        this.createTime = createTime;
        this.lastRetryTime = lastRetryTime;
        this.nextRetryTime = nextRetryTime;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTransaction() {
        return transaction;
    }

    public void setTransaction(String transaction) {
        this.transaction = transaction;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public LocalDateTime getLastRetryTime() {
        return lastRetryTime;
    }

    public void setLastRetryTime(LocalDateTime lastRetryTime) {
        this.lastRetryTime = lastRetryTime;
    }

    public LocalDateTime getNextRetryTime() {
        return nextRetryTime;
    }

    public void setNextRetryTime(LocalDateTime nextRetryTime) {
        this.nextRetryTime = nextRetryTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
}