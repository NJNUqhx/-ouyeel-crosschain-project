package com.ouyeel.bcp.cross.evidence.application.controller;

import com.ouyeel.bcp.cross.evidence.application.entity.AsyncTransaction;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.CreateEvidenceDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.SyncEvidenceDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.service.*;
import com.ouyeel.bcp.cross.evidence.application.task.service.TaskManager;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import com.ouyeel.bcp.cross.evidence.utils.TaskIdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;

@Slf4j
@RestController
@Validated
@RequestMapping("/api/sendTransaction")
public class CrossChainSendTransactionController {
    private final CrossChainOnChainService crossChainOnChainService;
    private final CrossChainSyncEvidenceService crossChainSyncEvidenceService;
    private final CrossChainValidationService crossChainValidationService;
    private final CrossChainConvertService crossChainConvertService;
    private final CrossChainEncryptService crossChainEncryptService;

    public CrossChainSendTransactionController(
            CrossChainOnChainService crossChainOnChainService,
            CrossChainSyncEvidenceService crossChainSyncEvidenceService,
            CrossChainValidationService crossChainValidationService,
            CrossChainConvertService crossChainConvertService,
            CrossChainEncryptService crossChainEncryptService) {
        this.crossChainOnChainService = crossChainOnChainService;
        this.crossChainSyncEvidenceService = crossChainSyncEvidenceService;
        this.crossChainValidationService = crossChainValidationService;
        this.crossChainConvertService = crossChainConvertService;
        this.crossChainEncryptService = crossChainEncryptService;
    }

    @PostMapping("/createEvidence")
    public ResponseEntity<Receipt> createEvidence(@Valid @RequestBody CreateEvidenceDTO createEvidenceDTO) {
        try {
            String path = createEvidenceDTO.getPath();
            String method = createEvidenceDTO.getMethod();
            CreateEvidenceRequest request = createEvidenceDTO.getRequest();

            // 1. 校验 nonce
            crossChainValidationService.validateNonce(request);

            // 2. 账户管理安全校验 签名 + 一级账户执行权限 + 二级账户执行权限
            crossChainValidationService.validateRequest(Collections.singletonList(path), request);

            // 3. 构造 Transaction 并 签名
            Transaction transaction = crossChainConvertService.convertToTransaction(path, method, request);
            crossChainEncryptService.encryptTransaction(transaction);

            // 4. 业务处理
            Receipt receipt = crossChainOnChainService.createEvidence(transaction);
            log.info("[应用Controller层] createEvidence {} 回执结果: {}", transaction, receipt);
            return ResponseEntity.ok(receipt);

        } catch (CrossChainApplicationException applicationException) {
            log.error("处理 createEvidence 失败", applicationException);
            return ResponseEntity.ok(new Receipt(applicationException.getCode(), applicationException.getMessage()));
        } catch (Exception e) {
            log.error("处理 createEvidence 失败", e);
            return ResponseEntity.ok(new Receipt(Code.UNEXPECTED_ERROR.getCode(), "服务器内部错误，详情请查看日志"));
        }
    }

    @PostMapping("/createEvidenceAsync")
    public ResponseEntity<Receipt> createEvidenceAsync(@Valid @RequestBody CreateEvidenceDTO createEvidenceDTO) {
        try {
            String path = createEvidenceDTO.getPath();
            String method = createEvidenceDTO.getMethod();
            String callBackUrl = createEvidenceDTO.getCallbackUrl();
            CreateEvidenceRequest request = createEvidenceDTO.getRequest();

            // 1. 校验 nonce
            crossChainValidationService.validateNonce(request);

            // 2. 账户管理安全校验 签名 + 一级账户执行权限 + 二级账户执行权限
            crossChainValidationService.validateRequest(Collections.singletonList(path), request);

            // 3. 构造 Transaction 并 签名
            Transaction transaction = crossChainConvertService.convertToTransaction(path, method, request);
            crossChainEncryptService.encryptTransaction(transaction);
            AsyncTransaction asyncTransaction = new AsyncTransaction(transaction, callBackUrl);

            // 4. 业务处理 异步执行
            crossChainOnChainService.createEvidenceAsync(asyncTransaction);

            String taskId = TaskManager.getTaskId(transaction);
            log.info("[应用Controller层] 注册多链路由上链任务 : {} - {}", taskId, transaction);

            // 5. 返回结果
            Receipt receipt = new Receipt(Code.ROUTER_SUCCESS);
            receipt.setResult(new String[]{TaskIdUtil.getTaskId(taskId)});
            return ResponseEntity.ok(receipt);

        } catch (CrossChainApplicationException applicationException) {
            log.error("处理 createEvidenceAsync 失败", applicationException);
            return ResponseEntity.ok(new Receipt(applicationException.getCode(), applicationException.getMessage()));
        } catch (Exception e) {
            log.error("处理 createEvidenceAsync 失败", e);
            return ResponseEntity.ok(new Receipt(300000, "服务器内部错误，详情请查看日志"));
        }
    }

