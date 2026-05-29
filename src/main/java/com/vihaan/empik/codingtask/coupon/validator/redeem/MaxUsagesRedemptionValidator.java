package com.vihaan.empik.codingtask.coupon.validator.redeem;

import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.coupon.CouponRedeemUserData;
import com.vihaan.empik.codingtask.error.CouponUsedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
@Qualifier("maxUsagesValidator")
public class MaxUsagesRedemptionValidator implements CouponRedemptionValidator {

    @Override
    public void validate(Coupon coupon, CouponRedeemUserData userData) {
        if (coupon.getUsages() >= coupon.getMaxUsages()) {
            throw new CouponUsedException(coupon.getCode(), coupon.getMaxUsages());
        }
    }
}
