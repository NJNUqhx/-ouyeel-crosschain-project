package com.ouyeel.bcp.cross.evidence.application.sdk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.*;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import com.ouyeel.bcp.cross.evidence.sdk.RouterSDK;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

public class CrossChainSDK {
    String baseUrl;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final RouterSDK routerSDK;

    private static final String CREATE_EVIDENCE_URL = "/api/sendTransaction/createEvidence";
    private static final String CREATE_EVIDENCE_ASYNC_URL = "/api/sendTransaction/createEvidenceAsync";
    private static final String SYNC_EVIDENCE_URL = "/api/sendTransaction/syncEvidence";
    private static final String SYNC_EVIDENCE_ASYNC_URL = "/api/sendTransaction/syncEvidenceAsync";
    private static final String QUERY_EVIDENCE_URL = "/api/call/queryEvidence";
    private static final String SUBSCRIBE_NOTIFICATION_URL = "/api/call/subscribe";
    private static final String UNSUBSCRIBE_NOTIFICATION_URL = "/api/call/unsubscribe";

    public CrossChainSDK(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        this.routerSDK = new RouterSDK(baseUrl);
    }

    /**
     * 发送 createEvidence 请求
     *
     * @param dto 创建单据的请求
     * @return 回执
     */
    public Receipt createEvidence(CreateEvidenceDTO dto) {
        try {
            // 构造请求 URL
            String url = baseUrl + CREATE_EVIDENCE_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(dto);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<Receipt> response = restTemplate.postForEntity(
                    url, entity, Receipt.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("[CrossChainSDK] Request failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("[CrossChainSDK] Error while sending request: " + e.getMessage(), e);
        }
    }

    /**
     * 发送 createEvidenceAsync 请求
     *
     * @param dto 创建单据的请求
     * @return 回执
     */
    public Receipt createEvidenceAsync(CreateEvidenceDTO dto) {
        try {
            // 构造请求 URL
            String url = baseUrl + CREATE_EVIDENCE_ASYNC_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(dto);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<Receipt> response = restTemplate.postForEntity(
                    url, entity, Receipt.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("[CrossChainSDK] Request failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("[CrossChainSDK] Error while sending request: " + e.getMessage(), e);
        }
    }

    /**
     * 发送 syncEvidence 请求
     *
     * @param dto 同步单据的请求
     * @return 回执
     */
    public Receipt syncEvidence(SyncEvidenceDTO dto) {
        try {
            // 构造请求 URL
            String url = baseUrl + SYNC_EVIDENCE_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(dto);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<Receipt> response = restTemplate.postForEntity(
                    url, entity, Receipt.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("[CrossChainSDK] Request failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("[CrossChainSDK] Error while sending request: " + e.getMessage(), e);
        }
    }

    /**
     * 发送 syncEvidenceAsync 请求
     *
     * @param dto 异步存证同步单据的请求
     * @return 回执
     */
    public Receipt syncEvidenceAsync(SyncEvidenceDTO dto) {
        try {
            // 构造请求 URL
            String url = baseUrl + SYNC_EVIDENCE_ASYNC_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(dto);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<Receipt> response = restTemplate.postForEntity(
                    url, entity, Receipt.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("[CrossChainSDK] Request failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("[CrossChainSDK] Error while sending request: " + e.getMessage(), e);
        }
    }


    /**
     * 发送 queryEvidence 请求
     *
     * @param dto 查询单据的请求
     * @return 查询响应
     */
    public CallResponse queryEvidence(QueryEvidenceDTO dto) {
        try {
            // 构造请求 URL
            String url = baseUrl + QUERY_EVIDENCE_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(dto);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<CallResponse> response = restTemplate.postForEntity(
                    url, entity, CallResponse.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("[CrossChainSDK] Request failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("[CrossChainSDK] Error while sending request: " + e.getMessage(), e);
        }
    }

    /**
     * 发送 subscribeNotification 请求
     *
     * @param dto 订阅通知的请求
     * @return 查询响应
     */
    public CallResponse subscribeNotification(SubscribeNotificationDTO dto) {
        try {
            // 构造请求 URL
            String url = baseUrl + SUBSCRIBE_NOTIFICATION_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(dto);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<CallResponse> response = restTemplate.postForEntity(
                    url, entity, CallResponse.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("[CrossChainSDK] Request failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("[CrossChainSDK] Error while sending request: " + e.getMessage(), e);
        }
    }

    /**
     * 发送 subscribeNotification 请求
     *
     * @param dto 取消订阅通知的请求
     * @return 查询响应
     */
    public CallResponse unsubscribeNotification(UnsubscribeNotificationDTO dto) {
        try {
            // 构造请求 URL
            String url = baseUrl + UNSUBSCRIBE_NOTIFICATION_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(dto);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<CallResponse> response = restTemplate.postForEntity(
                    url, entity, CallResponse.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("[CrossChainSDK] Request failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("[CrossChainSDK] Error while sending request: " + e.getMessage(), e);
        }
    }

}

