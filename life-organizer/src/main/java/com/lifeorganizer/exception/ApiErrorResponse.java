package com.lifeorganizer.exception;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String message,
        Map<String, String> fieldErrors,
        Instant timestamp
) {
    public static ApiErrorResponse of(int status, String message) {
        return new ApiErrorResponse(status, message, Map.of(), Instant.now());
    }

    public static ApiErrorResponse withFieldErrors(int status, String message, Map<String, String> fieldErrors) {
        return new ApiErrorResponse(status, message, fieldErrors, Instant.now());
    }
}
