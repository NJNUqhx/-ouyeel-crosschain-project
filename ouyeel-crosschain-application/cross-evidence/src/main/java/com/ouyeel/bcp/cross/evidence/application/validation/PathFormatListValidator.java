package com.ouyeel.bcp.cross.evidence.application.validation;

import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class PathFormatListValidator implements ConstraintValidator<ValidPathListFormat, List<String>> {
    private static final String PATH_REGEX =
            "^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+(\\|[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+)*$";

    @Override
    public boolean isValid(List<String> strings, ConstraintValidatorContext constraintValidatorContext) {
        if (strings == null) return false;
        for (String str : strings) {
            if (!Pattern.matches(PATH_REGEX, str)) {
                return false;
            }
        }
        return true;
    }
}
