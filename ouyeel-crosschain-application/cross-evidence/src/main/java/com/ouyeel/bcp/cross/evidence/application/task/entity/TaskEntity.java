package com.ouyeel.bcp.cross.evidence.application.task.entity;
import javax.persistence.Entity;
import javax.persistence.Id;

import java.io.Serializable;
import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "task")
public class TaskEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "INT AUTO_INCREMENT COMMENT '自增主键ID'")
    private Integer id;

    @Column(name = "task_id", nullable = false, unique = true,
            columnDefinition = "VARCHAR(128) COMMENT '任务ID'")
    private String taskId;

    @Column(name = "transaction",nullable = false, columnDefinition = "JSON COMMENT '上链数据，存储JSON格式的交易信息'")
    private String transaction; // 改为String存储JSON

    @Column(name = "task_type", nullable = false,columnDefinition = "VARCHAR(50) COMMENT '任务类型 CREATE_EVIDENCE/SYNC_EVIDENCE （上链/存证同步）'")
    private String taskType;

    @Column(name = "create_time", nullable = false, updatable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'")
    private LocalDateTime createTime;

    @Column(name = "update_time", nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'")
    private LocalDateTime updateTime;

    // JPA 生命周期回调
    @PrePersist
    protected void onCreate() {
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
        if (this.updateTime == null) {
            this.updateTime = LocalDateTime.now();
        }
    }

    public String getTransaction() {
        return transaction;
    }

    public void setTransaction(String transaction) {
        this.transaction = transaction;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }

    // Getter & Setter
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
}