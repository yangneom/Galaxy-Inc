package com.galaxyinc.service;

/** A problem the user can fix; its message is shown on screen. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
