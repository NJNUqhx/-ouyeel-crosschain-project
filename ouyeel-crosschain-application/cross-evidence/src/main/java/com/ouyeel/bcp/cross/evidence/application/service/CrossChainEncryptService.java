package com.ouyeel.bcp.cross.evidence.application.service;

import com.ouyeel.bcp.cross.evidence.protocol.AccountResponse;
import com.ouyeel.bcp.cross.evidence.sdk.AccountSDK;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CrossChainEncryptService {
    private final AccountSDK accountSDK;
    @Autowired
    public CrossChainEncryptService(AccountSDK accountSDK) {
        this.accountSDK = accountSDK;
    }
    /**
     * 加密交易
     * @param transaction 交易
     */
    public void encryptTransaction(Transaction transaction) {
        try {
            AccountResponse accountResponse = accountSDK.encryptTransaction(transaction);

            if (accountResponse.getCode() == Code.ACCOUNT_MANAGER_SUCCESS.getCode()) {
                transaction.setSign(accountResponse.getResult()[0]);
            } else {
                log.error("[应用Service] 加密失败 , code={}", accountResponse.getCode());
                throw new CrossChainApplicationException(Code.APPLICATION_ENCRYPT_ERROR.getCode(), Code.APPLICATION_ENCRYPT_ERROR.getMessage());
            }
        } catch (Exception e) {
            log.error("[应用Service] 加密异常", e);
            throw new CrossChainApplicationException(Code.APPLICATION_ENCRYPT_ERROR.getCode(), Code.APPLICATION_ENCRYPT_ERROR.getMessage());
        }
    }


    /**
     * 加密请求
     * @param callRequest 加密请求
     */
    public void encryptCallRequest(CallRequest callRequest) {
        try {
            AccountResponse accountResponse = accountSDK.encryptCallRequest(callRequest);

            if (accountResponse.getCode() == Code.ACCOUNT_MANAGER_SUCCESS.getCode()) {
                callRequest.setSign(accountResponse.getResult()[0]);
            } else {
                log.error("[应用Service] 请求加密失败 code={}", accountResponse.getCode());
                throw new CrossChainApplicationException(Code.APPLICATION_ENCRYPT_ERROR.getCode(), Code.APPLICATION_ENCRYPT_ERROR.getMessage());
            }
        } catch (Exception e) {
            log.error("[应用Service] 请求加密异常", e);
            throw new CrossChainApplicationException(Code.APPLICATION_ENCRYPT_ERROR.getCode(), Code.APPLICATION_ENCRYPT_ERROR.getMessage());
        }
    }
}
