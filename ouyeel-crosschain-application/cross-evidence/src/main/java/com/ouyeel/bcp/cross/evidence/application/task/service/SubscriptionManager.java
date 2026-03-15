package com.ouyeel.bcp.cross.evidence.application.task.service;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallResponse;
import com.ouyeel.bcp.cross.evidence.application.task.entity.CallRequestEntity;
import com.ouyeel.bcp.cross.evidence.application.task.entity.CallResponseEntity;
import com.ouyeel.bcp.cross.evidence.application.task.repository.CallRequestRepository;
import com.ouyeel.bcp.cross.evidence.application.task.repository.CallResponseRepository;
import com.ouyeel.bcp.cross.evidence.application.utils.SerializationUtil;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SubscriptionManager {
    @Getter
    private final Map<String, AsyncCallRequest> callRequestMap = new ConcurrentHashMap<>();
    @Getter
    private final Map<String, AsyncCallResponse> callResponseMap = new ConcurrentHashMap<>();
    private final CallRequestRepository callRequestRepository;
    private final CallResponseRepository callResponseRepository;
    private final SerializationUtil serializationUtil;
    private final TransactionTemplate transactionTemplate;

    public SubscriptionManager(CallRequestRepository callRequestRepository, CallResponseRepository callResponseRepository, SerializationUtil serializationUtil, TransactionTemplate transactionTemplate) {
        this.callRequestRepository = callRequestRepository;
        this.callResponseRepository = callResponseRepository;
        this.serializationUtil = serializationUtil;
        this.transactionTemplate = transactionTemplate;
    }

    public void registerSubscribeNotificationTask(AsyncCallRequest asyncCallRequest) {
        String monitorPath = asyncCallRequest.getCallRequest().getPath();
        String callbackUrl = asyncCallRequest.getCallBackUrl();
        if (callRequestMap.containsKey(monitorPath + callbackUrl)) {
            log.warn("重复注册订阅通知任务: path={}，callbackUrl={}", monitorPath, callbackUrl);
            throw new CrossChainApplicationException(
                    Code.APPLICATION_DUPLICATE_SUBSCRIBE.getCode(),
                    Code.APPLICATION_DUPLICATE_SUBSCRIBE.getMessage());
        }
        log.info("注册订阅通知任务: path={},callbackUrl={}", monitorPath, callbackUrl);
        CallRequestEntity entity = new CallRequestEntity();
        entity.setPath(monitorPath);
        entity.setCreateUser(asyncCallRequest.getCallRequest().getSender());
        entity.setRequestData(serializationUtil.serializeToString(asyncCallRequest));
        transactionTemplate.execute(status -> {
            callRequestRepository.save(entity);
            asyncCallRequest.setId(callRequestRepository.findByPathAndCreateUser(monitorPath, asyncCallRequest.getCallRequest().getSender()).getId());
            callRequestMap.put(monitorPath + callbackUrl, asyncCallRequest);
            return null;
        });
        log.info("注册订阅通知任务: path={},callbackUrl={}，asyncCallRequest={}", monitorPath, callbackUrl, asyncCallRequest);
    }

    public void unregisterSubscribeNotificationTask(AsyncCallRequest asyncCallRequest) {
        String monitorPath = asyncCallRequest.getCallRequest().getPath();
        String callbackUrl = asyncCallRequest.getCallBackUrl();
        String monitorPathAndCallbackUrl = monitorPath + callbackUrl;
        List<String> list = new ArrayList<>(callRequestMap.keySet());
        for (String s : list) {
            log.info("订阅列表：{}", s);
        }
        if (!callRequestMap.containsKey(monitorPathAndCallbackUrl)) {
            log.warn("注销订阅通知任务失败: path={},callbackUrl={} 不存在", monitorPath, callbackUrl);
            throw new CrossChainApplicationException(
                    Code.APPLICATION_SUBSCRIBE_TASK_NOT_EXISTS.getCode(),
                    Code.APPLICATION_SUBSCRIBE_TASK_NOT_EXISTS.getMessage());
        }
        AsyncCallRequest asyncCallRequestInMap = callRequestMap.get(monitorPathAndCallbackUrl);
        log.info("注销订阅通知任务: path={},callbackUrl={}", monitorPath, callbackUrl);
        transactionTemplate.execute(status -> {
            callRequestRepository.deleteById(asyncCallRequestInMap.getId());
            callRequestMap.remove(monitorPathAndCallbackUrl);
            return null;
        });
    }
    // 向内存和数据库中添加响应
    public void addCallResponse(String pathAndUrl, AsyncCallResponse asyncCallResponse) {
        CallResponseEntity entity = new CallResponseEntity();
        entity.setPath(asyncCallResponse.getCallResponse().getPath());
        entity.setRequestId(asyncCallResponse.getRequestId());
        entity.setCallBackUrl(asyncCallResponse.getCallBackUrl());
        entity.setResponseData(serializationUtil.serializeToString(asyncCallResponse.getCallResponse()));
        transactionTemplate.execute(status -> {
            callResponseRepository.save(entity);
            callResponseMap.put(pathAndUrl, asyncCallResponse);
            return null;
        });
    }

    public void loadSubscriptionsFromDB() {
        log.info("从数据库加载订阅数据");
        callRequestRepository.findAll()
                .forEach(request -> {
                    AsyncCallRequest asyncCallRequest = serializationUtil.deserializeFromJson(request.getRequestData(), AsyncCallRequest.class);
                    asyncCallRequest.setId(request.getId());
                    callRequestMap.put(request.getPath() + asyncCallRequest.getCallBackUrl(), asyncCallRequest);
                });
        callResponseRepository.findAll()
                .forEach(response -> callResponseMap.put(response.getPath() + response.getCallBackUrl(), new AsyncCallResponse(response.getRequestId(), response.getCallBackUrl(),
                        serializationUtil.deserializeFromJson(response.getResponseData(), CallResponse.class))));
        log.debug("加载完成，callRequestMap: {}, callResponseMap: {}",
                callRequestMap.size(), callResponseMap.size());
    }
    // 从数据库中和内存中删除数据
    public void removeCallResponse(String path, String callbackUrl) {
        transactionTemplate.execute(status -> {
            callResponseRepository.deleteByPathAndCallBackUrl(path, callbackUrl);
            AsyncCallResponse response = callResponseMap.remove(path + callbackUrl);
            if (response == null) {
                log.warn("移除订阅响应失败: pathAndUrl={}", path + callbackUrl);
            }
            return null;
        });
    }
}