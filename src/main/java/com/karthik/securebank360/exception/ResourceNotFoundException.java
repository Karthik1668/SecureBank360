package com.karthik.securebank360.exception;

// Thrown when something the client asked for does not exist -> HTTP 404
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
