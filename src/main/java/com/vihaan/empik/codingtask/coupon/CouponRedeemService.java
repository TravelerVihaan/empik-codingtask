package com.vihaan.empik.codingtask.coupon;

import java.util.Set;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.coupon.dao.CouponStoreService;
import com.vihaan.empik.codingtask.coupon.validator.redeem.CouponRedemptionValidator;
import com.vihaan.empik.codingtask.error.CouponNotFoundException;
import com.vihaan.empik.codingtask.geolocation.GeoLocationService;
import com.vihaan.empik.codingtask.util.JpaTransactionRunner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponRedeemService {

    private final CouponStoreService couponStoreService;
    private final GeoLocationService geoLocationService;
    private final JpaTransactionRunner jpaTransactionRunner;
    private final Set<CouponRedemptionValidator> validators;

    public void redeemCoupon(@NonNull String code, @NonNull String userId, @NonNull String clientIp) {
        log.info("Redeeming coupon {} for userId {} from ip {}", code, userId, clientIp);

        String userCountryCode = geoLocationService.getIpCountryCode(clientIp);
        CouponRedeemUserData userData = new CouponRedeemUserData(userCountryCode, userId);

        jpaTransactionRunner.runInTransactionWithRetry(() -> validateAndRedeemCoupon(code, userData));
        log.info("Coupon {} redeemed by userId {}", code, userData.userId());
    }

    private void validateAndRedeemCoupon(@NonNull String code, @NonNull CouponRedeemUserData userData) {
        Coupon coupon = couponStoreService.findByCode(code).orElseThrow(() -> new CouponNotFoundException(code));
        validators.forEach(v -> v.validate(coupon, userData));
        coupon.incrementUsages();
        couponStoreService.saveRedemption(coupon, userData.userId());
    }
}
