package com.ouyeel.bcp.cross.router.adapter.sqlcita.plugin;

import com.alibaba.fastjson.JSONObject;
import com.ouyeel.bcp.cross.router.adapter.base.Connection;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.*;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.model.Evidence;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import com.ouyeel.bcp.cross.router.utils.DatetimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.*;

import static com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.TransformUtil.byteArrayToObject;

@Slf4j
public class SQLCITAConnection implements Connection {
    private JdbcConn sqlcita;
    private Map<String, EvidenceInfo> businessTypeInfo;
    private ConnConfig sqlcitaConfig;

    /**
     * SQLCITA 固定 method 方法
     */
    private static final String SQLCITA_CREATE_EVIDENCE = "sqlcita_create_evidence";
    private static final String SQLCITA_SYNC_EVIDENCE = "sqlcita_sync_evidence";
    private static final String SQLCITA_QUERY_EVIDENCE = "sqlcita_query_evidence";
    private static final String SQLCITA_SUBSCRIBE_NOTIFICATION = "sqlcita_subscribe";


    /**
     * SQLCITA 参数个数
     */
    private static final int CREATE_EVIDENCE_ARGS_LENGTH = 7;
    private static final int CREATE_EVIDENCE_RESULT_LENGTH = 3;
    private static final int QUERY_EVIDENCE_ARGS_LENGTH = 3;
    private static final int QUERY_EVIDENCE_RESULT_LENGTH = 8;
    private static final int SYNC_EVIDENCE_ARGS_LENGTH = 7;
    private static final int SUBSCRIBE_NOTIFICATION_ARGS_LENGTH = 3;
    private static final int MAX_WAITING_TIME = 10;

    public SQLCITAConnection(Map<String, Object> properties) {
        init(properties);
    }

    /**
     * 初始化 sqlcita 连接信息
     *
     * @param properties 链的配置参数
     * @return
     */
    @Override
    public boolean init(Map<String, Object> properties) {
        if (properties == null) {
            throw new CrossChainRouterException(Code.ADAPTER_CONFIG_FILE_NOT_FOUND);
        }

        try {
            // 初始化业务单据信息
            Map<String, LinkedHashMap<String, Object>> table_map = (Map<String, LinkedHashMap<String, Object>>) properties.get("map");

            businessTypeInfo = new HashMap<>();
            for (String key : table_map.keySet()) {
                LinkedHashMap<String, Object> value = table_map.get(key);
                EvidenceInfo evidenceInfo = new EvidenceInfo((String) value.get("tableName"), (List<String>) value.get("dataInfo"));
                businessTypeInfo.put(key, evidenceInfo);
            }

            // 初始化 sqlcita 连接信息
            Map<String, String> sqlcita_map = (Map<String, String>) properties.get("sqlcita");
            this.sqlcitaConfig = new ConnConfig(sqlcita_map.get("host"), sqlcita_map.get("port"), sqlcita_map.get("database"), sqlcita_map.get("user"), sqlcita_map.get("password"));

        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ADAPTER_PROPERTY_INIT_FAILED);
        }

