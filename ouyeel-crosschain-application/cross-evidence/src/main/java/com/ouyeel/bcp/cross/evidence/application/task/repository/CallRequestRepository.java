package com.ouyeel.bcp.cross.evidence.application.task.repository;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallRequest;
import com.ouyeel.bcp.cross.evidence.application.task.entity.CallRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public interface CallRequestRepository extends JpaRepository<CallRequestEntity, String> {
    @Modifying
    void deleteById(Integer id);

    CallRequestEntity findByPathAndCreateUser(String monitorPath, @NotNull(message = "CallRequest 发送方字段缺失") @NotBlank(message = "CallRequest 发送方不能为空") String sender);
}