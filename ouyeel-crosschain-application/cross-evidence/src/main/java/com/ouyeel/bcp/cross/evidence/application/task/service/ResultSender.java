package com.ouyeel.bcp.cross.evidence.application.task.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ouyeel.bcp.cross.evidence.application.config.TaskConfig;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallResponse;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncReceipt;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.utils.CallbackUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ResultSender {
    private final TaskRegistrar taskRegistrar;
    private final ReceiptManager receiptManager;
    private final SubscriptionManager subscriptionManager;
    private final CallbackUtil callbackUtil;
    private final TransactionTemplate transactionTemplate;
    private final String applicationID;

    // 添加到类成员变量
    private final Map<String, LocalDateTime> failedSyncTasks = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> failedCreateTasks = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> failedSubscribeTasks = new ConcurrentHashMap<>();
    private final TaskConfig taskConfig;

    // 修改构造函数
    public ResultSender(TaskRegistrar taskRegistrar, ReceiptManager receiptManager,
                        SubscriptionManager subscriptionManager, CallbackUtil callbackUtil,
                        TransactionTemplate transactionTemplate, TaskConfig taskConfig, @Value("#{applicationID}") String applicationID) {
        this.taskRegistrar = taskRegistrar;
        this.receiptManager = receiptManager;
        this.subscriptionManager = subscriptionManager;
        this.callbackUtil = callbackUtil;
        this.transactionTemplate = transactionTemplate;
        this.taskConfig = taskConfig;
        this.applicationID = applicationID;
    }

    // 定时发送数据
    @Scheduled(fixedDelayString = "#{@taskConfig.resultSendInterval}")
    public void sendResults() {
        sendCreateEvidenceResult();
        sendSyncEvidenceResult();
        sendSubscribeNotificationResult();
    }

    //发送异步上链的结果
    private void sendCreateEvidenceResult() {
        if (taskRegistrar.getCreateEvidenceTasks().isEmpty()) {
            return;
        }
        // 创建一个副本以避免ConcurrentModificationException
        List<String> taskIdsToProcess = new ArrayList<>(taskRegistrar.getCreateEvidenceTasks().keySet());
        for (String taskId : taskIdsToProcess) {
            // 检查任务ID是否以 applicationID 开头
            if (!taskId.startsWith(applicationID)) continue;

            AsyncReceipt asyncReceipt = receiptManager.getReceipt(taskId);
            if (asyncReceipt == null) {
                log.debug("未找到任务的回执: taskId={}", taskId);
                continue;
            }
            try {
                // 先发送回执，发送成功后再删除数据
                callbackUtil.sendReceipt(asyncReceipt);

                // 在事务中删除数据
                transactionTemplate.execute(status -> {
                    receiptManager.deleteCreateEvidenceData(taskId);
                    taskRegistrar.removeCreateEvidenceTask(taskId);
                    receiptManager.removeReceipt(taskId);
                    return null;
                });
                log.info("多链路由上链任务回执发送成功: taskId={}", taskId);
            } catch (Exception e) {
                //e.printStackTrace();
                log.error("多链路由上链任务回执发送失败:  taskId={}, error={}", taskId, e.getMessage());
                failedCreateTasks.putIfAbsent(taskId, LocalDateTime.now());
            }
        }
    }

    //发送存证同步的结果
    private void sendSyncEvidenceResult() {
        if (taskRegistrar.getSyncEvidenceTasks().isEmpty()) {
            return;
        }
        // 创建一个副本以避免ConcurrentModificationException
        List<String> taskIdsToProcess = new ArrayList<>(taskRegistrar.getSyncEvidenceTasks().keySet());
        for (String originalTaskId : taskIdsToProcess) {
            // 检查任务ID是否以 applicationID 开头
            if (!originalTaskId.startsWith(applicationID)) continue;
            List<String> childTaskIds = receiptManager.getChildTaskIds(originalTaskId);
            if (childTaskIds.isEmpty()) {
                continue;
            }
            List<AsyncReceipt> asyncReceipts = new ArrayList<>();
            for (String childTaskId : childTaskIds) {
                AsyncReceipt asyncReceipt = receiptManager.getReceipt(childTaskId);
                if (asyncReceipt != null) {
                    asyncReceipts.add(asyncReceipt);
                }
            }
            if (asyncReceipts.size() == childTaskIds.size()) {
                log.info("多链同步存证任务子交易全部处理完毕: taskId={}", originalTaskId);
                AsyncReceipt mergedReceipt = mergeReceipts(asyncReceipts);
                try {
                    // 先发送回执，发送成功后再删除数据
                    callbackUtil.sendReceipt(mergedReceipt);
                    log.info("多链同步存证任务回执发送成功: taskId={}", originalTaskId);

                    // 在事务中删除数据
                    transactionTemplate.execute(status -> {
                        receiptManager.deleteSyncEvidenceData(childTaskIds, originalTaskId);
                        taskRegistrar.removeSyncEvidenceTask(originalTaskId);
                        childTaskIds.forEach(receiptManager::removeReceipt);
                        return null;
                    });
                } catch (Exception e) {
                    log.error("多链同步存证任务回执发送失败: taskId={}, error={}", originalTaskId, e.getMessage());
                    failedSyncTasks.putIfAbsent(originalTaskId, LocalDateTime.now());
                }
            }
        }
    }

    // 将存证同步的多个回执汇总成一个大回执
    private AsyncReceipt mergeReceipts(List<AsyncReceipt> asyncReceipts) {
        Receipt receipt = new Receipt();
        receipt.setCode(Code.SUCCESS.getCode());
        receipt.setMessage(Code.SUCCESS.getMessage());
        String[] result = new String[asyncReceipts.size() + 1];
        result[0] = "receiptSize:" + asyncReceipts.size();
        // 将所有子交易的path和method用|连接
        StringBuilder pathBuilder = new StringBuilder();
        StringBuilder methodBuilder = new StringBuilder();
        for (int i = 0; i < asyncReceipts.size(); i++){
            Receipt rec = asyncReceipts.get(i).getReceipt();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("code", rec.getCode());
            jsonObject.put("message", rec.getMessage());
            jsonObject.put("result", rec.getResult());
            result[i + 1] = jsonObject.toJSONString();
            if (i > 0) {
                pathBuilder.append("|");
                methodBuilder.append("|");
            }
            pathBuilder.append(asyncReceipts.get(i).getReceipt().getPath());
            methodBuilder.append(asyncReceipts.get(i).getReceipt().getMethod());
        }
        receipt.setPath(pathBuilder.toString());
        receipt.setMethod(methodBuilder.toString());
        receipt.setResult(result);
        receipt.setArgs(asyncReceipts.get(0).getReceipt().getArgs());
        return new AsyncReceipt(asyncReceipts.get(0).getCallBackUrl(), receipt);
    }

    //发送订阅通知的结果
    private void sendSubscribeNotificationResult() {
        if (subscriptionManager.getCallRequestMap().isEmpty()) {
            return;
        }
        // 创建一个副本以避免ConcurrentModificationException
        List<String> pathAndCallbackUrls = new ArrayList<>(subscriptionManager.getCallResponseMap().keySet());
        for (String pathAndCallbackUrl : pathAndCallbackUrls) {
            try {
                AsyncCallResponse asyncCallResponse = subscriptionManager.getCallResponseMap().get(pathAndCallbackUrl);
                // 先发送回执，发送成功后再删除数据
                callbackUtil.sendCallResponse(asyncCallResponse);

                // 在事务中删除数据
                transactionTemplate.execute(status -> {
                    subscriptionManager.removeCallResponse(asyncCallResponse.getCallResponse().getPath(), asyncCallResponse.getCallBackUrl());
                    return null;
                });
            } catch (CrossChainRouterException e) {
                log.error("订阅通知任务回执发送失败: pathAndUrl={}, error={}", pathAndCallbackUrl, e.getMessage());
                failedSubscribeTasks.putIfAbsent(pathAndCallbackUrl, LocalDateTime.now());
            }
        }
    }

    // 添加定时清理任务
    @Scheduled(fixedDelayString = "#{@taskConfig.resultSendInterval}")
    public void cleanExpiredFailedTasks() {
        cleanExpiredFailedCreateTasks();
        cleanExpiredFailedSyncTasks();
        cleanExpiredFailedSubscribeTasks();
    }

    // 清理过期的创建存证失败任务
    private void cleanExpiredFailedCreateTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<String> expiredTasks = failedCreateTasks.entrySet().stream()
                .filter(entry -> ChronoUnit.HOURS.between(entry.getValue(), now) > taskConfig.getResultSendMaxRetentionHours())
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toList());

        for (String taskId : expiredTasks) {
            log.warn("多链路由上链任务回执发送失败超过{}小时，删除任务: taskId={}", taskConfig.getResultSendMaxRetentionHours(), taskId);
            transactionTemplate.execute(status -> {
                receiptManager.deleteCreateEvidenceData(taskId);
                taskRegistrar.removeCreateEvidenceTask(taskId);
                receiptManager.removeReceipt(taskId);
                failedCreateTasks.remove(taskId);
                return null;
            });
        }
    }

    // 清理过期的同步存证失败任务
    private void cleanExpiredFailedSyncTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<String> expiredTasks = failedSyncTasks.entrySet().stream()
                .filter(entry -> ChronoUnit.HOURS.between(entry.getValue(), now) > taskConfig.getResultSendMaxRetentionHours())
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toList());

        for (String originalTaskId : expiredTasks) {
            List<String> childTaskIds = receiptManager.getChildTaskIds(originalTaskId);
            if (!childTaskIds.isEmpty()) {
                log.warn("多链同步存证任务回执发送失败超过{}小时，删除任务: taskId={}", taskConfig.getResultSendMaxRetentionHours(), originalTaskId);
                transactionTemplate.execute(status -> {
                    receiptManager.deleteSyncEvidenceData(childTaskIds, originalTaskId);
                    taskRegistrar.removeSyncEvidenceTask(originalTaskId);
                    childTaskIds.forEach(receiptManager::removeReceipt);
                    failedSyncTasks.remove(originalTaskId);
                    return null;
                });
            }
        }
    }

    // 清理过期的订阅通知失败任务
    private void cleanExpiredFailedSubscribeTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<String> expiredTasks = failedSubscribeTasks.entrySet().stream()
                .filter(entry -> ChronoUnit.HOURS.between(entry.getValue(), now) > taskConfig.getResultSendMaxRetentionHours())
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toList());

        for (String pathAndCallbackUrl : expiredTasks) {
            AsyncCallResponse asyncCallResponse = subscriptionManager.getCallResponseMap().get(pathAndCallbackUrl);
            if (asyncCallResponse != null) {
                log.warn("订阅通知任务回执发送失败超过{}小时，删除任务: pathAndUrl={}", taskConfig.getResultSendMaxRetentionHours(), pathAndCallbackUrl);
                transactionTemplate.execute(status -> {
                    subscriptionManager.removeCallResponse(asyncCallResponse.getCallResponse().getPath(),
                            asyncCallResponse.getCallBackUrl());
                    failedSubscribeTasks.remove(pathAndCallbackUrl);
                    return null;
                });
            }
        }
    }
}
