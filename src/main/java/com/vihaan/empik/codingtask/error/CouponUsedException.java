package com.vihaan.empik.codingtask.error;

public class CouponUsedException extends CouponException {
    public CouponUsedException(String couponCode, int maxUsages) {
        super(
            String.format("Coupon '%s' has reached its maximum usage limit of %d", couponCode, maxUsages),
            "Coupon has already been used maximum times"
        );
    }
}
