package com.ouyeel.bcp.cross.evidence.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallResponse;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncReceipt;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.protocol.callback.CallbackRequest;
import com.ouyeel.bcp.cross.evidence.protocol.callback.CallbackResponse;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

@Slf4j
@Component // 使类成为 Spring Bean，支持依赖注入
public class CallbackUtil {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private final static Integer SUCCESS_CODE = 0;

    // 构造函数注入 RestTemplate 和 ObjectMapper
    public CallbackUtil() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 转化回执为标准格式
     * 发送回执
     *
     * @param asyncReceipt
     */
    public void sendReceipt(AsyncReceipt asyncReceipt) {
        try {
            // 创建 CallbackRequest 对象
            CallbackRequest callbackRequest = new CallbackRequest(asyncReceipt.getReceipt());
            log.info(callbackRequest.toString());
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 设置请求体
            String requestBody = objectMapper.writeValueAsString(callbackRequest);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

            String url;
            if (StringUtil.isNullOrEmpty(asyncReceipt.getCallBackUrl())) {
                return;
            } else {
                url = asyncReceipt.getCallBackUrl();
            }
            ResponseEntity<CallbackResponse> response = restTemplate.postForEntity(url, requestEntity, CallbackResponse.class);

            // 检查响应状态
            if (response.getStatusCode() != HttpStatus.OK) {
                throw new CrossChainApplicationException(Code.APPLICATION_HTTP_REQUEST_ERROR.getCode(), Code.APPLICATION_HTTP_REQUEST_ERROR.getMessage());
            } else if (!SUCCESS_CODE.equals(Objects.requireNonNull(response.getBody()).getCode())) {
                throw new CrossChainApplicationException(Code.APPLICATION_HTTP_REQUEST_ERROR.getCode(), response.getBody().getMessage());
            }
        } catch (CrossChainApplicationException e) {
            throw e;
        } catch (JsonProcessingException e) {
            throw new CrossChainApplicationException(Code.APPLICATION_JSON_PROCESSING_ERROR.getCode(), Code.APPLICATION_JSON_PROCESSING_ERROR.getMessage());
        } catch (Exception e) {
            throw new CrossChainApplicationException(Code.APPLICATION_SEND_RECEIPT_ERROR.getCode(), Code.APPLICATION_SEND_RECEIPT_ERROR.getMessage());
        }
    }

    /**
     * 转化回执为标准格式
     * 发送回执
     *
     * @param asyncCallResponse
     */
    public void sendCallResponse(AsyncCallResponse asyncCallResponse) {
        try {
            // 创建 CallbackRequest 对象
            CallbackRequest callbackRequest = new CallbackRequest(asyncCallResponse.getCallResponse());
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 设置请求体
            String requestBody = objectMapper.writeValueAsString(callbackRequest);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

            String url;
            if (StringUtil.isNullOrEmpty(asyncCallResponse.getCallBackUrl())) {
                return;
            } else {
                url = asyncCallResponse.getCallBackUrl();
            }
            log.info("url: " + url);
            ResponseEntity<CallbackResponse> response = restTemplate.postForEntity(url, requestEntity, CallbackResponse.class);

            // 检查响应状态
            if (response.getStatusCode() != HttpStatus.OK) {
                throw new CrossChainApplicationException(Code.APPLICATION_HTTP_REQUEST_ERROR.getCode(), Code.APPLICATION_HTTP_REQUEST_ERROR.getMessage());
            } else if (!SUCCESS_CODE.equals(Objects.requireNonNull(response.getBody()).getCode())) {
                throw new CrossChainApplicationException(Code.APPLICATION_HTTP_REQUEST_ERROR.getCode(), response.getBody().getMessage());
            }
        } catch (CrossChainApplicationException e) {
            throw e;
        } catch (JsonProcessingException e) {
            throw new CrossChainApplicationException(Code.APPLICATION_JSON_PROCESSING_ERROR.getCode(), Code.APPLICATION_JSON_PROCESSING_ERROR.getMessage());
        } catch (Exception e) {
            throw new CrossChainApplicationException(Code.APPLICATION_SEND_CALLRESPONSE_ERROR.getCode(), e.getMessage());
        }
    }
}