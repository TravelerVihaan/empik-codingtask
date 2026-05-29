package com.vihaan.empik.codingtask.coupon.validator.redeem;

import com.vihaan.empik.codingtask.coupon.CouponRedeemUserData;
import com.vihaan.empik.codingtask.coupon.dao.CouponStoreService;
import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.error.CouponUsedByUserException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
@Qualifier("userUsagesValidator")
@RequiredArgsConstructor
public class UserUsagesRedemptionValidator implements CouponRedemptionValidator {

    private final CouponStoreService couponStoreService;

    @Override
    public void validate(Coupon coupon, CouponRedeemUserData userData) {
        if (couponStoreService.hasUserRedeemed(coupon.getId(), userData.userId())) {
            throw new CouponUsedByUserException(userData.userId(), coupon.getCode());
        }
    }
}
