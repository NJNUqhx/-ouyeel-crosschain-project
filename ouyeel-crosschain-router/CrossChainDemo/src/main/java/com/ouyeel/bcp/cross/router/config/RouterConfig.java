package com.ouyeel.bcp.cross.router.config;

import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * 路由层配置
 */
@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "router")
public class RouterConfig {

    private static final Logger log = LoggerFactory.getLogger(RouterConfig.class);

    private Boolean signatureValidation;

    private Boolean accountSignatureValidation;
    private Boolean primaryAccountAccessValidation;
    private Boolean secondaryAccountRoleValidation;
    private Boolean mockFailure;

    // 超时配置（单位：秒）
    private Integer timeoutSendTransaction;
    private Integer timeoutCall;


    /**
     * 应用启动时打印配置信息
     */
    @PostConstruct
    public void init() {
        log.info("========== 路由层配置信息 ==========");
        log.info("[RouterConfig] 签名验证: {}", signatureValidation);
        log.info("[RouterConfig] 一级账户访问权限验证: {}", primaryAccountAccessValidation);
        log.info("[RouterConfig] 二级账户执行权限验证: {}", secondaryAccountRoleValidation);
        log.info("[RouterConfig] 路由层模拟测试: {}", mockFailure);
        log.info("[RouterConfig] sendTransaction 超时时间: {} 秒", getTimeoutSendTransaction());
        log.info("[RouterConfig] call 超时时间: {} 秒", getTimeoutCall());
        log.info("========================================");
    }
}