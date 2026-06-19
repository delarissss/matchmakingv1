package edu.rutmiit.demo.matchmakingapicontract.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PlayerTagValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPlayerTag {
    String message() default "Некорректный никнейм. Допустимый формат: никнейм - от 3 до 16 символов, русские и латинские буквы и цифры; тег игрока - от 3 до 5 символов, только латинские буквы.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
