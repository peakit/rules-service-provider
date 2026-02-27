package com.forms.rules.provider.exception;

/**
 * Exception thrown when rule-engine-api is unreachable
 */
public class RuleEngineApiException extends RuntimeException {
    public RuleEngineApiException(String message) {
        super(message);
    }

    public RuleEngineApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
