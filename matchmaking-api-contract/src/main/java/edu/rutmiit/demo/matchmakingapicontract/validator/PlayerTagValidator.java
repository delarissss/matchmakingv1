package edu.rutmiit.demo.matchmakingapicontract.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PlayerTagValidator implements ConstraintValidator<ValidPlayerTag, String> {
    private static final Pattern TAG_PATTERN = Pattern.compile("^[a-zA-Z0-9а-яА-ЯёЁ]{3,16}#[a-zA-Z0-9]{3,5}$");
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null || s.isBlank()) {
            return true;
        }
        return TAG_PATTERN.matcher(s).matches();
    }
}
