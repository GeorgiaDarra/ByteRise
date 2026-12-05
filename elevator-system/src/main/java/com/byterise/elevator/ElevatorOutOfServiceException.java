package com.byterise.elevator;

public class ElevatorOutOfServiceException extends Exception {
    public ElevatorOutOfServiceException(String message) {
        super(message);
    }

    public ElevatorOutOfServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
