package com.vihaan.empik.codingtask.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Request payload for creating a new coupon")
public record CouponCreateRequest(
    @JsonProperty("max_usages")
    @Min(1)
    @Schema(description = "Maximum number of times the coupon can be used", example = "10", minimum = "1")
    int maxUsages,

    @JsonProperty("country_code")
    @NotNull
    @Pattern(regexp = "^[A-Z]{2}$", message = "Country code must be 2 uppercase letters")
    @Schema(description = "ISO 3166-1 alpha-2 country code restricting coupon usage", example = "PL", minLength = 2, maxLength = 2)
    String countryCode
) {
}
