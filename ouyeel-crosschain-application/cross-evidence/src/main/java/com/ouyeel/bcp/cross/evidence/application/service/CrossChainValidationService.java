package com.ouyeel.bcp.cross.evidence.application.service;

import com.ouyeel.bcp.cross.evidence.protocol.*;
import com.ouyeel.bcp.cross.evidence.protocol.AccountResponse;
import com.ouyeel.bcp.cross.evidence.sdk.AccountSDK;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.SyncEvidenceDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.application.utils.NonceManager;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class CrossChainValidationService {
    private final AccountSDK accountSDK;
    private final NonceManager nonceManager;

    @Autowired
    public CrossChainValidationService(AccountSDK accountSDK,NonceManager nonceManager) {
        this.nonceManager = nonceManager;
        this.accountSDK = accountSDK;
    }

    /**
     * 校验多链路由上链请求体的 nonce
     *
     * @param request 请求体
     */
    public void validateNonce(CreateEvidenceRequest request) {
        nonceManager.validateNonce(request);
    }

    /**
     * 校验多链路由上链请求体的 nonce
     *
     * @param request 请求体
     */
    public void validateNonce(List<CreateEvidenceRequest> request) {
        for (CreateEvidenceRequest req : request) {
            validateNonce(req);
        }
    }

    /**
     * 校验应用层请求体签名
     *
     * @param request 应用层请求体
     */
    public void validateRequest(List<String> paths, Object request) {
        if (request instanceof CrossChainSign) {
            ValidationRequest validationRequest = new ValidationRequest(paths, ((CrossChainSign) request).getSender(), ((CrossChainSign) request).prepareSigningData(), ((CrossChainSign) request).retrieveSignedData(), ((CrossChainSign) request).getType());
            AccountResponse accountResponse = accountSDK.validateApplicationRequest(validationRequest);
            if (accountResponse.getCode() != Code.ACCOUNT_MANAGER_SUCCESS.getCode()) {
                throw new CrossChainApplicationException(accountResponse.getCode(), accountResponse.getMessage());
            }
        } else {
            throw new CrossChainApplicationException(Code.OBJECT_NOT_INSTANCEOF_CROSSCHAINSIGN);
        }
    }

    /**
     * 校验多链同步存证请求体
     *
     * @param syncEvidenceDTO 多链同步存证请求体
     */
    public void validateSyncEvidenceDTO(SyncEvidenceDTO syncEvidenceDTO) {
        List<String> path = syncEvidenceDTO.getPath();
        List<String> method = syncEvidenceDTO.getMethod();
        CreateEvidenceRequest request = syncEvidenceDTO.getRequest();

        if (path.size() != method.size()) {
            throw new CrossChainApplicationException(Code.APPLICATION_SYNC_EVIDENCE_REQUEST_ERROR.getCode(), Code.APPLICATION_SYNC_EVIDENCE_REQUEST_ERROR.getMessage());
        }

        validateRequest(path, request);
    }

}
