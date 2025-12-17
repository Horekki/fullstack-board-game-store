package com.boardgames.backend.exception;

/**
 * Исключение для случаев некорректного запроса
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

