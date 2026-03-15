package com.ouyeel.bcp.cross.evidence.application.validation;

import com.ouyeel.bcp.cross.evidence.utils.DatetimeUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class InvokeTimeValidator implements ConstraintValidator<ValidInvokeTime, String> {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Value("${validation.invoke-time.max-diff-seconds:300}")
    private long maxTimeDiff;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return false;
        try {
            long seconds = DatetimeUtil.calculateSecondsBetween(value, DatetimeUtil.getCurrentDatetime());
            return seconds < maxTimeDiff && seconds >= -10;
        } catch (Exception e) {
            return false;
        }
    }
}
