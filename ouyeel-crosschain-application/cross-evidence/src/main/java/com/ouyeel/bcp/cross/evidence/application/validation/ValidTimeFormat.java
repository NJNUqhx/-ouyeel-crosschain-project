package com.ouyeel.bcp.cross.evidence.application.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = TimeFormatValidator.class)
public @interface ValidTimeFormat {
    String message() default "时间格式无效（需为 yyyy-MM-dd HH:mm:ss）";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
