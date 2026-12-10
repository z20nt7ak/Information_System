package org.example.exception;

public class ObjectIsntChangeException extends IllegalStateException {
  public ObjectIsntChangeException(String message) {
    super(message);
  }
}
