package com.ouyeel.bcp.cross.router.account_manager.controller;

import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.protocol.AccountResponse;
import com.ouyeel.bcp.cross.router.account_manager.service.AccountManagerService;
import com.ouyeel.bcp.cross.router.account_manager.service.EncryptService;
import com.ouyeel.bcp.cross.router.account_manager.service.ValidationService;
import com.ouyeel.bcp.cross.router.utils.AccountUtil;
import com.ouyeel.bcp.cross.router.config.RouterConfig;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import com.ouyeel.bcp.cross.router.protocol.ValidationRequest;
import com.ouyeel.bcp.cross.router.utils.TransactionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static com.ouyeel.bcp.cross.router.common.constants.OperationType.CALL;
import static com.ouyeel.bcp.cross.router.common.constants.OperationType.SEND_TRANSACTION;

/**
 * 参数、签名校验控制层
 */
@RestController
@RequestMapping("/api/account")
@Slf4j
public class ValidationController {

    @Resource
    private ValidationService validationService;

    @Resource
    private AccountManagerService accountManagerService;

    @Resource
    private EncryptService encryptService;


    @Autowired
    private RouterConfig routerConfig;
    /**
     * 校验应用层请求体
     * @param request 请求体
     * @return 校验状态
     */
    @RequestMapping("/application/validate")
    public AccountResponse validateSignature(@RequestBody ValidationRequest request) {
        log.debug("AccountManager: /api/account/application/validate 接收到请求");
        log.debug(request.toString());
        try {
            String sender = request.getSender();

            // 1. 校验签名
            if (routerConfig.getSignatureValidation()){
                validationService.verifySignature(sender, request.getOriginalData(), request.getSignedData());
            }

            List<String> pathList = request.getPaths();
            List<String> chainList = new ArrayList<>();
            for (String path : pathList){
                chainList.add(TransactionUtil.getChain(path));
            }

            // 2. 校验一级账户访问权限
            if (routerConfig.getPrimaryAccountAccessValidation()){
                for (String chainName : chainList){
                    validationService.validatePrimaryAccountAccess(sender, chainName);
                }
            }

            // 3. 校验二级账户执行权限
            if (routerConfig.getSecondaryAccountRoleValidation()){
                for (String chainName : chainList){
                    validationService.validateSecondaryAccountRole(sender, chainName, request.getType());
                }
            }
            return new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);
        } catch (CrossChainRouterException CrossChainRouterException) {
            return new AccountResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), null);
        } catch (Exception exception) {
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }
    }

    /**
     * 校验 Transaction 的 一级账户访问权限 和 二级账户执行权限
     * @param transaction 交易体
     * @return
     */
    @RequestMapping("/transaction/validate")
    public AccountResponse validateTransaction(@RequestBody Transaction transaction) {
        try {
            log.debug("[ValidationController] 接收到 " + transaction);
            String sender = transaction.getSender();

            // 校验签名
            if (routerConfig.getSignatureValidation()){
                validationService.verifySignature(sender, transaction);
            }

            // 校验一级账户访问权限
            if (routerConfig.getPrimaryAccountAccessValidation()) {
                List<String> chainList = TransactionUtil.getChainList(transaction);
                for (String chainName : chainList) {
                    validationService.validatePrimaryAccountAccess(sender, chainName);
                }
            }

            // 校验二级账户执行权限
            if (routerConfig.getPrimaryAccountAccessValidation()) {
                List<String> chainList = TransactionUtil.getChainList(transaction);
                for (String chainName : chainList) {
                    validationService.validateSecondaryAccountRole(sender, chainName, SEND_TRANSACTION);
                }
            }

            return new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);
        } catch (CrossChainRouterException CrossChainRouterException) {
            return new AccountResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), null);
        } catch (Exception exception) {
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }
    }

    /**
     * 校验 CallRequest 的 一级账户访问权限 和 二级账户执行权限
     * @param callRequest 请求体
     * @return
     */
    @RequestMapping("/callrequest/validate")
    public AccountResponse validateCallRequest(@RequestBody CallRequest callRequest) {
        try {
            String sender = callRequest.getSender();

            // 1. 校验签名
            if (routerConfig.getSignatureValidation())
                validationService.verifySignature(sender, callRequest);

            // 2. 校验一级账户权限
            String chainName = TransactionUtil.getChain(callRequest.getPath());
            if (routerConfig.getPrimaryAccountAccessValidation())
                validationService.validatePrimaryAccountAccess(sender, chainName);

            // 3. 校验二级账户权限
            if (routerConfig.getSecondaryAccountRoleValidation())
                validationService.validateSecondaryAccountRole(sender, chainName, CALL);
            return new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);
        } catch (CrossChainRouterException CrossChainRouterException) {
            return new AccountResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), null);
        } catch (Exception exception) {
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }
    }

    @RequestMapping("/transaction/encrypt")
    public AccountResponse encryptTransaction(@RequestBody Transaction transaction) {
        try {
            // 获取私钥
            String sender = transaction.getSender();
            String encryptedPriKey = accountManagerService.getPriKey(sender);
            if (encryptedPriKey == null)
                throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PRIKEY_NULL.getCode(), Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PRIKEY_NULL.getMessage());
            String priKey = encryptService.decryptPriKey(encryptedPriKey);

            byte[] encryptData = AccountUtil.signData(priKey, transaction);
            String[] result = new String[]{AccountUtil.encodeByteArray(encryptData)};

            return new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), result);
        } catch (CrossChainRouterException CrossChainRouterException) {
            log.error("[ValidationController] 获取私钥失败", CrossChainRouterException);
            return new AccountResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), null);
        } catch (Exception exception) {
            log.error("[ValidationController] 签名失败", exception);
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }
    }

    @RequestMapping("/callrequest/encrypt")
    public AccountResponse encryptCallRequest(@RequestBody CallRequest callRequest) {
        try {
            // 获取私钥
            String sender = callRequest.getSender();
            String encryptedPriKey = accountManagerService.getPriKey(sender);
            if (encryptedPriKey == null)
                throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PRIKEY_NULL.getCode(), Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PRIKEY_NULL.getMessage());
            String priKey = encryptService.decryptPriKey(encryptedPriKey);

            byte[] encryptData = AccountUtil.signData(priKey, callRequest);
            String[] result = new String[]{AccountUtil.encodeByteArray(encryptData)};
            return new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), result);
        } catch (CrossChainRouterException CrossChainRouterException) {

            return new AccountResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), null);

        } catch (Exception exception) {
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }
    }
}
