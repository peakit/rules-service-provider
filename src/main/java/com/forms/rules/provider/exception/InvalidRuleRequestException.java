package com.forms.rules.provider.exception;

/**
 * Exception thrown when request validation fails
 */
public class InvalidRuleRequestException extends RuntimeException {
    public InvalidRuleRequestException(String message) {
        super(message);
    }

    public InvalidRuleRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
