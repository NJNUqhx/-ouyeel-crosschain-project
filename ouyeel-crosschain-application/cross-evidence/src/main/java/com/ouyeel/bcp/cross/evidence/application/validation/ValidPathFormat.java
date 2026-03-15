package com.ouyeel.bcp.cross.evidence.application.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = PathFormatValidator.class)
public @interface ValidPathFormat {
    String message() default "path 格式无效（需为 业务名.链名.资源名）";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
