package org.example.exception;

public class ValidationFileException extends IllegalArgumentException {
    public ValidationFileException(String message) {
        super(message);
    }
}
