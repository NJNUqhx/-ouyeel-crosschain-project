package com.ouyeel.bcp.cross.evidence.application.task.service;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncReceipt;
import com.ouyeel.bcp.cross.evidence.application.task.entity.ReceiptEntity;
import com.ouyeel.bcp.cross.evidence.application.task.entity.SyncTransactionMapEntity;
import com.ouyeel.bcp.cross.evidence.application.task.repository.ReceiptRepository;
import com.ouyeel.bcp.cross.evidence.application.task.repository.SyncTransactionMapRepository;
import com.ouyeel.bcp.cross.evidence.application.utils.SerializationUtil;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ReceiptManager {
    private final Map<String, AsyncReceipt> receiptMap = new ConcurrentHashMap<>();
    private final Map<String, List<String>> syncTransactionMap = new ConcurrentHashMap<>();
    private final ReceiptRepository receiptRepository;
    private final SyncTransactionMapRepository syncTransactionMapRepository;
    private final SerializationUtil serializationUtil;
    private final TransactionTemplate transactionTemplate;

    public ReceiptManager(ReceiptRepository receiptRepository, SyncTransactionMapRepository syncTransactionMapRepository, SerializationUtil serializationUtil, TransactionTemplate transactionTemplate) {
        this.receiptRepository = receiptRepository;
        this.syncTransactionMapRepository = syncTransactionMapRepository;
        this.serializationUtil = serializationUtil;
        this.transactionTemplate = transactionTemplate;
    }

    // 添加回执信息
    public void addReceipt(String taskId, AsyncReceipt asyncReceipt) {
        ReceiptEntity entity = new ReceiptEntity();
        entity.setTaskId(taskId);
        entity.setCallBackUrl(asyncReceipt.getCallBackUrl());
        entity.setReceiptData(serializationUtil.serializeToString(asyncReceipt.getReceipt()));
        transactionTemplate.execute(status -> {
            receiptRepository.save(entity);
            receiptMap.put(taskId, asyncReceipt);
            return null;
        });
    }

    // 给父任务添加子交易
    public void addChildTransaction(String originalTaskId, Transaction childTransaction) {
        String childTaskId = TaskManager.getTaskId(childTransaction);
        SyncTransactionMapEntity entity = new SyncTransactionMapEntity();
        entity.setOriginalTaskId(originalTaskId);
        entity.setChildTaskId(childTaskId);
        transactionTemplate.execute(status -> {
            syncTransactionMapRepository.save(entity);
            syncTransactionMap.computeIfAbsent(originalTaskId, k -> Collections.synchronizedList(new ArrayList<>())).add(childTaskId);
            return null;
        });
    }

    public AsyncReceipt getReceipt(String taskId) {
        return receiptMap.get(taskId);
    }

    public List<String> getChildTaskIds(String originalTaskId) {
        return syncTransactionMap.getOrDefault(originalTaskId, Collections.emptyList());
    }

    public Map<String, List<String>> getSyncTransactionMap() {
        return syncTransactionMap;
    }

    // 从数据库中恢复回执信息
    public void loadReceiptsFromDB() {
        log.info("从数据库加载回执数据");
        receiptRepository.findAll()
                .forEach(asyncReceipt -> receiptMap.put(asyncReceipt.getTaskId(),
                        new AsyncReceipt(asyncReceipt.getCallBackUrl(), serializationUtil.deserializeFromJson(asyncReceipt.getReceiptData(), Receipt.class))));
        syncTransactionMapRepository.findAll()
                .forEach(entity -> syncTransactionMap.computeIfAbsent(entity.getOriginalTaskId(),
                        k -> Collections.synchronizedList(new ArrayList<>())).add(entity.getChildTaskId()));
        log.debug("加载完成，receiptMap: {}, syncTransactionMap: {}",
                receiptMap.size(), syncTransactionMap.size());
    }

    // 从数据库中删除上链数据
    public void deleteCreateEvidenceData(String taskId) {
        log.debug("删除多链路由上链数据: taskId={}", taskId);
        transactionTemplate.execute(status -> {
            if (receiptRepository.existsByTaskId(taskId)) {
                receiptRepository.deleteByTaskId(taskId);
            } else {
                log.warn("尝试删除不存在的回执数据: taskId={}", taskId);
            }
            return null;
        });
    }

    // 从数据库中删除存证同步的相关数据
    public void deleteSyncEvidenceData(List<String> childTaskIds, String taskId) {
        log.debug("删除多链同步存证数据: taskId={}, childTaskIds={}", taskId, childTaskIds);
        transactionTemplate.execute(status -> {
            // 过滤出存在的回执ID
            List<String> existingIds = childTaskIds.stream()
                    .filter(receiptRepository::existsByTaskId)
                    .collect(Collectors.toList());

            if (!existingIds.isEmpty()) {
                receiptRepository.deleteAllByTaskIds(existingIds);
            }

            if (childTaskIds.size() != existingIds.size()) {
                List<String> missingIds = childTaskIds.stream()
                        .filter(id -> !existingIds.contains(id))
                        .collect(Collectors.toList());
                log.warn("尝试删除不存在的回执数据: 缺失的IDs={}", missingIds);
            }
            syncTransactionMap.remove(taskId);
            syncTransactionMapRepository.deleteAllByOriginalTaskId(taskId);
            return null;
        });

    }

    // 从内存中删除回执
    public void removeReceipt(String taskId) {
        log.debug("移除回执: taskId={}", taskId);
        receiptMap.remove(taskId);
    }

    /**
     * 获取所有回执的任务ID
     *
     * @return 所有回执的任务ID列表
     */
    public List<String> getAllReceiptTaskIds() {
        return new ArrayList<>(receiptMap.keySet());
    }
}
