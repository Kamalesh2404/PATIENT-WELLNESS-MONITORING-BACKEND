package com.cts.pwms_Backend.exception;

public class PlanNameAlreadyExistException extends RuntimeException {
    public PlanNameAlreadyExistException(String message) {
        super(message);
    }
}
