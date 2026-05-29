package com.vihaan.empik.codingtask.coupon;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.coupon.dao.CouponStoreService;
import com.vihaan.empik.codingtask.coupon.generator.CouponGenerator;
import com.vihaan.empik.codingtask.coupon.validator.create.CouponCreateValidator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponCreateService {

    private final CouponStoreService couponStoreService;
    private final CouponGenerator couponGenerator;
    private final List<CouponCreateValidator> validators;

    public Coupon createCoupon(CouponCreateData couponCreateData) {

        validators.forEach(v -> v.validate(couponCreateData));

        String couponCode = couponGenerator.generate();


        Coupon coupon = couponStoreService.saveCoupon(couponCode, couponCreateData.countryCode(), couponCreateData.maxUsages());
        log.info("Created a coupon {} with country code {} and max usages: {}", coupon.getCode(), coupon.getCountryCode(), coupon.getUsages());
        return coupon;
    }
}