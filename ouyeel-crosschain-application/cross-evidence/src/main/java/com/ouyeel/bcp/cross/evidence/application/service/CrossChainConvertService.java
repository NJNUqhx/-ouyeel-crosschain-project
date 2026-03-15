package com.ouyeel.bcp.cross.evidence.application.service;

import com.ouyeel.bcp.cross.evidence.application.entity.request.*;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import com.ouyeel.bcp.cross.evidence.utils.DatetimeUtil;
import com.ouyeel.bcp.cross.evidence.utils.NonceUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CrossChainConvertService {
    /**
     * 将请求体转化为 Transaction
     * args  顺序
     * 0: systemId
     * 1: requestSn
     * 2: businessType
     * 3: businessId
     * 4: businessFlowId
     * 5: businessData
     * 6: requestTime
     * @param path 路径
     * @param method 方法
     * @param request 请求体
     * @return Transaction
     */
    public Transaction convertToTransaction(String path, String method, CreateEvidenceRequest request) {
        Transaction transaction = new Transaction();
        transaction.setPath(path);
        transaction.setMethod(method);
        transaction.setSender(request.getSender());
        transaction.setArgs(new String[]{request.getSystemId(), request.getRequestSn(), request.getBusinessType(), request.getBusinessId(), request.getBusinessFlowId(), request.getBusinessData(), request.getRequestTime()});
        transaction.setNonce(NonceUtil.generateNonce());
        transaction.setSender(request.getSender());
        return transaction;
    }


    /**
     * 将请求体转化为 Transaction
     * args 顺序
     * 0: requestSn
     * 1: systemId
     * 2: businessType
     * 3: businessId
     * 4: businessFlowId
     * 5: businessData
     * 6: requestTime
     * @param path 路径
     * @param method 方法
     * @param request 请求体
     * @return transaction
     */
    public Transaction convertToTransaction(List<String> path, List<String> method, CreateEvidenceRequest request){
        Transaction transaction = new Transaction();
        String joinedPath = String.join("|", path);
        String joinedMethod = String.join("|", method);
        transaction.setPath(joinedPath);
        transaction.setMethod(joinedMethod);
        transaction.setArgs(new String[]{request.getSystemId(), request.getRequestSn(), request.getBusinessType(), request.getBusinessId(), request.getBusinessFlowId(), request.getBusinessData(), request.getRequestTime()});
        transaction.setNonce(NonceUtil.generateNonce());
        transaction.setSender(request.getSender());
        return transaction;
    }


    /**
     * 将请求体转化为 CallRequest
     * args 顺序
     * 0: requestSn
     * 1: systemId
     * 2: businessType
     * @param path 路径
     * @param method 方法
     * @param request 请求体
     * @return CallRequest
     */
    public CallRequest convertToCallRequest(String path, String method, QueryEvidenceRequest request) {
        CallRequest callRequest = new CallRequest();
        callRequest.setPath(path);
        callRequest.setMethod(method);
        callRequest.setArgs(new String[]{request.getSystemId(), request.getRequestSn(), request.getBusinessType()});
        callRequest.setNonce(NonceUtil.generateNonce());
        callRequest.setSender(request.getSender());
        return callRequest;
    }

    private static final String DEFAULT_END_TIME = "2200-12-31 00:00:00";
    private static final Integer DEFAULT_INTERVAL_TIME = 5;
    private static final String DEFAULT_BUSINESS_TYPE = "*";

    /**
     * 将请求体转化为 CallRequest
     * @param path 路径
     * @param method 方法
     * @param request 请求体
     * @return CallRequest
     */
    public CallRequest convertToCallRequest(String path, String method, SubscribeNotificationRequest request) {
        CallRequest callRequest = new CallRequest();
        // 根据需要重新构造 args
        if (request.getEndTime() == null) {
            request.setEndTime(DEFAULT_END_TIME);
        }
        if (request.getIntervalTime() == null){
            request.setIntervalTime(DEFAULT_INTERVAL_TIME);
        }
        if (request.getBusinessType() == null){
            request.setBusinessType(DEFAULT_BUSINESS_TYPE);
        }
        callRequest.setMethod(method);
        // 修改 path 为 资源路径.businessType
        callRequest.setPath(path + "." + request.getBusinessType());
        /**
         * 构造 args 顺序
         * 0: startTime
         * 1: endTime
         * 2: intervalTime
         * 3: businessType
         * 4: count
         */
        callRequest.setArgs(new String[]{DatetimeUtil.getCurrentDatetime(), request.getEndTime(), String.valueOf(request.getIntervalTime() * 60), request.getBusinessType(), 0 + ""});
        callRequest.setNonce(NonceUtil.generateNonce());
        callRequest.setSender(request.getSender());
        return callRequest;
    }

    /**
     * 将请求体转化为 CallRequest
     * @param path 路径
     * @param method 方法
     * @param request 请求体
     * @return CallRequest
     */
    public CallRequest convertToCallRequest(String path, String method, UnsubscribeNotificationRequest request) {
        CallRequest callRequest = new CallRequest();
        callRequest.setMethod(method);
        // 修改 path 为 资源路径.businessType
        callRequest.setPath(path + "." + request.getBusinessType());
        if (request.getBusinessType() == null){
            request.setBusinessType(DEFAULT_BUSINESS_TYPE);
        }
        callRequest.setArgs(new String[]{request.getBusinessType()});
        callRequest.setNonce(NonceUtil.generateNonce());
        callRequest.setSender(request.getSender());
        return callRequest;
    }
}
