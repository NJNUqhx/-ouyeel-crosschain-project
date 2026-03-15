package com.ouyeel.bcp.cross.evidence.application.controller;

import com.ouyeel.bcp.cross.evidence.application.entity.dto.QueryEvidenceDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.SubscribeNotificationDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.UnsubscribeNotificationDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncCallRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.QueryEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.SubscribeNotificationRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.UnsubscribeNotificationRequest;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.application.service.*;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Collections;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/call")
public class CrossChainCallController {
    private final CrossChainQueryService crossChainQueryService;
    private final CrossChainValidationService crossChainValidationService;
    private final CrossChainConvertService crossChainConvertService;
    private final CrossChainEncryptService crossChainEncryptService;
    private final CrossChainSubscribeNotificationService crossChainSubscribeNotificationService;

    @Autowired
    public CrossChainCallController(CrossChainQueryService crossChainQueryService,
                                    CrossChainValidationService crossChainValidationService,
                                    CrossChainConvertService crossChainConvertService,
                                    CrossChainEncryptService crossChainEncryptService,
                                    CrossChainSubscribeNotificationService crossChainSubscribeNotificationService) {
        this.crossChainQueryService = crossChainQueryService;
        this.crossChainValidationService = crossChainValidationService;
        this.crossChainConvertService = crossChainConvertService;
        this.crossChainEncryptService = crossChainEncryptService;
        this.crossChainSubscribeNotificationService = crossChainSubscribeNotificationService;
    }

    @PostMapping("/queryEvidence")
    public ResponseEntity<CallResponse> queryEvidence(@Valid @RequestBody QueryEvidenceDTO queryEvidenceDTO) {
        try {
            String path = queryEvidenceDTO.getPath();
            String method = queryEvidenceDTO.getMethod();
            QueryEvidenceRequest request = queryEvidenceDTO.getRequest();

            // 1. 账户管理安全校验 签名 + 一级账户执行权限 + 二级账户执行权限
            crossChainValidationService.validateRequest(Collections.singletonList(path), request);

            // 2. 构造 CallRequest 并签名
            CallRequest callRequest = crossChainConvertService.convertToCallRequest(path, method, request);
            crossChainEncryptService.encryptCallRequest(callRequest);
            // 3. 业务处理
            CallResponse res = crossChainQueryService.queryEvidence(callRequest);
            log.info("[CrossChainCallController] queryEvidence 响应结果：{}",res);
            return ResponseEntity.ok(res);
        } catch (CrossChainApplicationException applicationException) {
            log.error("处理 queryEvidence 失败", applicationException);
            return ResponseEntity.ok(new CallResponse(applicationException.getCode(), applicationException.getMessage()));
        } catch (Exception e) {
            log.error("处理 queryEvidence 失败", e);
            return ResponseEntity.ok(new CallResponse(Code.UNEXPECTED_ERROR.getCode(), "服务器内部错误，详情请查看日志"));
        }
    }

    @PostMapping("/subscribe")
    public ResponseEntity<CallResponse> subscribe(@Valid @RequestBody SubscribeNotificationDTO subscribeNotificationDTO) {
        try {
            String path = subscribeNotificationDTO.getPath();
            String method = subscribeNotificationDTO.getMethod();
            String callBackUrl = subscribeNotificationDTO.getCallbackUrl();
            SubscribeNotificationRequest request = subscribeNotificationDTO.getRequest();
            // 1. 账户管理安全校验 签名 + 一级账户执行权限 + 二级账户执行权限
            crossChainValidationService.validateRequest(Collections.singletonList(path), request);

            // 2. 构造 CallRequest 并签名
            CallRequest callRequest = crossChainConvertService.convertToCallRequest(path, method, request);
            crossChainEncryptService.encryptCallRequest(callRequest);

            AsyncCallRequest asyncCallRequest = new AsyncCallRequest(callBackUrl, callRequest);
            // 3. 业务处理
            CallResponse res = crossChainSubscribeNotificationService.subscribe(asyncCallRequest);
            log.info("[CrossChainCallController] subscribe 响应结果：{}" , res);
            return ResponseEntity.ok(res);
        } catch (CrossChainApplicationException applicationException) {
            log.error("处理 subscribe 失败", applicationException);
            return ResponseEntity.ok(new CallResponse(applicationException.getCode(), applicationException.getMessage()));
        } catch (Exception e) {
            log.error("处理 subscribe 失败", e);
            return ResponseEntity.ok(new CallResponse(Code.UNEXPECTED_ERROR.getCode(), "服务器内部错误，详情请查看日志"));
        }
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<CallResponse> unsubscribe(@Valid @RequestBody UnsubscribeNotificationDTO unsubscribeNotificationDTO) {
        try {
            String path = unsubscribeNotificationDTO.getPath();
            String method = unsubscribeNotificationDTO.getMethod();
            UnsubscribeNotificationRequest request = unsubscribeNotificationDTO.getRequest();

            // 1. 账户管理安全校验 签名 + 一级账户执行权限 + 二级账户执行权限
            crossChainValidationService.validateRequest(Collections.singletonList(path), request);

            // 2. 构造 CallRequest 并签名
            CallRequest callRequest = crossChainConvertService.convertToCallRequest(path, method, request);
            crossChainEncryptService.encryptCallRequest(callRequest);
            AsyncCallRequest asyncCallRequest = new AsyncCallRequest(unsubscribeNotificationDTO.getCallbackUrl(), callRequest);
            // 3. 业务处理
            CallResponse res = crossChainSubscribeNotificationService.unsubscribe(asyncCallRequest);
            log.info("[CrossChainCallController] unsubscribe 响应结果：{}" ,res);
            return ResponseEntity.ok(res);
        } catch (CrossChainApplicationException applicationException) {
            log.error("处理 unsubscribe 失败", applicationException);
            return ResponseEntity.ok(new CallResponse(applicationException.getCode(), applicationException.getMessage()));
        } catch (Exception e) {
            log.error("处理 unsubscribe 失败", e);
            return ResponseEntity.ok(new CallResponse(Code.UNEXPECTED_ERROR.getCode(), "服务器内部错误，详情请查看日志"));
        }
    }

}
