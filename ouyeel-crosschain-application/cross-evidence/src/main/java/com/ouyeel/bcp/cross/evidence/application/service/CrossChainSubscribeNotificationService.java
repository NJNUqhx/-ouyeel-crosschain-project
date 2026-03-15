package com.ouyeel.bcp.cross.evidence.application.service;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallRequest;
import com.ouyeel.bcp.cross.evidence.application.task.service.TaskManager;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.utils.TaskIdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CrossChainSubscribeNotificationService {
    private final TaskManager taskManager;

    public CrossChainSubscribeNotificationService(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    /**
     * 订阅通知
     *
     * @param asyncCallRequest 订阅请求
     * @return 订阅响应
     */
    public CallResponse subscribe(AsyncCallRequest asyncCallRequest) {
        try {
            String taskId = taskManager.registerSubscribeNotificationTask(asyncCallRequest);
            log.info("[应用Service] 订阅通知 taskId={}, path={}", taskId, asyncCallRequest.getCallRequest().getPath());
            CallResponse callResponse = new CallResponse(Code.SUCCESS);
            CallRequest callRequest = asyncCallRequest.getCallRequest();
            callResponse.setMethod(callRequest.getMethod());
            callResponse.setPath(callRequest.getPath());
            callResponse.setArgs(callRequest.getArgs());
            callResponse.setResult(new String[]{TaskIdUtil.getTaskId(taskId)});
            return callResponse;
        } catch (Exception e) {
            CallResponse callResponse = new CallResponse(Code.UNEXPECTED_ERROR.getCode(), e.getMessage());
            callResponse.setMethod(asyncCallRequest.getCallRequest().getMethod());
            callResponse.setPath(asyncCallRequest.getCallRequest().getPath());
            callResponse.setArgs(asyncCallRequest.getCallRequest().getArgs());
            return callResponse;
        }

    }

    /**
     * 取消订阅通知
     *
     * @param asyncCallRequest 取消订阅请求
     * @return 取消订阅响应
     */
    public CallResponse unsubscribe(AsyncCallRequest asyncCallRequest) {
        try {
            log.info("[应用Service] 取消订阅 path={},callbackUrl={}", asyncCallRequest.getCallRequest().getPath(), asyncCallRequest.getCallBackUrl());
            taskManager.unregisterSubscribeNotificationTask(asyncCallRequest);
            CallResponse callResponse = new CallResponse(Code.SUCCESS);
            callResponse.setMethod(asyncCallRequest.getCallRequest().getMethod());
            callResponse.setPath(asyncCallRequest.getCallRequest().getPath());
            callResponse.setArgs(asyncCallRequest.getCallRequest().getArgs());
            return callResponse;
        } catch (Exception e) {
            CallResponse callResponse = new CallResponse(Code.UNEXPECTED_ERROR.getCode(), e.getMessage());
            callResponse.setMethod(asyncCallRequest.getCallRequest().getMethod());
            callResponse.setPath(asyncCallRequest.getCallRequest().getPath());
            callResponse.setArgs(asyncCallRequest.getCallRequest().getArgs());
            return callResponse;
        }
    }
}
