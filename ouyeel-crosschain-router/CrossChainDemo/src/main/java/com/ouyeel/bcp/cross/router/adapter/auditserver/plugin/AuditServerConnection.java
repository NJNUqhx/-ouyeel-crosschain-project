package com.ouyeel.bcp.cross.router.adapter.auditserver.plugin;

import com.ouyeel.bcp.cross.router.adapter.auditserver.utils.FSTUtils;
import com.ouyeel.bcp.cross.router.adapter.auditserver.utils.StringUtils;
import com.ouyeel.bcp.cross.router.adapter.auditserver.utils.TransactionConstant;
import com.ouyeel.bcp.cross.router.adapter.base.Connection;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class AuditServerConnection implements Connection {

    @Getter
    private String auditUrl;

    @Getter
    private String chainId;
    private final WebClient webClient = WebClient.builder().build();
    private final String QUERY_METHOD = "/chain/query";
    private final String INVOKE_METHOD = "/chain/invoke";
    private final String BATCH_INVOKE = "/chain/batchInvoke";


    @Override
    public boolean init(Map<String, Object> properties) {
        auditUrl = properties.get("audit_server_url").toString();
        chainId = properties.get("chain_id").toString();
        log.info("初始化  Chainmaker-AduitServer-Connection 成功: " + this.toString());
        return true;
    }

    @Override
    public void start() throws RuntimeException {

    }

    @Override
    public void stop() throws RuntimeException {

    }

    @Override
    public void asyncSend(String path, int type, byte[] data, Callback callback) {
        switch (type) {
            case TransactionConstant.Type.SEND_TRANSACTION: {
                Transaction transaction = (Transaction) FSTUtils.deserialize(data);
                if (transaction == null) {
                    callback.onResponse(Code.ADAPTER_ERROR.getCode(), "Error: " + "适配器层请求序列化失败", Code.ADAPTER_ERROR.getMessage().getBytes(StandardCharsets.UTF_8));
                }
                // 构建 URL 和请求体
                String url = auditUrl;
                Map<String, Object> body = new HashMap<>();
                Map<String, String> baseInfo = new HashMap<>();
                String[] paths = StringUtils.parseString(transaction.getPath());
                baseInfo.put("chainId", chainId);
                baseInfo.put("contractName", paths[2]);
                baseInfo.put("methodName", transaction.getMethod());
                body.put("baseInfo", baseInfo);
                List<AuditServerEvidence> evidences = AuditServerEvidence.newEvidenceFromStringArray(transaction.getArgs());
//                if (evidences.size() == 1) {
//                    url += INVOKE_METHOD;
//                    body.put("bizIndex", evidences.get(0).getUuid());
//                    body.put("bizData", evidences.get(0));
//                } else {
//                    url += BATCH_INVOKE;
//                    List<Map<String, Object>> rawData = new ArrayList<>();
//                    for (AuditServerEvidence evidence : evidences) {
//                        Map<String, Object> record = new HashMap<>();
//                        record.put("bizIndex", evidence.getUuid());
//                        record.put("bizData", evidence);
//                        rawData.add(record);
//                    }
//                    body.put("rawData", rawData);
//                }
                url += BATCH_INVOKE;
                List<Map<String, Object>> rawData = new ArrayList<>();
                for (AuditServerEvidence evidence : evidences) {
                    Map<String, Object> record = new HashMap<>();
                    record.put("bizIndex", evidence.getUuid());
                    record.put("bizData", evidence);
                    rawData.add(record);
                }
                body.put("rawData", rawData);
                // 异步 HTTP 请求
                webClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(String.class)
                        .subscribe(response -> {
                            log.info("[Audit-Server Adapter]Decoded Response: {}", response);
                            callback.onResponse(Code.SUCCESS.getCode(), "Success", response.getBytes(StandardCharsets.UTF_8));
                        }, error -> {
                            log.error("Error during async HTTP request: {}", error.getMessage());
                            callback.onResponse(Code.ADAPTER_ERROR_RETRY.getCode(), "Error: " + error.getMessage(), error.getMessage().getBytes(StandardCharsets.UTF_8));
                        });
                break;
            }
            case TransactionConstant.Type.CALL_TRANSACTION: {
                // 将 byte[] 转换为对象
                CallRequest callRequest = (CallRequest) FSTUtils.deserialize(data);
                if (callRequest == null) {
                    callback.onResponse(Code.ADAPTER_ERROR.getCode(), "Error: " + "适配器层请求序列化失败", Code.ADAPTER_ERROR.getMessage().getBytes(StandardCharsets.UTF_8));
                }
                // 1. 构建url
                String url = auditUrl + QUERY_METHOD;

                // 2. 构建请求头
                HttpHeaders headers = new HttpHeaders();
                headers.set("Content-Type", "application/json");

                Map<String, Object> body = new HashMap<>();

                // 3. 构建请求体
                Map<String, String> baseInfo = new HashMap<>();
                String[] paths = StringUtils.parseString(callRequest.getPath());

                baseInfo.put("chainId", chainId);
                baseInfo.put("contractName", paths[2]);
                baseInfo.put("methodName", callRequest.getMethod());
                baseInfo.put("resultTimeout", "15000");
                body.put("baseInfo", baseInfo);
                Map<String, String> params = new HashMap<>();
                params.put("primaryKey", callRequest.getArgs()[0] + callRequest.getArgs()[1]);
                body.put("params", params);
                log.info("audit-server请求体: " + body.toString());
                // 异步 HTTP 请求
                webClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(String.class)
                        .subscribe(response -> {
                            log.info("[Audit-Server Adapter]Decoded Response: {}", response);
                            callback.onResponse(Code.SUCCESS.getCode(), "Success", response.getBytes(StandardCharsets.UTF_8));
                        }, error -> {
                            log.error("Error during async HTTP request: {}", error.getMessage());
                            callback.onResponse(Code.ADAPTER_ERROR_RETRY.getCode(), "Error: " + error.getMessage(), error.getMessage().getBytes(StandardCharsets.UTF_8));
                        });
                break;
            }
        }
    }


    @Override
    public void subscribe(int var1, byte[] var2, Callback var3) {

    }

    public AuditServerConnection(Map<String, Object> properties) {
        init(properties);
    }
}
