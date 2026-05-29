package com.vihaan.empik.codingtask.error;

public class InvalidCouponCountryCodeException extends CouponException {

    public InvalidCouponCountryCodeException(String countryCode) {
        super(
            String.format("Invalid country code '%s': must be exactly 2 uppercase letters (ISO 3166-1 alpha-2)", countryCode),
            "Country code must be 2 uppercase letters (e.g. PL, DE, US)"
        );
    }
}

