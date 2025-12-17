package com.boardgames.backend.exception;

/**
 * Исключение для случаев неавторизованного доступа
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

