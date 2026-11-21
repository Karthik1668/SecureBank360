package com.karthik.securebank360.exception;

// Thrown when the data already exists (same email, same phone) -> HTTP 409
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
