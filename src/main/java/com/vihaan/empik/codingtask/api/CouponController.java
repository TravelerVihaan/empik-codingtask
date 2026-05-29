package com.vihaan.empik.codingtask.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vihaan.empik.codingtask.api.dto.CouponCreateRequest;
import com.vihaan.empik.codingtask.api.dto.CouponCreateResponse;
import com.vihaan.empik.codingtask.api.dto.CouponRedeemRequest;
import com.vihaan.empik.codingtask.api.mapper.CouponMapper;
import com.vihaan.empik.codingtask.config.web.ClientIp;
import com.vihaan.empik.codingtask.coupon.CouponCreateData;
import com.vihaan.empik.codingtask.coupon.CouponCreateService;
import com.vihaan.empik.codingtask.coupon.CouponRedeemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/coupon")
@RequiredArgsConstructor
@Tag(name = "Coupon", description = "Operations for creating and redeeming coupons")
public class CouponController {

    private final CouponCreateService couponCreateService;
    private final CouponRedeemService couponRedeemService;
    private final CouponMapper couponMapper;

    @Operation(summary = "Redeem a coupon", description = "Redeems a coupon by code. The client's IP address is used to verify the country.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Coupon redeemed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or coupon already used"),
        @ApiResponse(responseCode = "404", description = "Coupon not found"),
        @ApiResponse(responseCode = "403", description = "Coupon not valid for client's country")
    })
    @PostMapping("/redeem")
    public ResponseEntity<Void> redeemCoupon(
        @RequestBody @Valid CouponRedeemRequest couponRedeemRequest,
        @Parameter(hidden = true) @ClientIp String clientIp)
    {
        couponRedeemService.redeemCoupon(couponRedeemRequest.code(), couponRedeemRequest.userId(), clientIp);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Create a coupon", description = "Creates a new coupon with a maximum number of usages and a country restriction.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Coupon created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    })
    @PostMapping
    public ResponseEntity<CouponCreateResponse> createCoupon(@RequestBody @Valid CouponCreateRequest couponCreateRequest) {
        var coupon = couponCreateService.createCoupon(new CouponCreateData(couponCreateRequest.countryCode(), couponCreateRequest.maxUsages()));
        return ResponseEntity.ok(couponMapper.toCreateResponse(coupon));
    }
}
