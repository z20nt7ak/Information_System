package org.example.exception;

public class ObjectInUseException extends IllegalArgumentException {
    public ObjectInUseException(String message) {
        super(message);
    }
}
