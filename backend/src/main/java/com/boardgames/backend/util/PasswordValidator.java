package com.boardgames.backend.util;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Валидатор пароля согласно BR-02:
 * Пароль должен содержать не менее 8 символов, включая верхний и нижний регистр
 */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    @Override
    public void initialize(ValidPassword constraintAnnotation) {
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isEmpty()) {
            return false;
        }

        // Минимум 8 символов
        if (password.length() < 8) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Пароль должен содержать не менее 8 символов")
                    .addConstraintViolation();
            return false;
        }

        // Проверка наличия верхнего регистра
        boolean hasUpperCase = password.chars().anyMatch(Character::isUpperCase);
        if (!hasUpperCase) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Пароль должен содержать хотя бы одну заглавную букву")
                    .addConstraintViolation();
            return false;
        }

        // Проверка наличия нижнего регистра
        boolean hasLowerCase = password.chars().anyMatch(Character::isLowerCase);
        if (!hasLowerCase) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Пароль должен содержать хотя бы одну строчную букву")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}

