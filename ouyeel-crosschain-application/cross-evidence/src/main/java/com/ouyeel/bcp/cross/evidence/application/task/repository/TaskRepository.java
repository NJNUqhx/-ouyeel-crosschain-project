package com.ouyeel.bcp.cross.evidence.application.task.repository;

import com.ouyeel.bcp.cross.evidence.application.task.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, String> {
    List<TaskEntity> findByTaskType(String taskType);
    @Modifying
    void deleteByTaskId(String taskId);
}