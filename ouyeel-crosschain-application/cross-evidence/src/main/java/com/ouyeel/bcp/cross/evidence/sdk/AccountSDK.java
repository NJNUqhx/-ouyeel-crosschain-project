package com.ouyeel.bcp.cross.evidence.sdk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.*;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

public class AccountSDK {
    private final String baseUrl;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final String REGISTER_SERVICE_URL = "/api/account/register";
    private static final String USER_SERVICE_URL = "/api/account/user";
    private static final String ADMIN_SERVICE_URL = "/api/account/admin";

    private static final String VALIDATION_APPLICATION_REQUEST_URL = "/api/account/application/validate";

    private static final String ENCRYPT_TRANSACTION_URL = "/api/account/transaction/encrypt";
    private static final String ENCRYPT_CALLREQUEST_URL = "/api/account/callrequest/encrypt";

    public AccountSDK(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public AccountResponse sendAccountRequest(AccountRequest accountRequest, String serviceUrl) {
        try {
            // 构造请求 URL
            String url = baseUrl + serviceUrl;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(accountRequest);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<AccountResponse> response = restTemplate.postForEntity(
                    url, entity, AccountResponse.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                return new AccountResponse(Code.ACCOUNTSDK_SEND_ACCOUNT_REQUEST_ERROR.getCode(), Code.ACCOUNTSDK_SEND_ACCOUNT_REQUEST_ERROR.getMessage() + serviceUrl, null);
            }
        } catch (Exception e) {
            return new AccountResponse(Code.ACCOUNTSDK_SEND_ACCOUNT_REQUEST_ERROR.getCode(), Code.ACCOUNTSDK_SEND_ACCOUNT_REQUEST_ERROR.getMessage() + serviceUrl, null);
        }
    }

    public AccountResponse sendRegisterAccountRequest(AccountRequest accountRequest) {
        return sendAccountRequest(accountRequest, REGISTER_SERVICE_URL);
    }

    public AccountResponse sendUserAccountRequest(AccountRequest accountRequest) {
        return sendAccountRequest(accountRequest, USER_SERVICE_URL);
    }

    public AccountResponse sendAdminAccountRequest(AccountRequest accountRequest) {
        return sendAccountRequest(accountRequest, ADMIN_SERVICE_URL);
    }

    /**
     * 发送账户管理校验请求
     * @param request
     * @return
     */
    public AccountResponse validateApplicationRequest(ValidationRequest request) {
        try {
            // 构造请求 URL
            String url = baseUrl + VALIDATION_APPLICATION_REQUEST_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(request);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<AccountResponse> response = restTemplate.postForEntity(url, entity, AccountResponse.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                return new AccountResponse(Code.ACCOUNTSDK_VALIDATE_ACCOUNT_REQUEST_ERROR);
            }
        } catch (Exception e) {
            return new AccountResponse(Code.ACCOUNTSDK_VALIDATE_ACCOUNT_REQUEST_ERROR);
        }
    }

    /**
     * 发送交易加密请求
     * @param transaction
     * @return
     */
    public AccountResponse encryptTransaction(Transaction transaction) {
        try {
            // 构造请求 URL
            String url = baseUrl + ENCRYPT_TRANSACTION_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON
            String requestBody = objectMapper.writeValueAsString(transaction);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // 发送 POST 请求
            ResponseEntity<AccountResponse> response = restTemplate.postForEntity(
                    url, entity, AccountResponse.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                return new AccountResponse(Code.ACCOUNTSDK_ENCRYPT_DATA_FAILED);
            }
        } catch (Exception e) {
            return new AccountResponse(Code.ACCOUNTSDK_ENCRYPT_DATA_FAILED);
        }
    }

    /**
     * 发送查询加密请求
     * @param callRequest
     * @return
     */
    public AccountResponse encryptCallRequest(CallRequest callRequest) {
        try {
            // 构造请求 URL
            String url = baseUrl + ENCRYPT_CALLREQUEST_URL;

            // 构造 HTTP 请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 将请求对象转换为 JSON

            String requestBody = objectMapper.writeValueAsString(callRequest);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<AccountResponse> response = restTemplate.postForEntity(
                    url, entity, AccountResponse.class);

            // 返回响应体
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                return new AccountResponse(Code.ACCOUNTSDK_ENCRYPT_DATA_FAILED);
            }
        } catch (Exception e) {
            return new AccountResponse(Code.ACCOUNTSDK_ENCRYPT_DATA_FAILED);
        }
    }
}
