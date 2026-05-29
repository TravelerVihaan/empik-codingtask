package com.vihaan.empik.codingtask.coupon;

import org.springframework.lang.NonNull;

public record CouponCreateData(@NonNull String countryCode, int maxUsages) {

}
