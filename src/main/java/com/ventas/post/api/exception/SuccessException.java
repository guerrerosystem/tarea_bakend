package com.ventas.post.api.exception;

public class SuccessException extends RuntimeException {
    /*public SuccessException(String message) {
        super(message);
    }*/
    private int statusCode;
    private String message;

    public SuccessException(int statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }
}