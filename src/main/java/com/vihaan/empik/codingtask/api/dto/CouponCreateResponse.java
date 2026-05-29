package com.vihaan.empik.codingtask.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Response payload after creating a coupon")
public record CouponCreateResponse(
    @Schema(description = "Timestamp when the coupon was created")
    @JsonProperty("created_at")
    Instant createdAt,
    @Schema(description = "Unique coupon code", example = "ABC123XYZ")
    String code,
    @Schema(description = "ISO 3166-1 alpha-2 country code for which the coupon is valid", example = "PL")
    @JsonProperty("country_code")
    String countryCode
) {
}
