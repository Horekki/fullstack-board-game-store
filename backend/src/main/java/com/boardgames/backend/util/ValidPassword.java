package com.boardgames.backend.util;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация для валидации пароля
 * Пароль должен содержать не менее 8 символов, включая верхний и нижний регистр
 */
@Documented
@Constraint(validatedBy = PasswordValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {
    String message() default "Пароль должен содержать не менее 8 символов, включая верхний и нижний регистр";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

