package com.byterise.elevator;

public class ElevatorFullException extends Exception {
    public ElevatorFullException(String message) {
        super(message);
    }

    public ElevatorFullException(String message, Throwable cause) {
        super(message, cause);
    }
}
