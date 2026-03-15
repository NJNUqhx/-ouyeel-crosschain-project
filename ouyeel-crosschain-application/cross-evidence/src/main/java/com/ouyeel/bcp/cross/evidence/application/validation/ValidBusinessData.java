package com.ouyeel.bcp.cross.evidence.application.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = BusinessDataValidator.class)
public @interface ValidBusinessData {
    String message() default "businessData 格式解析错误（需为 JSON 字符串）";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
