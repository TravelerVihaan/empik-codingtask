package com.vihaan.empik.codingtask.coupon.dao;

import java.util.Optional;
import java.util.UUID;

public interface CouponStoreService {

    Optional<Coupon> findByCode(String code);

    boolean hasUserRedeemed(UUID couponId, String userId);

    void saveRedemption(Coupon coupon, String userId);

    Coupon saveCoupon(String couponCode, String countryCode, int maxUsages);
}

