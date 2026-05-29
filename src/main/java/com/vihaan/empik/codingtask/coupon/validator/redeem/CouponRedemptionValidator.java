package com.vihaan.empik.codingtask.coupon.validator.redeem;

import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.coupon.CouponRedeemUserData;

public interface CouponRedemptionValidator {
    void validate(Coupon coupon, CouponRedeemUserData userData);
}
