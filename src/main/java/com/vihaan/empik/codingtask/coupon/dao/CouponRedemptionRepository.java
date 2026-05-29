package com.vihaan.empik.codingtask.coupon.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, CouponRedemptionId> {
    boolean existsByIdCouponIdAndIdUserId(UUID couponId, String userId);
}