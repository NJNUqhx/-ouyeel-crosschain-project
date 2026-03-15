package com.ouyeel.bcp.cross.evidence.application.task.repository;

import com.ouyeel.bcp.cross.evidence.application.task.entity.CallResponseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

public interface CallResponseRepository extends JpaRepository<CallResponseEntity, String> {
    @Modifying
    void deleteByPath(String path);

    void deleteByPathAndCallBackUrl(String path,String callBackUrl);
}