package com.vihaan.empik.codingtask.coupon.dao;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = Coupon.TABLE_NAME,
    indexes = {@Index(name = "idx_coupon_code", columnList = "code", unique = true)}
)
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter(AccessLevel.PACKAGE)
public class Coupon {

    static final String TABLE_NAME = "coupons";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Version
    private Integer version;

    @CreatedDate
    private Instant createdAt;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String code;

    @NotNull
    @Size(min = 2, max = 2)
    @Column(nullable = false)
    private String countryCode;

    @Min(0)
    @Column(nullable = false)
    private int usages = 0;

    @Min(1)
    @Column(nullable = false)
    private int maxUsages;

    @OneToMany(mappedBy = "coupon", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CouponRedemption> redemptions = new HashSet<>();

    @Builder
    public Coupon(String countryCode, int maxUsages, String code) {
        this.countryCode = countryCode;
        this.usages = 0;
        this.maxUsages = maxUsages;
        this.code = code;
    }

    public void incrementUsages() {
        this.usages++;
    }
}
