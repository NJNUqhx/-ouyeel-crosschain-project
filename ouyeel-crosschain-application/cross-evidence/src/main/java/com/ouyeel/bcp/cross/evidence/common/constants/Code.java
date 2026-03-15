package com.ouyeel.bcp.cross.evidence.common.constants;


import lombok.Getter;

import java.io.Serializable;

@Getter
public enum Code implements Serializable {
    // 成功的状态码
    SUCCESS(200, "Success"),
    // 账户管理操作成功的状态码
    ACCOUNT_MANAGER_SUCCESS(2000, "AccountManager success"),
    // 路由层成功的状态码，表示请求已经发送到路由层，等待后续处理
    ROUTER_SUCCESS(3000, "Router success"),
    // 适配层失败 需要重试的状态码
    ADAPTER_ERROR_RETRY(4001, "Adapter error and need retry"),
    // 适配层失败 不需要重试的状态码
    ADAPTER_ERROR(4002, "Adapter error"),
    // 未定义的错误
    UNEXPECTED_ERROR(300, "Unexpected error"),


    // 账户管理错误
    ACCOUNT_MANAGER_SIGN_DATA_FAILED(2001, "Data signing operation failed"),
    ACCOUNT_MANAGER_VERIFY_SIGNATURE_FAILED(2001, "Signature verification failed"),
    ACCOUNT_REQUEST_SIGNATURE_VERIFICATION_FAILED(2001, "Account request signature validation failed"),
    ACCOUNT_MANAGER_GENERATE_KEY_PAIR_FAILED(2001, "Key pair generation failed"),
    ACCOUNT_MANAGER_ENCRYPT_DATA_FAILED(2001, "Data encryption failed"),
    ACCOUNT_MANAGER_DECRYPT_DATA_FAILED(2001, "Data decryption failed"),
    ACCOUNTSDK_SEND_ACCOUNT_REQUEST_ERROR(2001, "AccountSDK send account request failed"),
    ACCOUNTSDK_VALIDATE_ACCOUNT_REQUEST_ERROR(2001, "AccountSDK validate account request failed"),
    ACCOUNTSDK_ENCRYPT_DATA_FAILED(2001, "AccountSDK encrypt data failed"),


    // 应用层错误 5000
    // 核心操作错误（5001）
    APPLICATION_ENCRYPT_ERROR(5001, "Data encryption failure"),
    APPLICATION_JSON_PROCESSING_ERROR(5001, "JSON serialization/deserialization failure"),
    APPLICATION_PARAMS_VALIDATE_FAIL(5001, "Parameter validation failure"),
    APPLICATION_NONCE_REPEATED(5001, "Nonce reuse detected"),
    APPLICATION_SDK_ERROR(5001, "SDK integration error"),

    // 网络通信错误（5001）
    APPLICATION_HTTP_REQUEST_ERROR(5001, "HTTP API communication failure"),
    APPLICATION_SEND_RECEIPT_ERROR(5001, "Transaction receipt delivery failure"),
    APPLICATION_SEND_CALLRESPONSE_ERROR(5001, "Call response delivery failure"),
    APPLICATION_SYNC_EVIDENCE_REQUEST_ERROR(5001, "Evidence synchronization failure"),

    // 重试机制错误（5001）
    APPLICATION_RETRY_TASK_EXPIRED(5001, "Retry task TTL expiration"),
    APPLICATION_RETRY_TASK_FAILED(5001, "Retry task execution failure"),
    APPLICATION_CHAIN_RETRYING(5001, "Blockchain operation retry in progress"),

    // 订阅服务错误（3001）
    APPLICATION_DUPLICATE_SUBSCRIBE(3001, "Duplicate subscription detected"),
    APPLICATION_SUBSCRIBE_TASK_NOT_EXISTS(3001, "Subscription task not registered"),

    // 系统级错误（5001）
    APPLICATION_EXECUTE_CALL_FAILED(5001, "Contract call execution failure"),
    APPLICATION_ERROR(5001, "Critical system error"),

    // 路由层 30000-39999
    ROUTER_SDK_ERROR(3001, "Router sdk error"),
    OBJECT_NOT_INSTANCEOF_CROSSCHAINSIGN(3001, "Object not instance of CrossChainSign"),;

    // 获取状态码
    private final int code;
    // 获取状态信息
    private final String message;

    // 构造方法
    Code(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
