package com.vihaan.empik.codingtask.coupon.validator.create;

import org.springframework.stereotype.Component;

import com.vihaan.empik.codingtask.coupon.CouponCreateData;
import com.vihaan.empik.codingtask.error.InvalidCouponCountryCodeException;

@Component
public class CountryCodeCreateValidator implements CouponCreateValidator {

    private static final java.util.regex.Pattern COUNTRY_CODE_PATTERN =
        java.util.regex.Pattern.compile("^[A-Z]{2}$");

    @Override
    public void validate(CouponCreateData couponCreateData) {
        if (couponCreateData.countryCode() == null || !COUNTRY_CODE_PATTERN.matcher(couponCreateData.countryCode()).matches()) {
            throw new InvalidCouponCountryCodeException(couponCreateData.countryCode());
        }
    }
}

