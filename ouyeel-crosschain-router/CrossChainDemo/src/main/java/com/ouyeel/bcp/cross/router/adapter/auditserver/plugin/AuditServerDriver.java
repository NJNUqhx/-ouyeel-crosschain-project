package com.ouyeel.bcp.cross.router.adapter.auditserver.plugin;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.protocol.Account;
import com.ouyeel.bcp.cross.router.adapter.auditserver.utils.FSTUtils;
import com.ouyeel.bcp.cross.router.adapter.auditserver.utils.TransactionConstant;
import com.ouyeel.bcp.cross.router.adapter.base.Connection;
import com.ouyeel.bcp.cross.router.adapter.base.Driver;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.adapter.auditserver.utils.STATUS;
import com.ouyeel.bcp.cross.router.protocol.CallResponse;
import com.ouyeel.bcp.cross.router.protocol.Receipt;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Map;
// 添加正确的导入
import com.ouyeel.bcp.cross.router.utils.DatetimeUtil;

@Slf4j
public class AuditServerDriver implements Driver {
    private Connection connection;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public AuditServerDriver(Map<String, Object> properties)  {
        connection = new AuditServerConnection(properties);
    }


    @Override
    public void start() throws RuntimeException {

    }

    @Override
    public void stop() throws RuntimeException {

    }
    @Override
    public void sendTransaction(Account account, Transaction transaction, ReceiptCallback receiptCallback) {
        String method = transaction.getMethod();
        if (StringUtils.isEmpty(method)) {
            receiptCallback.onResponse(STATUS.INTERNAL_ERROR,
                    "no method found",
                    null);
        } else {
            try {
                connection.asyncSend(method, TransactionConstant.Type.SEND_TRANSACTION, FSTUtils.serialize(transaction), (errorCode, msg, responseData) -> {
                    Receipt receipt = new Receipt();
                    receipt.setPath(transaction.getPath());
                    receipt.setMethod(method);
                    receipt.setArgs(transaction.getArgs());
                    receipt.setTransactionHash("null");
                    receipt.setBlockNumber(0);
                    receipt.setTransactionBytes(null);

                    if (errorCode != Code.SUCCESS.getCode()) {
                        // 直接返回错误，不解析JSON
                        String[] result = new String[2];
                        result[0] = new String(responseData, StandardCharsets.UTF_8);
                        result[1] = "{}"; // 空JSON对象
                        receipt.setResult(result);
                        receipt.setCode(errorCode);
                        receipt.setMessage(msg);
                        receiptCallback.onResponse(errorCode, msg, receipt);
                        return;
                    }

                    // 只有成功时才解析JSON
                    String[] result = new String[2];
                    result[0] = new String(responseData, StandardCharsets.UTF_8);
                    JSONObject jsonResult = new JSONObject();
                    try {
                        JsonNode rootNode = objectMapper.readTree(new String(responseData, StandardCharsets.UTF_8));
                        JsonNode chainNode = rootNode.path("data").path("chain");
                        String type = rootNode.path("type").asText();
                        if (type.equals("success")) {
                            String txHash = chainNode.path("txId").asText();
                            String credibleTime = rootNode.path("data").path("credibleTime").asText();
                            long timestamp = DatetimeUtil.getTimestamp(credibleTime);
                            jsonResult.put("chainType", "AUDITSERVER");
                            jsonResult.put("txHash", txHash);
                            jsonResult.put("blockNumber", "0");
                            jsonResult.put("blockTime", String.valueOf(timestamp));
                        } else {
                            jsonResult.put("chainType", "AUDITSERVER");
                            jsonResult.put("txHash", "");
                            jsonResult.put("blockNumber", "0");
                            jsonResult.put("blockTime", "");
                        }
                        result[1] = jsonResult.toString();
                    } catch (JsonProcessingException e) {
                        log.error("JSON parsing failed: ", e);
                        result[1] = "{}";
                    }

                    receipt.setResult(result);
                    receipt.setCode(errorCode);
                    receipt.setMessage(msg);
                    receiptCallback.onResponse(errorCode, msg, receipt);
                });
            } catch (Exception e) {
                throw new RuntimeException("processing transactionData failed, error: " + e.getMessage());
            }
        }
    }
    @Override
    public void call(Account account, CallRequest callRequest, CallResponseCallback callResponseCallback) {
        String method = callRequest.getMethod();
        if (StringUtils.isEmpty(method)) {
            callResponseCallback.onResponse(STATUS.INTERNAL_ERROR,
                    "no method found",
                    null);
        } else {
            try {
                connection.asyncSend(method, TransactionConstant.Type.CALL_TRANSACTION, FSTUtils.serialize(callRequest), (errorCode, msg, responseData) -> {
                    CallResponse callResponse = new CallResponse();
                    callResponse.setPath(callRequest.getPath());
                    callResponse.setMethod(method);
                    callResponse.setArgs(callRequest.getArgs());

                    if (errorCode != Code.SUCCESS.getCode()) {
                        // 直接返回错误，不解析JSON
                        String[] results = new String[1];
                        results[0] = new String(responseData, StandardCharsets.UTF_8);
                        callResponse.setResult(results);
                        callResponse.setCode(errorCode);
                        callResponse.setMessage(msg);
                        callResponseCallback.onResponse(errorCode, msg, callResponse);
                        return;
                    }

                    String[] results = new String[1];
                    long code;
                    String res_msg = msg;
                    try {
                        // 解析原始responseData
                        JsonNode rootNode = objectMapper.readTree(new String(responseData, StandardCharsets.UTF_8));
                        JsonNode chainNode = rootNode.path("data").path("chain");
                        String type = rootNode.path("type").asText();
                        code = rootNode.path("code").asLong();
                        res_msg = rootNode.path("message").asText();

                        if ("success".equals(type)) {
                            // 解析contractResult
                            String contractResultStr = chainNode.path("contractResult").asText();
                            String txHash = chainNode.path("txId").asText();
                            JsonNode contractResultNode = objectMapper.readTree(contractResultStr);
                            String resultStr = contractResultNode.path("result").asText();

                            // 构造新的响应JSON
                            ObjectNode resultNode = objectMapper.createObjectNode();
                            String[] args = callRequest.getArgs();

                            // 解析最内层的 result 字符串
                            JsonNode innerResult = objectMapper.readTree(resultStr);
                            JsonNode bizData = innerResult.path("rawData").path("BizData");

                            // --- 核心修改开始 ---

                            // 1. 获取 businessData 这个内嵌的JSON字符串
                            String businessDataStr = bizData.path("businessData").asText();

                            // 2. 将这个字符串再次解析为一个完整的JsonNode对象
                            JsonNode businessDataNode = objectMapper.readTree(businessDataStr);


                            resultNode.put("systemId", args[0]);
                            resultNode.put("requestSn", args[1]);
                            resultNode.put("businessType", bizData.path("businessType").asText());
                            resultNode.put("businessId", bizData.path("businessId").asText());
                            resultNode.put("blockNumber", "0");
                            resultNode.put("businessFlowId",bizData.path("businessFlowId").asText());
                            // 3. 将解析后的完整 businessDataNode 对象设置到结果中
                            resultNode.set("businessData", businessDataNode);
                            resultNode.put("type", "AUDITSERVER");
                            resultNode.put("blockHeight", "0");

                            String credibleTime = innerResult.path("commonData").path("credibleTime").asText();
                            long timestamp = DatetimeUtil.getTimestamp(credibleTime);
                            resultNode.put("blockTime", String.valueOf(timestamp));
                            resultNode.put("txHash", txHash);

                            results[0] = objectMapper.writeValueAsString(resultNode);
                        } else {
                            log.error("Query failed with code: {} and message: {}", code, res_msg);
                            // 构造新的响应JSON
                            ObjectNode resultNode = objectMapper.createObjectNode();
                            String[] args = callRequest.getArgs();

                            resultNode.put("systemId", args[0]);
                            resultNode.put("requestSn", args[1]);
                            resultNode.put("businessType", "");
                            resultNode.put("businessId", "");
                            resultNode.put("blockNumber", "0");
                            resultNode.put("businessFlowId","");
                            // 3. 将解析后的完整 businessDataNode 对象设置到结果中
                            resultNode.put("businessData", "");
                            resultNode.put("type", "AUDITSERVER");
                            resultNode.put("blockHeight", "0");
                            results[0] = objectMapper.writeValueAsString(resultNode);
                        }
                        log.debug("Constructed response: {}", results[0]);
                    } catch (Exception e) {
                        log.error("Error parsing response data: ", e);
                        code = Code.ADAPTER_ERROR.getCode();
                        results[0] = "Error parsing response data";
                    }
                    callResponse.setResult(results);
                    callResponse.setCode(code);
                    callResponse.setMessage(res_msg);
                    callResponseCallback.onResponse(Math.toIntExact(code), res_msg, callResponse);
                });
            } catch (Exception e) {
                throw new RuntimeException("processing transactionData failed, error: " + e.getMessage());
            }
        }
    }
//    @Override
//    public void call(Account account, CallRequest callRequest, CallResponseCallback callResponseCallback) {
//        String method = callRequest.getMethod();
//        if (StringUtils.isEmpty(method)) {
//            callResponseCallback.onResponse(STATUS.INTERNAL_ERROR,
//                    "no method found",
//                    null);
//        } else {
//            try {
//                connection.asyncSend(method, TransactionConstant.Type.CALL_TRANSACTION, FSTUtils.serialize(callRequest), (errorCode, msg, responseData) -> {
//                    CallResponse callResponse = new CallResponse();
//                    String[] results = new String[1];
//                    long code;
//                    String res_msg = msg;
//                    try {
//                        // 解析原始responseData
//                        JsonNode rootNode = objectMapper.readTree(new String(responseData, StandardCharsets.UTF_8));
//                        JsonNode chainNode = rootNode.path("data").path("chain");
//                        String type = rootNode.path("type").asText();
//                        code = rootNode.path("code").asLong();
//                        res_msg = rootNode.path("message").asText();
//                        if (type.equals("success")) {
//                            // 解析contractResult
//                            String contractResultStr = chainNode.path("contractResult").asText();
//                            String txHash = chainNode.path("txId").asText();
//                            JsonNode contractResultNode = objectMapper.readTree(contractResultStr);
//                            String resultStr = contractResultNode.path("result").asText();
//
//                            // 构造新的响应JSON
//                            ObjectNode resultNode = objectMapper.createObjectNode();
//                            String[] args = callRequest.getArgs();
//                            // 解析嵌套的 result 字符串
//                            JsonNode innerResult = objectMapper.readTree(resultStr);
//                            JsonNode rawData = innerResult.path("rawData");
//                            JsonNode bizData = rawData.path("bizData");
//
//                            resultNode.put("systemId", args[0]);
//                            resultNode.put("requestSn", args[1]);
//                            resultNode.put("businessType", bizData.path("businessType").asText());
//                            resultNode.put("businessId", bizData.path("businessId").asText());
//                            resultNode.put("businessData", bizData.path("businessData").asText());
//                            resultNode.put("blockHeight", "0");
//                            String credibleTime = innerResult.path("commonData").path("credibleTime").asText();
//                            long timestamp = DatetimeUtil.getTimestamp(credibleTime);
//                            resultNode.put("blockTime", String.valueOf(timestamp));
//                            resultNode.put("txHash", txHash);
//
//                            results[0] = objectMapper.writeValueAsString(resultNode);
//                        } else {
//                            log.error("Query failed with code: {} and message: {}", code, res_msg);
//                            results[0] = objectMapper.writeValueAsString(rootNode.path("data"));
//                        }
//                        log.debug("Constructed response: {}", results[0]);
//                    } catch (Exception e) {
//                        log.error("Error parsing response data: ", e);
//                        code = Code.ADAPTER_ERROR.getCode();
//                        results[0] = "Error parsing response data";  // 发生错误时返回空对象
//                    }
//                    callResponse.setResult(results);
//                    callResponse.setCode(code);
//                    callResponse.setMessage(res_msg);
//                    callResponse.setPath(callRequest.getPath());
//                    callResponse.setMethod(method);
//                    callResponse.setArgs(callRequest.getArgs());
//                    callResponseCallback.onResponse(Math.toIntExact(code), res_msg, callResponse);
//                });
//            } catch (Exception e) {
//                throw new RuntimeException("processing transactionData failed, error: " + e.getMessage());
//            }
//        }
//    }

    @Override
    public void getTransactionReceipt(String var1, ReceiptCallback var2) {

    }

    @Override
    public void getBlockByHash(String var1, BlockCallback var2) {

    }

    @Override
    public void getBlockByNumber(long var1, BlockCallback var3) {

    }

    @Override
    public long getBlockNumber() {
        return 0;
    }

    @Override
    public String getType() {
        return "";
    }

    @Override
    public String getSignatureType() {
        return "";
    }

    @Override
    public void listResources(ResourcesCallback var1) {

    }
}