    @PostMapping("/syncEvidence")
    public ResponseEntity<Receipt> syncEvidenceSync(@Valid @RequestBody SyncEvidenceDTO syncEvidenceDTO) {
        try {
            List<String> pathList = syncEvidenceDTO.getPath();
            List<String> methodList = syncEvidenceDTO.getMethod();
            // List<CreateEvidenceRequest> requestList = syncEvidenceDTO.getRequest();
            CreateEvidenceRequest request = syncEvidenceDTO.getRequest();

            // 1. 校验 nonce
            crossChainValidationService.validateNonce(request);

            // 2. 账户管理安全校验 检验签名 + 一级账户校验 + 二级账户校验
            crossChainValidationService.validateSyncEvidenceDTO(syncEvidenceDTO);

            // 3. 构造 Transaction 不需要签名
            Transaction transaction = crossChainConvertService.convertToTransaction(pathList, methodList, request);

            // 4. 业务处理
            Receipt receipt = crossChainSyncEvidenceService.syncEvidenceSync(transaction);
            log.info("[应用Controller层] syncEvidenceSync {} 回执结果: {}", transaction, receipt);
            return ResponseEntity.ok(receipt);

        } catch (CrossChainApplicationException applicationException) {
            log.error("处理 syncEvidenceSync 失败", applicationException);
            return ResponseEntity.ok(new Receipt(applicationException.getCode(), applicationException.getMessage()));
        } catch (Exception e) {
            log.error("处理 syncEvidenceSync 失败", e);
            return ResponseEntity.ok(new Receipt(Code.UNEXPECTED_ERROR.getCode(), "服务器内部错误，详情请查看日志"));
        }
    }

    @PostMapping("/syncEvidenceAsync")
    public ResponseEntity<Receipt> syncEvidenceAsync(@Valid @RequestBody SyncEvidenceDTO syncEvidenceDTO) {
        try {
            List<String> pathList = syncEvidenceDTO.getPath();
            List<String> methodList = syncEvidenceDTO.getMethod();
            String callBackUrl = syncEvidenceDTO.getCallbackUrl();
            CreateEvidenceRequest request = syncEvidenceDTO.getRequest();

            // 1. 校验 nonce
            crossChainValidationService.validateNonce(request);

            // 2. 账户管理安全校验 检验签名 + 一级账户校验 + 二级账户校验
            crossChainValidationService.validateSyncEvidenceDTO(syncEvidenceDTO);

            // 3. 构造 Transaction 不需要签名
            Transaction transaction = crossChainConvertService.convertToTransaction(pathList, methodList, request);
            AsyncTransaction asyncTransaction = new AsyncTransaction(transaction, callBackUrl);
            // 4. 异步执行
            crossChainSyncEvidenceService.syncEvidenceAsync(asyncTransaction);

            String taskId = TaskManager.getTaskId(transaction);
            log.info("[应用Controller层] syncEvidenceAsync 注册多链路由上链任务 : {} - {}", taskId, transaction);
            // 5. 返回任务编号
            Receipt receipt = new Receipt(Code.ROUTER_SUCCESS);
            receipt.setResult(new String[]{TaskIdUtil.getTaskId(taskId)});
            return ResponseEntity.ok(receipt);

        } catch (CrossChainApplicationException applicationException) {
            log.error("处理 syncEvidenceAsync 失败", applicationException);
            return ResponseEntity.ok(new Receipt(applicationException.getCode(), applicationException.getMessage()));
        } catch (Exception e) {
            log.error("处理 syncEvidenceAsync 失败", e);
            return ResponseEntity.ok(new Receipt(Code.UNEXPECTED_ERROR.getCode(), "服务器内部错误，详情请查看日志"));
        }
    }
}
