package com.ouyeel.bcp.cross.evidence.application.task.entity;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;

import java.io.Serializable;
import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_response")
public class CallResponseEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "INT AUTO_INCREMENT COMMENT '自增主键ID'")
    private Integer id;

    @Column(name = "request_id", columnDefinition = "INT COMMENT '订阅请求编号'")
    private Integer requestId;

    @Column(name = "path", nullable = false, columnDefinition = "VARCHAR(255) COMMENT '链资源路径'")
    private String path;

    @Column(name = "response_data",nullable = false, columnDefinition = "JSON COMMENT '订阅通知响应数据(JSON格式)'")
    private String responseData; // 改为String存储JSON

    @Column(name = "callback_url", nullable = false, columnDefinition = "VARCHAR(256) COMMENT '回调地址'")
    private String callBackUrl;

    @Column(name = "create_time", nullable = false, updatable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'")
    private LocalDateTime createTime;

    @Column(name = "update_time", nullable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'")
    private LocalDateTime updateTime;

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
    }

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

    public String getCallBackUrl() {
        return callBackUrl;
    }

    public void setCallBackUrl(String callBackUrl) {
        this.callBackUrl = callBackUrl;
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

    public String getResponseData() {
        return responseData;
    }

    public void setResponseData(String responseData) {
        this.responseData = responseData;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
}