package com.portfolio.datasanitizer.exception;

public class LlmResponseParsingException extends RuntimeException {
    public LlmResponseParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
