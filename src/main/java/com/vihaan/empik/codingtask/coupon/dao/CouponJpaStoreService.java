package com.vihaan.empik.codingtask.coupon.dao;

import com.vihaan.empik.codingtask.error.CouponUsedByUserException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class CouponJpaStoreService implements CouponStoreService {

    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository couponRedemptionRepository;

    @Override
    public Optional<Coupon> findByCode(String code) {
        return couponRepository.findByCode(code);
    }

    @Override
    public boolean hasUserRedeemed(UUID couponId, String userId) {
        return couponRedemptionRepository.existsByIdCouponIdAndIdUserId(couponId, userId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveRedemption(Coupon coupon, String userId) {
        CouponRedemption redemption = CouponRedemption.builder()
                .coupon(coupon)
                .userId(userId)
                .build();
        try {
            couponRedemptionRepository.saveAndFlush(redemption);
        } catch (DataIntegrityViolationException e) {
            throw new CouponUsedByUserException(userId, coupon.getCode());
        }
    }

    @Override
    @Transactional
    public Coupon saveCoupon(String couponCode, String countryCode, int maxUsages) {
        return couponRepository.saveAndFlush(Coupon.builder()
            .countryCode(countryCode)
            .maxUsages(maxUsages)
            .code(couponCode.toUpperCase())
            .build());
    }
}

