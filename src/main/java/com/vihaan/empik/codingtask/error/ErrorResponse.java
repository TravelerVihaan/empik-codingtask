package com.vihaan.empik.codingtask.error;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Standard error response")
public record ErrorResponse(
    @Schema(description = "HTTP status code", example = "404")
    int status,
    @Schema(description = "Error category", example = "Not Found")
    String error,
    @Schema(description = "Human-readable error message", example = "The coupon with code ABC123 does not exist")
    String message,
    @Schema(description = "Timestamp of the error occurrence")
    Instant timestamp
) {
    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(status, error, message, Instant.now());
    }
}