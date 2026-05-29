package com.vihaan.empik.codingtask.error;

public class CouponNotFoundException extends CouponException {
    public CouponNotFoundException(String couponCode) {
        super(
            String.format("Coupon with code '%s' was not found in the database", couponCode),
            String.format("The coupon with code %s does not exist", couponCode)
        );
    }
}
