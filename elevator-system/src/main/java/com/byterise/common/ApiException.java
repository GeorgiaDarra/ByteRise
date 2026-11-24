package com.byterise.common;

public class ApiException extends Exception {
    private static final long serialVersionUID = 1L;
    private final int statusCode;

    public ApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }
    public int status() {
        return statusCode;
    }
}
