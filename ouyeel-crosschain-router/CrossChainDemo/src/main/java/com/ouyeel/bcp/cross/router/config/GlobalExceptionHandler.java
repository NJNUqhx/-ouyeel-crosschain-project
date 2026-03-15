package com.ouyeel.bcp.cross.router.config;

import com.ouyeel.bcp.cross.router.protocol.AccountResponse;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.protocol.CallResponse;
import com.ouyeel.bcp.cross.router.protocol.Receipt;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 全局异常处理
 * 针对校验产生的异常
 */
@RestControllerAdvice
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

        if (Objects.requireNonNull(errors.get(0).getDefaultMessage()).startsWith("AccountRequest")) {
            AccountResponse accountResponse = new AccountResponse();
            accountResponse.setCode(Code.PARAMS_VALIDATE_FAIL.getCode());
            accountResponse.setMessage(Code.PARAMS_VALIDATE_FAIL.getMessage());
            String[] result = new String[errors.size()];
            for (int i = 0; i < errors.size(); i++) {
                result[i] = errors.get(i).getDefaultMessage();
            }
            accountResponse.setResult(result);
            return ResponseEntity.ok(accountResponse);

        } else if (Objects.requireNonNull(errors.get(0).getDefaultMessage()).startsWith("Transaction")) {
            Receipt receipt = new Receipt();
            receipt.setCode(Code.PARAMS_VALIDATE_FAIL.getCode());
            receipt.setMessage(Code.PARAMS_VALIDATE_FAIL.getMessage());
            String[] result = new String[errors.size()];
            for (int i = 0; i < errors.size(); i++) {
                result[i] = errors.get(i).getDefaultMessage();
            }
            receipt.setResult(result);
            return ResponseEntity.ok(receipt);
        }
        else {
            CallResponse callResponse = new CallResponse();
            callResponse.setCode(Code.PARAMS_VALIDATE_FAIL.getCode());
            callResponse.setMessage(Code.PARAMS_VALIDATE_FAIL.getMessage());
            String[] result = new String[errors.size()];
            for (int i = 0; i < errors.size(); i++) {
                result[i] = errors.get(i).getDefaultMessage();
            }
            callResponse.setResult(result);
            return ResponseEntity.ok(callResponse);
        }
    }
}
