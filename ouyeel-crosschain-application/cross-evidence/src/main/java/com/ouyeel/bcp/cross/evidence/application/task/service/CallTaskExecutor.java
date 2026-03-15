package com.ouyeel.bcp.cross.evidence.application.task.service;

import com.ouyeel.bcp.cross.evidence.application.config.TaskConfig;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallResponse;
import com.ouyeel.bcp.cross.evidence.application.service.CrossChainEncryptService;
import com.ouyeel.bcp.cross.evidence.application.task.repository.CallRequestRepository;
import com.ouyeel.bcp.cross.evidence.application.utils.SerializationUtil;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.sdk.RouterSDK;
import com.ouyeel.bcp.cross.evidence.utils.DatetimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class CallTaskExecutor {
    private static final String SUBSCRIBE_NOTIFICATION = "sqlcita_subscribe";

    private final SubscriptionManager subscriptionManager;
    private final CallRequestRepository callRequestRepository;
    private final SerializationUtil serializationUtil;
    private final CrossChainEncryptService encryptService;
    private final RouterSDK routerSDK;
    private final TransactionTemplate transactionTemplate;

    @Resource
    private TaskConfig taskConfig;

    public CallTaskExecutor(SubscriptionManager subscriptionManager, CallRequestRepository callRequestRepository, SerializationUtil serializationUtil, CrossChainEncryptService encryptService, RouterSDK routerSDK, TransactionTemplate transactionTemplate) {
        this.subscriptionManager = subscriptionManager;
        this.callRequestRepository = callRequestRepository;
        this.serializationUtil = serializationUtil;
        this.encryptService = encryptService;
        this.routerSDK = routerSDK;
        this.transactionTemplate = transactionTemplate;
    }
    // 定时执行查询任务
    @Async
    @Scheduled(fixedDelayString = "#{@taskConfig.callTaskExecuteInterval}")
    public void executeCallTask() {
        if (subscriptionManager.getCallRequestMap().isEmpty()) {
            return;
        }
        // 创建一个副本以避免ConcurrentModificationException
        List<String> pathAndUrlsToProcess = new ArrayList<>(subscriptionManager.getCallRequestMap().keySet());
        for (String pathAndUrl : pathAndUrlsToProcess) {
            AsyncCallRequest asyncCallRequest = subscriptionManager.getCallRequestMap().get(pathAndUrl);
            if (asyncCallRequest == null) {
                continue;
            }

            /**
             * 构造 args 顺序
             * 0: startTime
             * 1: endTime
             * 2: intervalTime
             * 3: businessType
             * 4: count
             */

            try {
                // 检查是否到达截止时间
                CallRequest callRequest = asyncCallRequest.getCallRequest();
                if (DatetimeUtil.isTimeReached(callRequest.getArgs()[1])) {
                    log.info("订阅任务到达截止时间: pathAndUrl={}, endTime={}", pathAndUrl, callRequest.getArgs()[1]);
                    subscriptionManager.unregisterSubscribeNotificationTask(asyncCallRequest);
                    continue;
                }

                // 判断是否到达间隔时间
                int count = Integer.parseInt(callRequest.getArgs()[4]);
                int interval = Integer.parseInt(callRequest.getArgs()[2]) * 1_000;
                int last_query_interval = count * taskConfig.getCall_task_execute_interval();

                if (last_query_interval < interval) {
                    // 更新间隔时间
                    String[] args = callRequest.getArgs();
                    args[4] = String.valueOf(count + 1);
                    callRequest.setArgs(args);
                    continue;
                } else {
                    log.info("订阅任务已到达间隔时间: pathAndUrl={}, last_query_interval={}, interval={}", pathAndUrl, last_query_interval, interval);
                    // 更新间隔时间
                    String[] args = callRequest.getArgs();
                    args[4] = String.valueOf(0);
                    callRequest.setArgs(args);
                }

                // 构造查询请求
                CallRequest request = new CallRequest();
                request.setPath(callRequest.getPath());
                request.setMethod(SUBSCRIBE_NOTIFICATION);
                request.setArgs(new String[]{callRequest.getArgs()[0], DatetimeUtil.getCurrentDatetime(), callRequest.getArgs()[3]});
                request.setSender(callRequest.getSender());
                encryptService.encryptCallRequest(request);
                log.info("发送订阅查询请求: {}", request);


                CallResponse response = routerSDK.call(request);
                AsyncCallResponse asyncCallResponse = new AsyncCallResponse(asyncCallRequest.getId(), asyncCallRequest.getCallBackUrl(), response);
                subscriptionManager.addCallResponse(pathAndUrl, asyncCallResponse);


            } catch (CrossChainApplicationException e) {
                log.error("订阅查询失败: pathAndUrl={}, code={}, message={}", pathAndUrl, e.getCode(), e.getMessage());
                CallResponse callResponse = new CallResponse();
                callResponse.setPath(asyncCallRequest.getCallRequest().getPath());
                callResponse.setCode(e.getCode());
                callResponse.setMessage(e.getMessage());
                subscriptionManager.addCallResponse(pathAndUrl, new AsyncCallResponse(asyncCallRequest.getId(), asyncCallRequest.getCallBackUrl(), callResponse));


            } catch (Exception e) {
                log.error("订阅查询异常: pathAndUrl={}, error={}", pathAndUrl, e.getMessage(), e);
                CallResponse callResponse = new CallResponse();
                callResponse.setPath(asyncCallRequest.getCallRequest().getPath());
                callResponse.setCode(Code.APPLICATION_EXECUTE_CALL_FAILED.getCode());
                callResponse.setMessage(e.getMessage());
                subscriptionManager.addCallResponse(pathAndUrl, new AsyncCallResponse(asyncCallRequest.getId(), asyncCallRequest.getCallBackUrl(), callResponse));
            }
        }
    }

    public CallRequestRepository getCallRequestRepository() {
        return callRequestRepository;
    }

    public SerializationUtil getSerializationUtil() {
        return serializationUtil;
    }

    public TransactionTemplate getTransactionTemplate() {
        return transactionTemplate;
    }
}