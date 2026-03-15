package com.ouyeel.bcp.cross.evidence.sdk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Slf4j
public class RouterSDK {

    private final String baseUrl;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // 构造方法
    public RouterSDK(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public CompletableFuture<Receipt> sendTransactionAsync(Transaction transaction) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return sendTransaction(transaction);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        });
    }

    // 封装方法调用 sendTransaction 接口
    public Receipt sendTransaction(Transaction transaction){
        String url = baseUrl + "/router/sendTransaction";
        try {
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 设置请求体
            String requestBody = objectMapper.writeValueAsString(transaction);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<Receipt> response = restTemplate.postForEntity(url, requestEntity, Receipt.class);
            Receipt receipt = response.getBody();
            // 检查响应状态码
            if (response.getStatusCode() == HttpStatus.OK) {
                return receipt; // 返回成功的响应体
            } else {
                return new Receipt(Code.ROUTER_SDK_ERROR);
            }
        } catch (Exception e) {
            log.error("[RouterSDK] 交易请求异常", e);
            return new Receipt(Code.ROUTER_SDK_ERROR);
        }
    }



    // 封装方法调用 call 接口
    public CallResponse call(CallRequest callRequest) throws Exception {
        String url = baseUrl + "/router/call";
        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 设置请求体
        String requestBody = objectMapper.writeValueAsString(callRequest);
        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<CallResponse> response = restTemplate.postForEntity(url, requestEntity, CallResponse.class);

            // 检查响应状态码
            if (response.getStatusCode() == HttpStatus.OK) {
                CallResponse callResponse = response.getBody();
                log.debug("[RouterSDK] 调用请求成功 callResponse={}", callResponse);
                return callResponse; // 返回成功的响应体
            } else {
                log.warn("[RouterSDK] 调用请求失败 response={}", response);
                return new CallResponse(Code.ROUTER_SDK_ERROR);
            }
        } catch (Exception e) {
            log.error("[RouterSDK] 调用请求异常 ", e);
            return new CallResponse(Code.ROUTER_SDK_ERROR);
        }
    }


}
