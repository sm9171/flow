package org.example.flow.exception;

/**
 * 확장자 관련 비즈니스 예외
 */
public class ExtensionException extends RuntimeException {
    public ExtensionException(String message) {
        super(message);
    }
}
