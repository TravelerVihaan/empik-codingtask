package com.vihaan.empik.codingtask.coupon.validator.redeem;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.vihaan.empik.codingtask.coupon.CouponRedeemUserData;
import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.error.CouponCountryCodeException;

@Component
@Order(10)
@Qualifier("countryCodeValidator")
public class CountryCodeRedemptionValidator implements CouponRedemptionValidator {

    @Override
    public void validate(Coupon coupon, CouponRedeemUserData userData) {
        var couponCountryCode = coupon.getCountryCode();
        var userCountryCode = userData.userCountryCode();

        if (!Objects.equals(couponCountryCode, userCountryCode)) {
            throw new CouponCountryCodeException(coupon.getCode(), couponCountryCode, userCountryCode);
        }
    }
}
