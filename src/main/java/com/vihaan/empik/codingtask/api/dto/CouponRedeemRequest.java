package com.vihaan.empik.codingtask.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload for redeeming a coupon")
public record CouponRedeemRequest(
    @Schema(description = "The coupon code to redeem", example = "ABC123XYZ")
    @NotBlank String code,
    @Schema(description = "Caller's user identifier — used to enforce per-user redemption limits", example = "user-42")
    @NotBlank String userId
) {}
