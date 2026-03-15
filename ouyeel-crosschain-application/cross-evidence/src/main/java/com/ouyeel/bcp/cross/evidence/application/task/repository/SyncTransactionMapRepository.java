package com.ouyeel.bcp.cross.evidence.application.task.repository;

import com.ouyeel.bcp.cross.evidence.application.task.entity.SyncTransactionMapEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SyncTransactionMapRepository extends JpaRepository<SyncTransactionMapEntity, Long> {
    List<SyncTransactionMapEntity> findByOriginalTaskId(String originalTaskId);
    void deleteAllByOriginalTaskId(String originalTaskId);
}