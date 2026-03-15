package com.ouyeel.bcp.cross.router.validation;

import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

@Component
public class PathFormatValidator implements ConstraintValidator<ValidPathFormat, String> {
    private static final String PATH_REGEX =
            "^(?:[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+(?:\\.(?:[A-Za-z0-9_-]+|\\*))?)(?:\\|[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+(?:\\.(?:[A-Za-z0-9_-]+|\\*))?)*$";
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return false;
        return Pattern.matches(PATH_REGEX, value);
    }
}
