package com.karthik.securebank360.exception;

// Thrown when the request breaks a business rule (bad amount, low balance...) -> HTTP 400
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
