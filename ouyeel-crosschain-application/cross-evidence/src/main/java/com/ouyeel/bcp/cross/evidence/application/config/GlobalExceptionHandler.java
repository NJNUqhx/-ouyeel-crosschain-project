package com.ouyeel.bcp.cross.evidence.application.config;

import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationException(MethodArgumentNotValidException ex) {
        List<FieldError> errors = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            FieldError fieldError = new FieldError(
                    ((FieldError) error).getField(),
                    Objects.requireNonNull(error.getCode()),
                    Objects.requireNonNull(error.getDefaultMessage())
            );
            errors.add(fieldError);
        });

        if (Objects.requireNonNull(errors.get(0).getDefaultMessage()).startsWith("CreateEvidence") || Objects.requireNonNull(errors.get(0).getDefaultMessage()).startsWith("SyncEvidence") || Objects.requireNonNull(errors.get(0).getDefaultMessage()).startsWith("Transaction")) {
            Receipt receipt = new Receipt(Code.APPLICATION_PARAMS_VALIDATE_FAIL);

            String[] result = new String[errors.size()];
            for (int i = 0; i < errors.size(); i++) {
                result[i] = errors.get(i).getDefaultMessage();
            }
            receipt.setResult(result);
            log.error("[应用层] 参数校验失败：{}", receipt);
            return ResponseEntity.ok(receipt);
        } else {
            CallResponse callResponse = new CallResponse(Code.APPLICATION_PARAMS_VALIDATE_FAIL);

            String[] result = new String[errors.size()];
            for (int i = 0; i < errors.size(); i++) {
                result[i] = errors.get(i).getDefaultMessage();
            }
            callResponse.setResult(result);
            log.error("[应用层] 参数校验失败：{}", callResponse);
            return ResponseEntity.ok(callResponse);
        }
    }
}
