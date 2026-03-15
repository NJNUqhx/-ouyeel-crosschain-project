package com.ouyeel.bcp.cross.evidence.application.task.entity;


import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;

import java.io.Serializable;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "subscribe_request")
public class CallRequestEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "INT AUTO_INCREMENT COMMENT '自增主键ID'")
    private Integer id;

    @Column(name = "path", nullable = false, columnDefinition = "VARCHAR(255) COMMENT '链资源路径'")
    private String path;

    @Column(name = "request_data", nullable = false,columnDefinition = "JSON COMMENT '订阅通知请求数据(JSON格式)'")
    private String requestData; // 改为String存储JSON

    @Column(name = "create_time", nullable = false, updatable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'")
    private LocalDateTime createTime;

    @Column(name = "create_user", nullable = false, columnDefinition = "VARCHAR(128) COMMENT '订阅用户'")
    private String createUser;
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

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    // Getter & Setter (建议使用Lombok @Data)
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getRequestData() {
        return requestData;
    }

    public void setRequestData(String requestData) {
        this.requestData = requestData;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
}