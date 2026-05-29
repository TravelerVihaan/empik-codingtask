package com.vihaan.empik.codingtask.error;

public class CouponCountryCodeException extends CouponException {
    public CouponCountryCodeException(String couponCode, String couponCountryCode, String userCountryCode) {
        super(
            String.format("Coupon '%s' is restricted to country '%s', but user's country is '%s'",
                couponCode, couponCountryCode, userCountryCode),
            "Coupon is not valid for user's country"
        );
    }
}
