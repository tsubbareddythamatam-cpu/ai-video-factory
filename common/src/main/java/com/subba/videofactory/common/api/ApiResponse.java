package com.subba.videofactory.common.api;

import java.time.Instant;

public record ApiResponse<T>(T data, Instant timestamp) {
    public ApiResponse {
        timestamp = timestamp == null ? Instant.now() : timestamp;
    }

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data, Instant.now());
    }
}
