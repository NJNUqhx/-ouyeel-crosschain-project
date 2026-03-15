package com.ouyeel.bcp.cross.evidence.application.task.service;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncReceipt;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncTransaction;
import com.ouyeel.bcp.cross.evidence.application.retry.BlockchainRetryService;
import com.ouyeel.bcp.cross.evidence.application.retry.ChainRetryTask;
import com.ouyeel.bcp.cross.evidence.application.service.CrossChainEncryptService;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import com.ouyeel.bcp.cross.evidence.utils.TransactionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.PostConstruct;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class TaskManager {
    private final TaskRegistrar taskRegistrar;
    private final ReceiptManager receiptManager;
    private final SubscriptionManager subscriptionManager;
    private final BlockchainRetryService blockchainRetryService;
    private final CrossChainEncryptService crossChainEncryptService;
    private final TransactionTemplate transactionTemplate;
    private final String applicationID; // 注入 applicationID
    private static String staticApplicationID;

    public TaskManager(TaskRegistrar taskRegistrar, ReceiptManager receiptManager,
                       SubscriptionManager subscriptionManager, BlockchainRetryService blockchainRetryService, CrossChainEncryptService crossChainEncryptService, TransactionTemplate transactionTemplate, @Value("#{applicationID}") String applicationID) {
        this.taskRegistrar = taskRegistrar;
        this.receiptManager = receiptManager;
        this.subscriptionManager = subscriptionManager;
        this.blockchainRetryService = blockchainRetryService;
        this.crossChainEncryptService = crossChainEncryptService;
        this.transactionTemplate = transactionTemplate;
        this.applicationID = applicationID;
    }

    @PostConstruct
    public void init() {
        log.info("启动 TaskManager");
        taskRegistrar.loadTasksFromDB();
        receiptManager.loadReceiptsFromDB();
        subscriptionManager.loadSubscriptionsFromDB();
        // 检查没有回执的任务并添加到重试队列
        checkTasksWithoutReceipts();
        log.info("TaskManager 初始化完成");
        staticApplicationID = applicationID;
    }

    // 根据任务生成唯一的taskID
    public static String generateTaskId(String task) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(task.getBytes());
            return staticApplicationID + "task-" + Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new CrossChainApplicationException(Code.APPLICATION_ERROR.getCode(), "generateTaskId error");
        }
    }

    public static String getTaskId(Transaction transaction) {
        return generateTaskId(transaction.toString());
    }

    public static String getTaskId(CallRequest callRequest) {
        return generateTaskId(callRequest.toString());
    }

    public String registerCreateEvidenceTask(AsyncTransaction asyncTransaction) {
        String taskId = generateTaskId(asyncTransaction.toString());
        taskRegistrar.registerCreateEvidenceTask(asyncTransaction);
        return taskId;
    }

    public String registerSyncEvidenceTask(AsyncTransaction asyncTransaction) {
        String taskId = generateTaskId(asyncTransaction.toString());
        taskRegistrar.registerSyncEvidenceTask(asyncTransaction);
        return taskId;
    }

    public String registerSubscribeNotificationTask(AsyncCallRequest asyncCallRequest) {
        String taskId = generateTaskId(asyncCallRequest.toString());
        subscriptionManager.registerSubscribeNotificationTask(asyncCallRequest);
        return taskId;
    }

    public void unregisterSubscribeNotificationTask(AsyncCallRequest callRequest) {
        subscriptionManager.unregisterSubscribeNotificationTask(callRequest);
    }

    public void addReceipt(String taskId, AsyncReceipt asyncReceipt) {
        receiptManager.addReceipt(taskId, asyncReceipt);
    }


    public void addChildTransaction(String originalTaskId, Transaction childTransaction) {
        receiptManager.addChildTransaction(originalTaskId, childTransaction);
    }


    /**
     * 检查没有回执的任务并添加到重试队列
     */
    private void checkTasksWithoutReceipts() {
        log.info("开始检查没有回执的任务");

        // 获取所有任务ID
        Set<String> createEvidenceTaskIds = new HashSet<>();
        // 筛选出属于本应用的多链路由上链任务ID
        taskRegistrar.getCreateEvidenceTasks().keySet().forEach(taskId -> {
            if (taskId.startsWith(applicationID)) {
                createEvidenceTaskIds.add(taskId);
            }
        });
        // 筛选出属于本应用的多链同步存证任务ID
        Set<String> syncEvidenceTaskIds = new HashSet<>();
        taskRegistrar.getSyncEvidenceTasks().keySet().forEach(taskId -> {
            if (taskId.startsWith(applicationID)) {
                syncEvidenceTaskIds.add(taskId);
            }
        });

        // 获取所有回执ID
        Set<String> receiptTaskIds = new HashSet<>();
        // 筛选出属于本应用的回执ID
        receiptManager.getAllReceiptTaskIds().forEach((taskId) -> {
            if (taskId.startsWith(applicationID)) {
                receiptTaskIds.add(taskId);
            }
        });

        // 检查创建存证任务
        int createTaskCount = 0;
        for (String taskId : createEvidenceTaskIds) {
            if (!receiptTaskIds.contains(taskId)) {
                AsyncTransaction asyncTransaction = taskRegistrar.getCreateEvidenceTasks().get(taskId);
                if (asyncTransaction != null) {
                    ChainRetryTask retryTask = new ChainRetryTask(taskId, asyncTransaction);
                    // 检查重试队列中是否已存在该任务
                    if (!blockchainRetryService.isTaskInQueue(taskId)) {
                        blockchainRetryService.enqueueTask(retryTask);
                        createTaskCount++;
                    }
                }
            }
        }

        // 检查同步存证任务的子任务
        int syncTaskCount = 0;
        ConcurrentHashMap<String, AsyncTransaction> syncEvidenceTasks = taskRegistrar.getSyncEvidenceTasks();
        for (String originalTaskId : syncEvidenceTaskIds) {
            List<String> childTaskIds = receiptManager.getChildTaskIds(originalTaskId);
            int childTaskCount = childTaskIds.size();
            for (String childTaskId : childTaskIds) {
                if (receiptTaskIds.contains(childTaskId)) {
                    childTaskCount--;
                }
            }
            if (childTaskCount == 0) continue;
            transactionTemplate.execute(status -> {
                receiptManager.deleteSyncEvidenceData(childTaskIds, originalTaskId);
                childTaskIds.forEach(receiptManager::removeReceipt);
                return null;
            });
            // 创建子任务队列
            AsyncTransaction parentTransaction = syncEvidenceTasks.get(originalTaskId);
            Transaction transaction = parentTransaction.getTransaction();
            List<String> pathList = TransactionUtil.getPathList(transaction);
            List<String> methodList = TransactionUtil.getMethodList(transaction);
            ConcurrentHashMap<String, Transaction> syncEvidenceChildTxs = new ConcurrentHashMap<>();
            for (int i = 0; i < pathList.size(); i++) {
                Transaction tx = new Transaction();
                tx.setPath(pathList.get(i));
                tx.setMethod(methodList.get(i));
                tx.setArgs(transaction.getArgs());
                tx.setSender(transaction.getSender());
                crossChainEncryptService.encryptTransaction(tx);
                String childTaskId = getTaskId(tx);
                syncEvidenceChildTxs.put(childTaskId, tx);
                addChildTransaction(originalTaskId, tx);
                ChainRetryTask ct = new ChainRetryTask(childTaskId, new AsyncTransaction(tx, parentTransaction.getCallbackUrl()));
                blockchainRetryService.enqueueTask(ct);
            }
            syncTaskCount++;
        }

        log.info("检查完成，添加了{}个创建存证重试任务和{}个同步存证重试任务", createTaskCount, syncTaskCount);
    }
}
