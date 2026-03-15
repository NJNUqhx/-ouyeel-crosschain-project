/*
 Navicat Premium Data Transfer

 Source Server         : 123.56.0.32
 Source Server Type    : MySQL
 Source Server Version : 80036
 Source Host           : 123.56.0.32:3306
 Source Schema         : dasfaa

 Target Server Type    : MySQL
 Target Server Version : 80036
 File Encoding         : 65001

 Date: 05/06/2025 19:59:14
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for carbon_tag
-- ----------------------------
DROP TABLE IF EXISTS `carbon_tag`;
CREATE TABLE `carbon_tag`
(
    `REC_ID`                  int(0)                                                        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `SYSTEM_ID`               varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '系统id',
    `REQUEST_SN`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '请求编号',
    `INVOKE_TIME`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '调用时间',
    `BUSINESS_ID`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '业务编号',
    `CALLBACK_URL`            varchar(150) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL     DEFAULT NULL COMMENT '回调地址',
    `KEY_ID`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '秘钥id',
    `ACCOUNT_ID`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '账户id',
    `TX_HASH`                 varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL     DEFAULT NULL COMMENT '交易hash',
    `ON_CHAIN`                int(0)                                                        NULL     DEFAULT NULL COMMENT '是否上链，0：未上链；1：已上链；',
    `CONTRACT_ADDRESS`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '合约地址',
    `BLOCK_HEIGHT`            varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '块高',
    `BLOCK_TIME`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '上链时间 时间戳',
    `REC_CREATE_TIME`         datetime(0)                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `REC_UPDATE_TIME`         datetime(0)                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
    `ACCOUNTING_DATE_START`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DECLARATION_UNITY`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `REPORT_STUBS_BLOCKTIME`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `ATTACHMENT_UID`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `CERTIFICATION_AUTHORITY` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DATA_STUBS_TXHASH_PJ`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DATA_REVIEWER`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `COMPANY_NAME`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `TAG_HOLDER`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `CREATE_USER_UID`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `PRODUCTION_TYPE`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DATA_STUBS_TXHASH`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `CERTIFICATION_LOGO_UID`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `REMARK`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DELETE_TOKEN`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `REPORT_STUBS_TXHASH`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `TYPE`                    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `PRODUCT_NAME`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `COVER_UID`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `UID`                     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `QR_CODE_ATTACHMENT_ID`   int(0)                                                        NULL     DEFAULT NULL,
    `IS_DELETED`              int(0)                                                        NULL     DEFAULT NULL,
    `TENANT_UID`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `VERSION_NO`              int(0)                                                        NULL     DEFAULT NULL,
    `SYSTEM_BOUNDARY`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `EXT_ID`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DELETE_USER_UID`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `PRODUCTION_PROCESS`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `RELEASE_DATE`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `CERTIFICATION_NUMBER`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DATA_OPERATOR`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `UPDATE_TIME`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `TAG_NO`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `UPDATE_USER_UID`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `PRODUCTION_PLACE`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `GWP100`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `GWP100_UNIT`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `CONSULT_UNIT`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `ACCOUNTING_DATE_END`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `DATA_SOURCE`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `EFFECTIVE_DATE`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `ID`                      int(0)                                                        NULL     DEFAULT NULL,
    `CREATE_TIME`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL,
    `TAG_STATUS`              int(0)                                                        NULL     DEFAULT NULL,
    PRIMARY KEY (`REC_ID`) USING BTREE,
    UNIQUE INDEX `uk_txHash` (`TX_HASH`) USING BTREE,
    INDEX `idx_requestSn` (`SYSTEM_ID`, `REQUEST_SN`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  CHARACTER SET = utf8mb3
  COLLATE = utf8mb3_general_ci COMMENT = '碳足迹表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for carbon_tag_wrapped
-- ----------------------------
DROP TABLE IF EXISTS `carbon_tag_wrapped`;
CREATE TABLE `carbon_tag_wrapped`
(
    `REC_ID`           int(0)                                                        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `SYSTEM_ID`        varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '系统id',
    `REQUEST_SN`       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '请求编号',
    `INVOKE_TIME`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '调用时间',
    `BUSINESS_ID`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '业务编号',
    `CALLBACK_URL`     varchar(150) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL     DEFAULT NULL COMMENT '回调地址',
    `KEY_ID`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '秘钥id',
    `ACCOUNT_ID`       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '账户id',
    `TX_HASH`          varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL     DEFAULT NULL COMMENT '交易hash',
    `ON_CHAIN`         int(0)                                                        NULL     DEFAULT NULL COMMENT '是否上链，0：未上链；1：已上链；',
    `CONTRACT_ADDRESS` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '合约地址',
    `BLOCK_HEIGHT`     varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '块高',
    `BLOCK_TIME`       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci  NULL     DEFAULT NULL COMMENT '上链时间 时间戳',
    `REC_CREATE_TIME`  datetime(0)                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `REC_UPDATE_TIME`  datetime(0)                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
    `BUSINESS_DATA`    json                                                          NOT NULL COMMENT '业务数据',
    PRIMARY KEY (`REC_ID`) USING BTREE,
    UNIQUE INDEX `uk_txHash` (`TX_HASH`) USING BTREE,
    INDEX `idx_requestSn` (`SYSTEM_ID`, `REQUEST_SN`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  CHARACTER SET = utf8mb3
  COLLATE = utf8mb3_general_ci COMMENT = '碳足迹表'
  ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for check_retry
-- ----------------------------
DROP TABLE IF EXISTS `check_retry`;
CREATE TABLE `check_retry`
(
    `ID`              bigint(0)                                                    NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `SYSTEM_ID`       varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL     DEFAULT NULL COMMENT '系统ID',
    `SQLSTMT`         text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin               NULL,
    `SC_IDENTIFIER`   varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin        NULL     DEFAULT NULL,
    `REC_CREATE_TIME` datetime(0)                                                  NULL     DEFAULT CURRENT_TIMESTAMP,
    `CREATE_TIME`     datetime(0)                                                  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
    `UPDATE_TIME`     datetime(0)                                                  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    `CREATE_USER`     varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL     DEFAULT NULL COMMENT '创建者',
    `UPDATE_USER`     varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL     DEFAULT NULL COMMENT '更新者',
    `REQUEST_SN`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin       NULL     DEFAULT NULL COMMENT '请求业务号',
    PRIMARY KEY (`ID`) USING BTREE,
    UNIQUE INDEX `REQUEST_SN_SYSTEM_ID` (`REQUEST_SN`, `SYSTEM_ID`) USING BTREE,
    INDEX `REC_CREATE_TIME` (`REC_CREATE_TIME`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb3
  COLLATE = utf8mb3_bin
  ROW_FORMAT = Compact;

SET FOREIGN_KEY_CHECKS = 1;
