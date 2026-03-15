package com.ouyeel.bcp.cross.evidence.application.task.repository;

import com.ouyeel.bcp.cross.evidence.application.task.entity.ReceiptEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReceiptRepository extends JpaRepository<ReceiptEntity, String> {

    @Modifying
    void deleteByTaskId(String taskId);

    boolean existsByTaskId(String taskId);

    @Modifying
    @Query("DELETE FROM ReceiptEntity r WHERE r.taskId IN :taskIds")
    void deleteAllByTaskIds(@Param("taskIds") List<String> taskIds);
}