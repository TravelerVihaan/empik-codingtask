package com.vihaan.empik.codingtask.coupon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.vihaan.empik.codingtask.AbstractIntegrationTest;
import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.coupon.dao.CouponStoreService;
import com.vihaan.empik.codingtask.coupon.generator.CouponGenerator;
import com.vihaan.empik.codingtask.error.InvalidCouponCountryCodeException;
import com.vihaan.empik.codingtask.error.InvalidCouponMaxUsagesException;
import com.vihaan.empik.codingtask.geolocation.IpApiClient;

public class CouponCreateServiceTest extends AbstractIntegrationTest {

    @Autowired
    private CouponCreateService couponCreateService;
    @Autowired
    private CouponStoreService couponStoreService;
    @MockitoBean
    private CouponGenerator couponGenerator;
    @MockitoBean
    private IpApiClient ipApiClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE coupon_redemptions, coupons CASCADE");
    }

    @Test
    void shouldCreateCoupon() {
        String lowercaseCode = "AbCdEf123XyZ";
        when(couponGenerator.generate()).thenReturn(lowercaseCode);
        CouponCreateData data = new CouponCreateData( "DE", 3);
        couponCreateService.createCoupon(data);

        Optional<Coupon> persistedByUpper = couponStoreService.findByCode("ABCDEF123XYZ");
        assertThat(persistedByUpper).isPresent();
        assertThat(persistedByUpper.get().getCode()).isEqualTo("ABCDEF123XYZ");
        assertThat(persistedByUpper.get().getMaxUsages()).isEqualTo(3);
        assertThat(persistedByUpper.get().getCountryCode()).isEqualTo("DE");

        Optional<Coupon> persistedByLower = couponStoreService.findByCode(lowercaseCode);
        assertThat(persistedByLower).isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenCountryCodeIsNull() {
        CouponCreateData data = new CouponCreateData(null, 3);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponCountryCodeException.class)
            .hasMessageContaining("null");
    }

    @Test
    void shouldThrowExceptionWhenCountryCodeIsTooShort() {
        CouponCreateData data = new CouponCreateData("D", 3);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponCountryCodeException.class)
            .hasMessageContaining("D");
    }

    @Test
    void shouldThrowExceptionWhenCountryCodeIsTooLong() {
        CouponCreateData data = new CouponCreateData("DEU", 3);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponCountryCodeException.class)
            .hasMessageContaining("DEU");
    }

    @Test
    void shouldThrowExceptionWhenCountryCodeIsLowercase() {
        CouponCreateData data = new CouponCreateData("de", 3);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponCountryCodeException.class)
            .hasMessageContaining("de");
    }

    @Test
    void shouldThrowExceptionWhenCountryCodeContainsDigits() {
        CouponCreateData data = new CouponCreateData("D1", 3);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponCountryCodeException.class)
            .hasMessageContaining("D1");
    }

    @Test
    void shouldThrowExceptionWhenCountryCodeIsBlank() {
        CouponCreateData data = new CouponCreateData("  ", 3);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponCountryCodeException.class);
    }

    // --- Max usages validation failures ---

    @Test
    void shouldThrowExceptionWhenMaxUsagesIsZero() {
        CouponCreateData data = new CouponCreateData("DE", 0);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponMaxUsagesException.class)
            .hasMessageContaining("0");
    }

    @Test
    void shouldThrowExceptionWhenMaxUsagesIsNegative() {
        CouponCreateData data = new CouponCreateData("DE", -1);
        assertThatThrownBy(() -> couponCreateService.createCoupon(data))
            .isInstanceOf(InvalidCouponMaxUsagesException.class)
            .hasMessageContaining("-1");
    }
}