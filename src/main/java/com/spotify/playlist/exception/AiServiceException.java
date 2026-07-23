package com.spotify.playlist.exception;

public class AiServiceException extends RuntimeException {

    private final AiErrorType errorType;

    public AiServiceException(String message, AiErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public AiServiceException(String message, AiErrorType errorType, Throwable cause) {
        super(message, cause);
        this.errorType = errorType;
    }

    public AiErrorType getErrorType() {
        return errorType;
    }

    public enum AiErrorType {
        TIMEOUT,
        INVALID_API_KEY,
        RATE_LIMIT,
        INVALID_RESPONSE,
        SERVICE_UNAVAILABLE,
        UNKNOWN
    }
}
