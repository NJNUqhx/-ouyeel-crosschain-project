package com.ouyeel.bcp.cross.evidence.application.retry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface RetryTaskRepository extends JpaRepository<ChainRetryTaskEntity, Long> {

    void deleteByTaskId(String taskId);

    ChainRetryTaskEntity findByTaskId(String taskId);
}