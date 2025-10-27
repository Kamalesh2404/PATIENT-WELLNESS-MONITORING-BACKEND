package com.cts.pwms_Backend.exception;

public class MobileNumberAlreadyExistException extends RuntimeException {
    public MobileNumberAlreadyExistException(String message) {
        super(message);
    }
}
