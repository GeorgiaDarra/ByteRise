package com.byterise.elevator;

public class CommandRejectedException extends Exception {
    public CommandRejectedException(String message) {
        super(message);
    }

    public CommandRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
