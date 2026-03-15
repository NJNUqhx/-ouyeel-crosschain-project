package com.ouyeel.bcp.cross.router.common.constants;


import lombok.Getter;

import java.io.Serializable;

@Getter
public enum Code implements Serializable {
    // 成功的状态码
    SUCCESS(200, "success"),
    // 账户管理操作成功的状态码
    ACCOUNT_MANAGER_SUCCESS(2000, "AccountManager success"),
    // 适配层失败 需要重试的状态码
    ADAPTER_ERROR_RETRY(4001, "Adapter error and need retry"),
    // 适配层失败 不需要重试的状态码
    ADAPTER_ERROR(4002, "Adapter error"),
    // 未定义的错误
    UNEXPECTED_ERROR(300, "Unexpected error"),


    // 账户管理 2000
    ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PUBKEY_DUPLICATE(2001, "Primary account public key duplication error"),
    ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PRIKEY_NULL(2001, "Primary account private key is null"),
    ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND(2001, "Primary account not found"),
    ACCOUNT_MANAGER_PRIMARY_ACCOUNT_INSERT_ERROR(2001, "Primary account insertion failed"),
    ACCOUNT_MANAGER_PRIMARY_ACCOUNT_DELETE_ERROR(2001, "Primary account deletion failed"),

    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_PUBKEY_NULL(2001, "Secondary account public key is null"),
    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_PUBKEY_DUPLICATE(2001, "Secondary account public key duplication error"),
    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND(2001, "Secondary account not found"),
    ACCOUNT_MANAGER_DEFAULT_SECONDARY_ACCOUNT_NOT_FOUND(2001, "Default secondary account not found"),
    ACCOUNT_MANAGER_DEFAULT_SECONDARY_ACCOUNT_ERROR(2001, "Default secondary account configuration error"),
    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_INSERT_ERROR(2001, "Secondary account insertion failed"),
    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_DELETE_ERROR(2001, "Secondary account deletion failed"),

    ACCOUNT_MANAGER_PRIMARY_SECONDARY_MAP_INSERT_ERROR(2001, "Primary-secondary mapping creation failed"),
    ACCOUNT_MANAGER_PRIMARY_SECONDARY_MAP_NOT_FOUND(2001, "Primary-secondary mapping not found"),

    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_ERROR(2001, "Secondary account role assignment error"),
    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_MODIFY_ERROR(2001, "Secondary account role modification failed"),

    ACCOUNT_MANAGER_SIGN_DATA_FAILED(2001, "Data signing operation failed"),
    ACCOUNT_MANAGER_VERIFY_SIGNATURE_FAILED(2001, "Signature verification failed"),
    ACCOUNT_REQUEST_SIGNATURE_VERIFICATION_FAILED(2001, "Account request signature validation failed"),

    ACCOUNT_MANAGER_ENCRYPT_PRIKEY_FAILED(2001, "Private key encryption failed"),
    ACCOUNT_MANAGER_DECRYPT_PRIKEY_FAILED(2001, "Private key decryption failed"),

    ACCOUNT_MANAGER_IDENTITY_CHAIN_ALREADY_EXISTS(2001, "Identity chain already exists"),
    ACCOUNT_MANAGER_IDENTITY_CHAIN_MAP_INSERT_ERROR(2001, "Identity chain mapping creation failed"),
    ACCOUNT_MANAGER_IDENTITY_CHAIN_MAP_DELETE_ERROR(2001, "Identity chain mapping deletion failed"),

    // 安全验证相关
    ACCOUNT_MANAGER_PRIMARY_ACCOUNT_IDENTITY_VALIDATION_FAILED(2001, "Primary account identity validation failed"),
    ACCOUNT_MANAGER_PRIMARY_ACCOUNT_ACCESS_VALIDATION_FAILED(2001, "Primary account access validation failed"),
    ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_VALIDATION_FAILED(2001, "Secondary account role validation failed"),

    // 加解密相关
    ACCOUNT_MANAGER_GENERATE_KEY_PAIR_FAILED(2001, "Key pair generation failed"),
    ACCOUNT_MANAGER_ENCRYPT_DATA_FAILED(2001, "Data encryption failed"),
    ACCOUNT_MANAGER_DECRYPT_DATA_FAILED(2001, "Data decryption failed"),

    // 请求体相关
    ACCOUNT_REQUEST_SENDER_NULL(2001, "AccountRequest sender null"),
    ACCOUNT_REQUEST_ARGS_ERROR(2001, "AccountRequest args error"),
    ACCOUNT_REQUEST_TYPE_ERROR(2001, "AccountRequest type error"),
    ACCOUNT_REQUEST_METHOD_ERROR(2001, "AccountRequest method error"),

    //-------------------------------------------------------------------------------
    // 路由层 3000
    PARAMS_VALIDATE_FAIL(3001, "Parameter validation failed"),
    ROUTER_SDK_ERROR(3001, "Router sdk error"),
    // ROUTER_TIME_OUT 修改成需要重试
    ROUTER_TIME_OUT(ADAPTER_ERROR_RETRY.getCode(), "Router time out"),
    CHAIN_NOT_FOUND(3001, "Chain not found"),
    PLUGIN_NOT_FOUND(3001, "Plugin not found"),
    OBJECT_NOT_INSTANCEOF_CROSSCHAINSIGN(3001, "Object not instance of CrossChainSign"),


    //--------------------------------------------------------------------
    // 适配层 4002
    // 数据库连接相关 -> 修成成需要重试
    ADAPTER_MYSQL_CONNECTION_FAILED(ADAPTER_ERROR_RETRY.getCode(), "MySQL connection failed"),
    ADAPTER_SQLCITA_CONNECTION_FAILED(ADAPTER_ERROR_RETRY.getCode(), "SQLCita connection failed"),
    ADAPTER_DRIVER_INIT_ERROR(4002, "Driver initialization failed"),

    // 配置相关
    ADAPTER_CONFIG_FILE_NOT_FOUND(4002, "Configuration file not found"),
    ADAPTER_PROPERTY_INIT_FAILED(4002, "Property init failed"),

    // 方法/参数校验相关
    ADAPTER_METHOD_NOT_FOUND(4002, "Contract method not found"),
    ADAPTER_TYPE_NOT_FOUND(4002, "Data type not found"),
    ADAPTER_JSON_PARSE_ERROR(4002, "BusinessData parsing error"),

    // 参数数据校验
    ADAPTER_EVIDENCE_ARGS_ERROR(4002, "Evidence arguments validation error"),
    ADAPTER_RESULT_SIZE_ERROR(4002, "Evidence result size error"),
    ADAPTER_TRANSACTION_ARGS_ERROR(4002, "Transaction arguments validation error"),
    ADAPTER_CALLREQUEST_ARGS_ERROR(4002, "Call request arguments validation error"),
    ADAPTER_BUSINESS_TYPE_NOT_FOUND(4002, "Business type not found"),

    // SQL 操作相关
    ADAPTER_SQLUPDATE_EXECUTE_ERROR(4002, "SQL update execution failed"),
    ADAPTER_SQLQUERY_EXECUTE_ERROR(4002, "SQL query execution failed"),

    // 数据转换相关
    ADAPTER_OBJECT_TO_BYTEARRAY_FAILED(4002, "Object serialization failed"),
    ADAPTER_BYTEARRAY_TO_OBJECT_FAILED(4002, "Byte array deserialization failed"),

    // 链上操作相关
    ADAPTER_ON_CHAIN_FAILED(4001, "On-chain operation failed"),
    ADAPTER_SYNC_EVIDENCE_FAILED(4001, "Sync evidence failed");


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
