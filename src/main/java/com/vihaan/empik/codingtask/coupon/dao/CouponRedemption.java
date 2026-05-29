package com.vihaan.empik.codingtask.coupon.dao;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "coupon_redemptions",
    indexes = {
        @Index(name = "idx_redemption_user", columnList = "user_id"),
        @Index(name = "idx_coupon", columnList = "coupon_id")
    }
)
@Getter
@Setter(AccessLevel.PACKAGE)
@NoArgsConstructor
@AllArgsConstructor
public class CouponRedemption {

    @EmbeddedId
    private CouponRedemptionId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("couponId")
    @JoinColumn(name = "coupon_id", nullable = false)
    private Coupon coupon;

    @Builder
    public CouponRedemption(Coupon coupon, String userId) {
        this.id = new CouponRedemptionId(coupon.getId(), userId);
        this.coupon = coupon;
    }
}