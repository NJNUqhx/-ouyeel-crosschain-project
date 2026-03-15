package com.ouyeel.bcp.cross.router.adapter.sqlcita.utils;

import com.ouyeel.bcp.cross.router.model.Evidence;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.stream.Collectors;

public class SQLUtil {

    /**
     * 多链路由上链 的 SQL语句
     * @param info
     * @param pubKey
     * @param priKey
     * @param evidence
     * @return
     */
    public static String createEvidenceSQL(EvidenceInfo info, String pubKey, String priKey, Evidence evidence){
        return createEvidenceSQL(info.getTableName(), pubKey, priKey, evidence);
    }


    /**
     * 多链路由上链 的 SQL语句
     *
     * @param table    表格
     * @param priKey   私钥
     * @param pubKey   公钥
     * @param evidence 单据
     * @return sql
     */
    public static String createEvidenceSQL(String table, String pubKey, String priKey, Evidence evidence) {

        String systemId = evidence.getSystemId();
        String requestSn = evidence.getRequestSn();
        String businessType = evidence.getBusinessType();
        String businessId = evidence.getBusinessId();
        String businessFlowId = evidence.getBusinessFlowId();
        String requestTime = evidence.getRequestTime();
        String pubInfo = evidence.getBusinessData();

        String callbackUrl = "CALLBACK_URL";
        String keyId = "KEY_ID";
        String accountId = "ACCOUNT_ID";
        String sm4Key = "3def184ad8f4755ff269862ea77393dd";
        String sm4Iv = "3def184ad8f4755ff269862ea77393dd";
        String dataInfo = "";

        // 构建 SQLUtil 语句
        String sql = String.format(
                "INSERT INTO %s (SYSTEM_ID, REQUEST_SN, REQUEST_TIME, BUSINESS_ID, BUSINESS_FLOW_ID, CALLBACK_URL, KEY_ID, ACCOUNT_ID, DATA_INFO, SM4_KEY, SM4_IV, PRI_KEY, PUB_KEY, PUB_INFO) " +
                        "VALUES ('%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s')",
                table,
                systemId,
                requestSn,
                requestTime,
                businessId,
                businessFlowId,
                callbackUrl,
                keyId,
                accountId,
                escapeSingleQuotes(dataInfo),
                sm4Key,
                sm4Iv,
                priKey,
                pubKey,
                pubInfo
        );

        return sql;
    }

    /**
     * 查询单据的回执 SQL
     * @param info
     * @param evidence
     * @return
     */
    public static String queryEvidenceReceiptSQL(EvidenceInfo info, Evidence evidence){
        return queryEvidenceReceiptSQL(info.getTableName(), evidence);
    }

    /**
     * 查询单据的回执 SQL
     *
     * @param table    表格
     * @param evidence 单据
     * @return sql
     */
    public static String queryEvidenceReceiptSQL(String table, Evidence evidence) {
        String systemId = evidence.getSystemId();
        String requestSn = evidence.getRequestSn();
        return String.format(
                "SELECT TX_HASH, BLOCK_HEIGHT, BLOCK_TIME FROM %s WHERE SYSTEM_ID = '%s' AND REQUEST_SN = '%s' AND ON_CHAIN = 1;",
                table,
                systemId,
                requestSn
        );
    }

    /**
     * 多链路由查询
     * @param info
     * @param systemId
     * @param requestSn
     * @return
     */
    public static String queryEvidenceSQL(EvidenceInfo info, String systemId, String requestSn) {
        String table = info.getTableName();
        String dataInfo = info.getDataInfo().stream().collect(Collectors.joining(", ", "", ""));
        return String.format(
                "SELECT SYSTEM_ID, REQUEST_SN, BUSINESS_ID, BUSINESS_FLOW_ID, REQUEST_TIME, TX_HASH, BLOCK_HEIGHT, BLOCK_TIME, %s FROM %s WHERE SYSTEM_ID = '%s' AND REQUEST_SN = '%s' AND ON_CHAIN = 1;",
                dataInfo,
                table,
                systemId,
                requestSn
        );
    }


    /**
     * 查询单据是否存在
     *
     * @param evidence 单据
     * @param table    表明
     * @return 构造的SQL语句
     */
    public static String queryEvidenceExistsSQL(Evidence evidence, String table) {
        String systemId = evidence.getSystemId();
        String requestSn = evidence.getRequestSn();
        return String.format(
                "SELECT SYSTEM_ID, REQUEST_SN FROM %s WHERE SYSTEM_ID = '%s' AND REQUEST_SN = '%s' AND ON_CHAIN = 1;",
                table,
                systemId,
                requestSn
        );
    }


    /**
     * 注册查询
     * 查询一定时间内的单据
     * @param info
     * @param startTimestamp 开始时间戳
     * @param endTimestamp 结束时间戳
     * @return
     */
    public static String queryEvidenceInTimeRangeSQL(EvidenceInfo info, String startTimestamp, String endTimestamp) {
        String table = info.getTableName();
        String dataInfo = info.getDataInfo().stream().collect(Collectors.joining(", ", "", ""));
        return String.format(
                "SELECT SYSTEM_ID, REQUEST_SN, BUSINESS_ID, BUSINESS_FLOW_ID, REQUEST_TIME, TX_HASH, BLOCK_HEIGHT, BLOCK_TIME, %s FROM %s WHERE BLOCK_TIME >= '%s' AND BLOCK_TIME <= '%s' AND ON_CHAIN = 1;",
                dataInfo,
                table,
                startTimestamp,
                endTimestamp
        );
    }

    public static String formatTimestamp(Timestamp timestamp) {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(timestamp);
    }

    public static String escapeSingleQuotes(String str) {
        return str.replace("'", "''");
    }

    public static String readSqlFromFile(String filePath) {
        StringBuilder sqlBuilder = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(new File(filePath)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sqlBuilder.append(line).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

        // 去掉最后一行的换行符
        if (sqlBuilder.length() > 0 && sqlBuilder.charAt(sqlBuilder.length() - 1) == '\n') {
            sqlBuilder.setLength(sqlBuilder.length() - 1);
        }

        return sqlBuilder.toString();
    }
}