        try {
            sqlcita = new JdbcConn(this.sqlcitaConfig);
        } catch (SQLException sqlException) {
            // 抛出异常
            throw new CrossChainRouterException(Code.ADAPTER_SQLCITA_CONNECTION_FAILED);
        }
        return true;
    }


    @Override
    public void start() throws RuntimeException {

    }

    @Override
    public void stop() throws RuntimeException {

    }

    /**
     * sqlcita 执行
     *
     * @param path
     * @param type
     * @param data
     * @param callback
     */
    @Override
    public void asyncSend(String path, int type, byte[] data, Callback callback) {
        // 测试 sqlcita 连接
        getConnection();

        switch (type) {
            case TransactionConstant.Type.SEND_TRANSACTION: {
                SQLCITATransaction transaction = (SQLCITATransaction) byteArrayToObject(data);

                String method = transaction.getTransaction().getMethod();
                switch (method) {
                    case SQLCITAConnection.SQLCITA_CREATE_EVIDENCE: {
                        createEvidence(transaction, callback);
                        break;
                    }
                    case SQLCITAConnection.SQLCITA_SYNC_EVIDENCE: {
                        syncEvidence(transaction, callback);
                        break;
                    }
                    default: {
                        throw new CrossChainRouterException(Code.ADAPTER_METHOD_NOT_FOUND);
                    }
                }
                break;
            }

            case TransactionConstant.Type.CALL: {

                CallRequest callRequest = (CallRequest) byteArrayToObject(data);
                String method = callRequest.getMethod();

                if (method.isEmpty()) {
                    throw new CrossChainRouterException(Code.ADAPTER_METHOD_NOT_FOUND);
                }

                switch (method) {
                    case SQLCITAConnection.SQLCITA_QUERY_EVIDENCE:
                        queryEvidence(callRequest, callback);
                        break;
                    case SQLCITAConnection.SQLCITA_SUBSCRIBE_NOTIFICATION:
                        subscribeNotification(callRequest, callback);
                        break;

                    default: {
                        throw new CrossChainRouterException(Code.ADAPTER_METHOD_NOT_FOUND);
                    }

                }

                break;
            }

            default: {
                throw new CrossChainRouterException(Code.ADAPTER_TYPE_NOT_FOUND);
            }
        }
    }

    @Override
    public void subscribe(int var1, byte[] var2, Callback var3) {
    }

    /**
     * 测试连接语句
     */
    private static final String TRY_CONNECTION_SQL = "select 1;";

    /**
     * 在执行前测试连接是否成功
     * 失败则重新尝试连接获取
     */
    private void getConnection() {
        try {
            sqlcita.sqlQuery(TRY_CONNECTION_SQL);
        } catch (Exception e) {
            try {
                sqlcita = new JdbcConn(this.sqlcitaConfig);
            } catch (SQLException sqlException) {
                throw new CrossChainRouterException(Code.ADAPTER_SQLCITA_CONNECTION_FAILED);
            }
        }
    }

    /**
     * 多链路由上链
     *
     * @param sqlcitaTransaction 多链路由上链交易
     * @param callback           回调函数
     */
    public void createEvidence(SQLCITATransaction sqlcitaTransaction, Callback callback) {
        Transaction transaction = sqlcitaTransaction.getTransaction();
        String pubKey = sqlcitaTransaction.getPubKey();
        String priKey = sqlcitaTransaction.getPriKey();
        String[] args = transaction.getArgs();

        // 1. 检查单据参数是否正确
        if (args.length != CREATE_EVIDENCE_ARGS_LENGTH) {
            log.error("参数长度错误: {}", args.length);
            throw new CrossChainRouterException(Code.ADAPTER_EVIDENCE_ARGS_ERROR);
        }

        Evidence evidence = new Evidence(args[0], args[1], args[2], args[3], args[4], args[5], args[6]);


        // 检查业务类型是否存在
        if (!businessTypeInfo.containsKey(evidence.getBusinessType()))
            throw new CrossChainRouterException(Code.ADAPTER_BUSINESS_TYPE_NOT_FOUND);
        EvidenceInfo info = businessTypeInfo.get(evidence.getBusinessType());

        // 判断是否是包装类型
        if (info.getDataInfo().size() == 1 && info.getDataInfo().get(0).equals("BUSINESS_DATA")) {
            String businessData = evidence.getBusinessData();
            String wrappedBusinessData = "{\"BUSINESS_DATA\":" + businessData + "}";
            evidence.setBusinessData(wrappedBusinessData);
        }

        // 2. 构造插入单据的 SQL 语句
        String createEvidenceSQL = SQLUtil.createEvidenceSQL(info, pubKey, priKey, evidence);
        log.info("[适配层] 构造插入单据的 SQL 语句: {}", createEvidenceSQL);
        sqlcita.sqlUpdate(createEvidenceSQL);

        // 3. 轮询上链的交易哈希和存储块高
        String queryEvidenceReceiptSQL = SQLUtil.queryEvidenceReceiptSQL(info, evidence);
        log.info("[适配层] 构造查询单据回执的 SQL 语句: {}", queryEvidenceReceiptSQL);

        // 异步轮询上链
        pollEvidenceReceipt(queryEvidenceReceiptSQL, callback);
    }


    /**
     * 异步轮询回执
     *
     * @param queryEvidenceReceiptSQL
     * @param callback
     */
    @Async("taskExecutor")
    public void pollEvidenceReceipt(String queryEvidenceReceiptSQL, Callback callback) {
        try {
            // 统计执行时间
            SqlRes sqlRes = sqlcita.sqlQuery(queryEvidenceReceiptSQL);

            long startTime = System.currentTimeMillis();
            long maxWaitTime = MAX_WAITING_TIME * 1000; // 最大等待时间10秒（10000毫秒）

            // Thread.sleep(AsyncTaskThreadPoolConfig.minPollInterval);
            // 4. 轮询上链的交易哈希和存储块高
            while (sqlRes.getRecords().isEmpty()
                    && (System.currentTimeMillis() - startTime) < maxWaitTime) {
                sqlRes = sqlcita.sqlQuery(queryEvidenceReceiptSQL);

                // 轮询间隔
                // Thread.sleep(AsyncTaskThreadPoolConfig.pollInterval);
            }

            if (sqlRes.getRecords().isEmpty() || sqlRes.getRecords().get(0).size() != CREATE_EVIDENCE_RESULT_LENGTH) {
                // 上链失败，抛出异常
                throw new CrossChainRouterException(Code.ADAPTER_ON_CHAIN_FAILED);
            }

            double durationInSeconds = (System.currentTimeMillis() - startTime) / 1000.0; // 转换为秒

            // 5. 构造返回结果
            List<List<String>> records = sqlRes.getRecords();
            String txHash = records.get(0).get(0);
            String blockNumber = records.get(0).get(1);
            String blockTime = records.get(0).get(2);

            JSONObject jsonResult = new JSONObject();
            jsonResult.put("txHash", txHash);
            jsonResult.put("blockNumber", blockNumber);
            jsonResult.put("blockTime", blockTime);
            jsonResult.put("chainType", "SQLCITA");
            jsonResult.put("duration", durationInSeconds);
            String result = jsonResult.toString();

            log.info("[适配层] 多链路由上链结果: {}", result);

            // 6. 调用回调函数返回结果
            callback.onResponse(Code.SUCCESS.getCode(), Code.SUCCESS.getMessage(), result.getBytes(StandardCharsets.UTF_8));
        } catch (CrossChainRouterException e) {
            callback.onResponse(e.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            callback.onResponse(Code.UNEXPECTED_ERROR.getCode(), e.getMessage(), null);
        }
    }

    /**
     * 多链同步存证
     *
     * @param sqlcitaTransaction 多链同步存证交易
     * @param callback           回调函数
     */
    public void syncEvidence(SQLCITATransaction sqlcitaTransaction, Callback callback) {
        Transaction transaction = sqlcitaTransaction.getTransaction();
        String[] args = transaction.getArgs();
        String pubKey = sqlcitaTransaction.getPubKey();
        String priKey = sqlcitaTransaction.getPriKey();

        // 1. 检查单据参数是否正确
        if (args.length % SYNC_EVIDENCE_ARGS_LENGTH != 0 || args.length == 0) {
            throw new CrossChainRouterException(Code.ADAPTER_EVIDENCE_ARGS_ERROR);
        }

        // 2. 构造单据数组
        List<Evidence> evidenceList = new ArrayList<>();
        for (int i = 0; i < args.length; i += SYNC_EVIDENCE_ARGS_LENGTH) {
            Evidence evidence = new Evidence(args[i], args[i + 1], args[i + 2], args[i + 3], args[i + 4], args[i + 5], args[i + 6]);

            // 检查业务类型
            if (!businessTypeInfo.containsKey(evidence.getBusinessType()))
                throw new CrossChainRouterException(Code.ADAPTER_BUSINESS_TYPE_NOT_FOUND);

            // 判断是否是包装类型
            EvidenceInfo info = businessTypeInfo.get(evidence.getBusinessType());
            if (info.getDataInfo().size() == 1 && info.getDataInfo().get(0).equals("BUSINESS_DATA")) {
                String businessData = evidence.getBusinessData();
                String wrappedBusinessData = "{\"BUSINESS_DATA\":" + businessData + "}";
                evidence.setBusinessData(wrappedBusinessData);
            }

            evidenceList.add(evidence);
        }

        // 3. 批量构造插入语句和查询
        List<String> createEvidenceSQLList = new ArrayList<>();
        HashMap<String, String> queryEvidenceReceiptSQLMap = new HashMap<>();
        HashMap<String, JSONObject> receiptMap = new HashMap<>();

        for (Evidence evidence : evidenceList) {
            String table = businessTypeInfo.get(evidence.getBusinessType()).getTableName();

            // 检查单据是否重复
            // 不应该重复上链相同的单据
            // 防止重试队列重新上链
            if (!checkEvidenceDuplicate(evidence)) {
                String createEvidenceSQL = SQLUtil.createEvidenceSQL(table, pubKey, priKey, evidence);
                createEvidenceSQLList.add(createEvidenceSQL);
            }

            String queryEvidenceReceiptSQL = SQLUtil.queryEvidenceReceiptSQL(table, evidence);
            String uuId = evidence.getSystemId() + evidence.getRequestSn();
            queryEvidenceReceiptSQLMap.put(uuId, queryEvidenceReceiptSQL);
        }

        // 执行批量上链
        for (String sql : createEvidenceSQLList) sqlcita.sqlUpdate(sql);

        // 异步批量查询
        pollEvidenceListReceipt(queryEvidenceReceiptSQLMap, receiptMap, evidenceList, callback);
    }

    /**
     * 异步批量查询存证回执
     *
     * @param queryEvidenceReceiptSQLMap
     * @param receiptMap
     * @param evidenceList
     * @param callback
     */
    @Async("taskExecutor")
    public void pollEvidenceListReceipt(HashMap<String, String> queryEvidenceReceiptSQLMap, HashMap<String, JSONObject> receiptMap, List<Evidence> evidenceList, Callback callback) {
        try {
            // 执行批量查询并汇总答案
            long startTime = System.currentTimeMillis();
            long maxWaitTime = MAX_WAITING_TIME * 1000; // 最大等待时间10秒（10000毫秒）

            // Thread.sleep(AsyncTaskThreadPoolConfig.minPollInterval);

            while (receiptMap.size() < evidenceList.size() && (System.currentTimeMillis() - startTime) < maxWaitTime) {
                Iterator<Map.Entry<String, String>> iterator = queryEvidenceReceiptSQLMap.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, String> entry = iterator.next();
                    String uuId = entry.getKey();
                    String queryEvidenceReceiptSQL = entry.getValue();
                    SqlRes sqlRes = sqlcita.sqlQuery(queryEvidenceReceiptSQL);

                    // 未查到时跳过
                    if (sqlRes.getRecords().isEmpty()) {
                        continue;
                    }

                    if (sqlRes.getRecords().size() == 1 && sqlRes.getRecords().get(0).size() == CREATE_EVIDENCE_RESULT_LENGTH) {
                        // 添加回执到 receiptMap
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("txHash", sqlRes.getRecords().get(0).get(0));
                        jsonObject.put("blockNumber", sqlRes.getRecords().get(0).get(1));
                        jsonObject.put("blockTime", sqlRes.getRecords().get(0).get(2));
                        receiptMap.put(uuId, jsonObject);

                        // 使用迭代器的 remove 方法
                        iterator.remove();
                    } else {
                        throw new CrossChainRouterException(Code.ADAPTER_RESULT_SIZE_ERROR);
                    }
                }
                // Thread.sleep(AsyncTaskThreadPoolConfig.pollInterval);
            }

            if (receiptMap.size() != evidenceList.size()) {
                throw new CrossChainRouterException(Code.ADAPTER_SYNC_EVIDENCE_FAILED);
            }

            JSONObject result = new JSONObject();

            // 存证单个单据的情况
            if (receiptMap.size() == 1) {
                for (String uuId : receiptMap.keySet()) {
                    result = receiptMap.get(uuId);
                }
                result.put("chainType", "SQLCITA");
            }
            // 需要存证多个单据的情况，暂不考虑
            else {
                throw new CrossChainRouterException(Code.ADAPTER_SYNC_EVIDENCE_FAILED.getCode(), "暂不支持同时存证多个单据");
//                result.put("receiptSize", receiptMap.size());
//                for (String uuId : receiptMap.keySet()) {
//                    JSONObject jsonObject = receiptMap.get(uuId);
//                    result.put(uuId, jsonObject);
//                }
            }

            log.info("[适配层] 多链同步存证结果: {}", result);

            // 4. 调用回调函数返回结果
            callback.onResponse(Code.SUCCESS.getCode(), Code.SUCCESS.getMessage(), result.toString().getBytes(StandardCharsets.UTF_8));
        } catch (CrossChainRouterException e) {
            callback.onResponse(e.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            callback.onResponse(Code.UNEXPECTED_ERROR.getCode(), e.getMessage(), null);
        }
    }

    /**
     * 多链路由查询
     *
     * @param callRequest 路由查询请求
     * @param callback    回调函数
     */
    public void queryEvidence(CallRequest callRequest, Callback callback) {
        String[] args = callRequest.getArgs();

        // 1. 检查单据参数是否正确
        if (args == null || args.length != QUERY_EVIDENCE_ARGS_LENGTH) {
            throw new CrossChainRouterException(Code.ADAPTER_TRANSACTION_ARGS_ERROR);
        }

        JSONObject result = new JSONObject();

        // 2. 构造查询单据的 SQL 语句
        String businessType = args[2];
        if (!businessTypeInfo.containsKey(businessType)) {
            throw new CrossChainRouterException(Code.ADAPTER_BUSINESS_TYPE_NOT_FOUND);
        }
        EvidenceInfo info = businessTypeInfo.get(businessType);
        String sql = SQLUtil.queryEvidenceSQL(info, args[0], args[1]);
        log.info("[适配层] 多链路由查询SQL: {}", sql);
        SqlRes sqlRes = sqlcita.sqlQuery(sql);

        // 3. 解析查询结果
        List<List<String>> records = sqlRes.getRecords();

        // 只取第一个查询结果

        if (!records.isEmpty()) {
            List<String> record = records.get(0);
            // 4. 检查记录数组的大小
            if (record.size() != QUERY_EVIDENCE_RESULT_LENGTH + info.getDataInfo().size()) {
                throw new CrossChainRouterException(Code.ADAPTER_RESULT_SIZE_ERROR);
            }
            // 5. 构造单据结果
            result = getJsonObject(record, businessType, info);
        }

        log.info("[适配层] 多链路由查询结果: {}", result);

        // 4. 调用回调函数
        callback.onResponse(Code.SUCCESS.getCode(), Code.SUCCESS.getMessage(), result.toString().getBytes(StandardCharsets.UTF_8));

    }


    /**
     * 注册查询
     * 查询一定时间范围内的单据
     *
     * @param callRequest 注册查询请求
     * @param callback    回调函数
     */
    public void subscribeNotification(CallRequest callRequest, Callback callback) {
        String[] args = callRequest.getArgs();
        if (args == null || args.length != SUBSCRIBE_NOTIFICATION_ARGS_LENGTH) {
            throw new CrossChainRouterException(Code.ADAPTER_CALLREQUEST_ARGS_ERROR);
        }

        long startTimestamp = DatetimeUtil.getTimestamp(args[0]);
        long endTimestamp = DatetimeUtil.getTimestamp(args[1]);

        String startTime = Long.toString(startTimestamp);
        String endTime = Long.toString(endTimestamp);
        String businessType = args[2];

        List<JSONObject> result = new ArrayList<>();

        if ("*".equals(businessType)) {
            for (String type : businessTypeInfo.keySet()) {
                queryEvidenceInTimeRange(startTime, endTime, type, result);
            }
        } else {
            if (!businessTypeInfo.containsKey(businessType)) {
                throw new CrossChainRouterException(Code.ADAPTER_BUSINESS_TYPE_NOT_FOUND);
            }
            queryEvidenceInTimeRange(startTime, endTime, businessType, result);
        }


        log.info("[适配层] 订阅通知结果: {}", result);

        callback.onResponse(Code.SUCCESS.getCode(), Code.SUCCESS.getMessage(), result.toString().getBytes(StandardCharsets.UTF_8));

    }


    /**
     * 构造单据返回结果
     *
     * @param record
     * @param businessType
     * @param info
     * @return
     */
    private static JSONObject getJsonObject(List<String> record, String businessType, EvidenceInfo info) {
        JSONObject jsonResult = new JSONObject();
        jsonResult.put("systemId", record.get(0));
        jsonResult.put("requestSn", record.get(1));
        jsonResult.put("businessType", businessType);
        jsonResult.put("businessId", record.get(2));
        jsonResult.put("businessFlowId", record.get(3));
        // jsonResult.put("requestTime", record.get(4));
        jsonResult.put("txHash", record.get(5));
        jsonResult.put("blockNumber", record.get(6));
        jsonResult.put("blockTime", record.get(7));

        JSONObject businessData = new JSONObject();
        for (int i = QUERY_EVIDENCE_RESULT_LENGTH; i < record.size(); i++) {
            businessData.put(info.getDataInfo().get(i - QUERY_EVIDENCE_RESULT_LENGTH), record.get(i));
        }

        jsonResult.put("businessData", businessData);
        return jsonResult;
    }

    /**
     * 查询一定时间范围内的单据
     *
     * @param startTime
     * @param endTime
     * @param businessType
     * @param result
     */
    private void queryEvidenceInTimeRange(String startTime, String endTime, String businessType, List<JSONObject> result) {
        EvidenceInfo info = businessTypeInfo.get(businessType);
        String sql = SQLUtil.queryEvidenceInTimeRangeSQL(info, startTime, endTime);
        SqlRes sqlRes = sqlcita.sqlQuery(sql);
        List<List<String>> records = sqlRes.getRecords();
        for (List<String> record : records) {
            // 检查记录数组的大小
            if (record.size() != QUERY_EVIDENCE_RESULT_LENGTH + info.getDataInfo().size()) {
                throw new CrossChainRouterException(Code.ADAPTER_RESULT_SIZE_ERROR);
            }
            // 构造单据结果
            JSONObject jsonResult = getJsonObject(record, businessType, info);
            result.add(jsonResult);
        }
    }

    /**
     * 查询是否存在重复单据
     *
     * @param evidence 单据信息
     */
    public boolean checkEvidenceDuplicate(Evidence evidence) {
        if (!businessTypeInfo.containsKey(evidence.getBusinessType())) {
            throw new CrossChainRouterException(Code.ADAPTER_BUSINESS_TYPE_NOT_FOUND);
        }

        EvidenceInfo info = businessTypeInfo.get(evidence.getBusinessType());
        String sql = SQLUtil.queryEvidenceExistsSQL(evidence, info.getTableName());
        SqlRes sqlRes = sqlcita.sqlQuery(sql);
        List<List<String>> records = sqlRes.getRecords();

        return !records.isEmpty();
    }
}
