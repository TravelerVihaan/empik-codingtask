package com.vihaan.empik.codingtask.coupon.validator.create;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.vihaan.empik.codingtask.coupon.CouponCreateData;
import com.vihaan.empik.codingtask.error.InvalidCouponMaxUsagesException;

@Component
@Order(2)
public class MaxUsagesCreateValidator implements CouponCreateValidator {

    @Override
    public void validate(CouponCreateData couponCreateData) {
        if (couponCreateData.maxUsages() < 1) {
            throw new InvalidCouponMaxUsagesException(couponCreateData.maxUsages());
        }
    }
}

