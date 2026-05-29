package com.vihaan.empik.codingtask.error;

public class CouponUsedByUserException extends CouponException {
    public CouponUsedByUserException(String userId, String couponCode) {
        super(
            String.format("User '%s' has already redeemed coupon '%s'", userId, couponCode),
            "Coupon has already been used by that user"
        );
    }
}
