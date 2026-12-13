package com.shinobiverse.team_service.exception;

public class ShinobiServiceUnavailableException extends RuntimeException {

    public ShinobiServiceUnavailableException(String message) {
        super(message);
    }

    public ShinobiServiceUnavailableException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}