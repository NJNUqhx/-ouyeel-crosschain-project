package com.ouyeel.bcp.cross.evidence.application.validation;

import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Locale;

@Component
public class BusinessDataValidator implements ConstraintValidator<ValidBusinessData, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return false;
        JSONObject json;
        try {
            json = JSONObject.parseObject(value);
        } catch (Exception e) {
            return false;
        }
        try {
            for (String key : json.keySet()) {
                if ("status".equalsIgnoreCase(key) || "createTime".equalsIgnoreCase(key) || "updateTime".equalsIgnoreCase(key)) {
                    throw new Exception("JSON 字段 " + key + " 与系统关键字重复");
                }
            }
        } catch (Exception e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(e.getMessage())
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
