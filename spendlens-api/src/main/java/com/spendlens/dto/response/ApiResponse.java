package com.spendlens.dto.response;

/**
 * Standard API response envelope.
 * All responses — success and error — use this shape:
 * { "data": ..., "error": ..., "meta": {} }
 *
 * AD-6: enforced globally via GlobalExceptionHandler.
 */
public record ApiResponse<T>(T data, ErrorResponse error, Object meta) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(data, null, new Object());
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(null, new ErrorResponse(code, message, new Object()), new Object());
    }

    public record ErrorResponse(String code, String message, Object details) {}
}
