package com.vihaan.empik.codingtask.error;

public class InvalidCouponMaxUsagesException extends CouponException {

    public InvalidCouponMaxUsagesException(int maxUsages) {
        super(
            String.format("Invalid maxUsages value '%d': must be >= 1", maxUsages),
            "Max usages must be at least 1"
        );
    }
}

