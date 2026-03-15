package com.ouyeel.bcp.cross.evidence.application.task.service;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncTransaction;
import com.ouyeel.bcp.cross.evidence.application.task.entity.TaskEntity;
import com.ouyeel.bcp.cross.evidence.application.task.repository.TaskRepository;
import com.ouyeel.bcp.cross.evidence.application.utils.SerializationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class TaskRegistrar {
    private static final String TASK_TYPE_CREATE_EVIDENCE = "CREATE_EVIDENCE";
    private static final String TASK_TYPE_SYNC_EVIDENCE = "SYNC_EVIDENCE";

    private final ConcurrentHashMap<String, AsyncTransaction> createEvidenceTasks = new ConcurrentHashMap();
    private final ConcurrentHashMap<String, AsyncTransaction> syncEvidenceTasks = new ConcurrentHashMap();
    private final SerializationUtil serializationUtil;
    private final TaskRepository createEvidenceTaskRepository;
    private final TaskRepository syncEvidenceTaskRepository;
    private final TransactionTemplate transactionTemplate;

    public TaskRegistrar(SerializationUtil serializationUtil, TaskRepository createEvidenceTaskRepository, TaskRepository syncEvidenceTaskRepository, TransactionTemplate transactionTemplate) {
        this.serializationUtil = serializationUtil;
        this.createEvidenceTaskRepository = createEvidenceTaskRepository;
        this.syncEvidenceTaskRepository = syncEvidenceTaskRepository;
        this.transactionTemplate = transactionTemplate;
    }

    // 注册一个异步上链任务
    public void registerCreateEvidenceTask(AsyncTransaction asyncTransaction) {
        String taskId = TaskManager.generateTaskId(asyncTransaction.toString());
        // 检查任务是否已经存在
        if (createEvidenceTasks.contains(taskId)) {
            log.warn("任务已经存在: {}", taskId);
            return;
        }
        TaskEntity entity = new TaskEntity();
        entity.setTaskType(TASK_TYPE_CREATE_EVIDENCE);
        entity.setTaskId(taskId);
        entity.setTransaction(serializationUtil.serializeToString(asyncTransaction));
        transactionTemplate.execute(status -> {
            createEvidenceTaskRepository.save(entity);
            createEvidenceTasks.put(taskId, asyncTransaction);
            return null;
        });
    }

    //注册一个存证同步的任务
    public void registerSyncEvidenceTask(AsyncTransaction asyncTransaction) {
        String taskId = TaskManager.generateTaskId(asyncTransaction.toString());
        // 检查任务是否已经存在
        if (syncEvidenceTasks.contains(taskId)) {
            log.warn("任务已经存在: {}", taskId);
            return;
        }
        TaskEntity entity = new TaskEntity();
        entity.setTaskType(TASK_TYPE_SYNC_EVIDENCE);
        entity.setTaskId(taskId);
        entity.setTransaction(serializationUtil.serializeToString(asyncTransaction));
        transactionTemplate.execute(status -> {
            syncEvidenceTaskRepository.save(entity);
            syncEvidenceTasks.put(taskId, asyncTransaction);
            return null;
        });
    }

    public ConcurrentHashMap<String, AsyncTransaction> getCreateEvidenceTasks() {
        return createEvidenceTasks;
    }

    public ConcurrentHashMap<String, AsyncTransaction> getSyncEvidenceTasks() {
        return syncEvidenceTasks;
    }

    // 从数据库中恢复任务
    public void loadTasksFromDB() {
        log.info("从数据库加载任务数据");
        createEvidenceTaskRepository.findByTaskType(TASK_TYPE_CREATE_EVIDENCE)
                .forEach(task -> createEvidenceTasks.put(task.getTaskId(), serializationUtil.deserializeFromJson(task.getTransaction(), AsyncTransaction.class)));
        syncEvidenceTaskRepository.findByTaskType(TASK_TYPE_SYNC_EVIDENCE)
                .forEach(task -> syncEvidenceTasks.put(task.getTaskId(), serializationUtil.deserializeFromJson(task.getTransaction(), AsyncTransaction.class)));
        log.debug("加载完成，createEvidenceTaskIds: {}, syncEvidenceTaskIds: {}",
                createEvidenceTasks.size(), syncEvidenceTasks.size());
    }

    // 删除异步上链任务
    public void removeCreateEvidenceTask(String taskId) {
        log.debug("移除多链路由上链任务: taskId={}", taskId);
        transactionTemplate.execute(status -> {
            createEvidenceTaskRepository.deleteByTaskId(taskId);
            createEvidenceTasks.remove(taskId);
            return null;
        });
    }

    //删除存证同步任务
    public void removeSyncEvidenceTask(String taskId) {
        log.debug("移除多链同步存证任务: taskId={}", taskId);
        transactionTemplate.execute(status -> {
            syncEvidenceTaskRepository.deleteByTaskId(taskId);
            syncEvidenceTasks.remove(taskId);
            return null;
        });
    }
}