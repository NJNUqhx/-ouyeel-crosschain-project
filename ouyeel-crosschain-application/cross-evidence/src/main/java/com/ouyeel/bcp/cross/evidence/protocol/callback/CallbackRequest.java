package com.ouyeel.bcp.cross.evidence.protocol.callback;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class CallbackRequest {
    private int txResultCode; // 上链存证结果响应码
    private String txResultMessage; // 上链存证结果响应信息
    private List<TxResultData> txResultData;

    private static final int SUCCESS_CODE = 1;
    private static final int FAIL_CODE = 0;
    private static final int RECEIPT_ARGS_LENGTH = 6;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TxResultData {
        private String systemId; // 请求方系统id
        private String requestSn; // 请求唯一序列号
        private String businessType; // 业务单据类型（可选）
        private String txHash; // 交易哈希
        private String blockNumber; // 交易块高
        private String blockTime; // 交易时间
        private String path; // 区块链路径
        private String method; // 合约方法
    }

    public CallbackRequest(Receipt receipt) {
        log.info("开始构造回调请求: " + receipt);
        txResultData = new ArrayList<>();
        if (Code.SUCCESS.getCode() == (receipt.getCode())) {
            this.txResultCode = SUCCESS_CODE;
            this.txResultMessage = receipt.getMessage();
        } else {
            this.txResultCode = FAIL_CODE;
            this.txResultMessage = receipt.getMessage();
        }

        txResultData = new ArrayList<>();

        // 多链存证同步 对应 ResultSender.mergeReceipts 方法
        if (receipt.getResult()[0].startsWith("receiptSize")) {
            String[] results = receipt.getResult();
            for (int i = 1; i < results.length; i++) {
                String receiptJSON = results[i];
                JSONObject wrapper = JSONObject.parseObject(receiptJSON);

                JSONArray resultArray = wrapper.getJSONArray("result");

                if (resultArray != null && !resultArray.isEmpty()) {
                    String innerJsonStr = resultArray.getString(0);
                    JSONObject jsonObject = JSONObject.parseObject(innerJsonStr);
                    TxResultData resultData = new TxResultData();

                    if ("SQLCITA".equals(jsonObject.getString("chainType")) ) {
                        resultData.systemId = receipt.getArgs()[0];
                        resultData.requestSn = receipt.getArgs()[1];
                        resultData.businessType = receipt.getArgs()[2];

                        resultData.txHash = jsonObject.getString("txHash");
                        resultData.blockNumber = jsonObject.getString("blockNumber");
                        resultData.blockTime = jsonObject.getString("blockTime");

                        resultData.path = receipt.getPath();
                        resultData.method = receipt.getMethod();

                        this.txResultData.add(resultData);
                    }else{
                        innerJsonStr = resultArray.getString(1);
                        jsonObject = JSONObject.parseObject(innerJsonStr);
                        if("AUDITSERVER".equals(jsonObject.getString("chainType"))){
                            resultData.systemId = receipt.getArgs()[0];
                            resultData.requestSn = receipt.getArgs()[1];
                            resultData.businessType = receipt.getArgs()[2];

                            resultData.txHash = jsonObject.getString("txHash");
                            resultData.blockNumber = jsonObject.getString("blockNumber");
                            resultData.blockTime = jsonObject.getString("blockTime");

                            resultData.path = receipt.getPath();
                            resultData.method = receipt.getMethod();

                            this.txResultData.add(resultData);
                        }
                    }
                }
            }
        }
        // 多链路由上链
        else {
            TxResultData resultData = new TxResultData();
            resultData.systemId = receipt.getArgs()[0];
            resultData.requestSn = receipt.getArgs()[1];
            resultData.businessType = receipt.getArgs()[2];
            resultData.path = receipt.getPath();
            resultData.method = receipt.getMethod();
            JSONObject jsonObject = JSONObject.parseObject(receipt.getResult()[0]);
            // 判断链类型
            // SQLCITA
            if (jsonObject.containsKey("chainType") && (jsonObject.getString("chainType").equals("SQLCITA") )) {
                resultData.txHash = jsonObject.getString("txHash");
                resultData.blockNumber = jsonObject.getString("blockNumber");
                resultData.blockTime = jsonObject.getString("blockTime");
            }else{
                jsonObject = JSONObject.parseObject(receipt.getResult()[1]);
                if(jsonObject.containsKey("chainType") && (jsonObject.getString("chainType").equals("AUDITSERVER"))){
                    jsonObject = JSONObject.parseObject(receipt.getResult()[1]);
                    resultData.txHash = jsonObject.getString("txHash");
                    resultData.blockNumber = jsonObject.getString("blockNumber");
                    resultData.blockTime = jsonObject.getString("blockTime");
                }
            }
            this.txResultData.add(resultData);
        }

        log.info("构造回调请求完成: " + this.txResultData);
    }

    // 订阅通知
    public CallbackRequest(CallResponse callResponse) {
        log.info("订阅通知-开始构造回调请求: " + callResponse);
        if (Code.SUCCESS.getCode() == (callResponse.getCode())) {
            this.txResultCode = SUCCESS_CODE;
            this.txResultMessage = callResponse.getMessage();
        } else {
            this.txResultCode = FAIL_CODE;
            this.txResultMessage = callResponse.getMessage();
        }

        txResultData = new ArrayList<>();
        JSONArray jsonArray = JSONArray.parseArray(callResponse.getResult()[0]);
        for (int i = 0; i < jsonArray.size(); i++) {
            TxResultData resultData = new TxResultData();
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            resultData.systemId = jsonObject.getString("systemId");
            resultData.requestSn = jsonObject.getString("requestSn");
            resultData.businessType = jsonObject.getString("businessType");
            resultData.txHash = jsonObject.getString("txHash");
            resultData.blockNumber = jsonObject.getString("blockNumber");
            resultData.blockTime = jsonObject.getString("blockTime");
            resultData.path = callResponse.getPath();
            resultData.method = callResponse.getMethod();

            this.txResultData.add(resultData);
        }

        log.info("订阅通知-构造回调请求完成: " + this.txResultData);
    }
}
