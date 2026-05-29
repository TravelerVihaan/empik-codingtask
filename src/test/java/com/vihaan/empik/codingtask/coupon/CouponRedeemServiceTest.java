package com.vihaan.empik.codingtask.coupon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.vihaan.empik.codingtask.AbstractIntegrationTest;
import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.coupon.dao.CouponStoreService;
import com.vihaan.empik.codingtask.error.CouponCountryCodeException;
import com.vihaan.empik.codingtask.error.CouponNotFoundException;
import com.vihaan.empik.codingtask.error.CouponUsedByUserException;
import com.vihaan.empik.codingtask.error.CouponUsedException;
import com.vihaan.empik.codingtask.geolocation.IpApiClient;
import com.vihaan.empik.codingtask.geolocation.dto.GeoLocationResponse;

public class CouponRedeemServiceTest extends AbstractIntegrationTest {

    private static final String CLIENT_IP_DE = "1.1.1.1";
    private static final String CLIENT_IP_PL = "2.2.2.2";
    private static final String COUNTRY_DE = "DE";
    private static final String COUNTRY_PL = "PL";

    @Autowired
    private CouponRedeemService couponRedeemService;

    @Autowired
    private CouponStoreService couponStoreService;

    @MockitoBean
    private IpApiClient ipApiClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE coupon_redemptions, coupons CASCADE");
    }

    @Test
    void shouldRedeemCouponSuccessfully() {
        mockGeoLocation(CLIENT_IP_DE, COUNTRY_DE);
        Coupon coupon = couponStoreService.saveCoupon("HAPPY01", COUNTRY_DE, 5);

        couponRedeemService.redeemCoupon(coupon.getCode(), "user-1", CLIENT_IP_DE);

        Coupon updated = couponStoreService.findByCode(coupon.getCode()).orElseThrow();
        assertThat(updated.getUsages()).isEqualTo(1);
    }

    @Test
    void shouldIncrementUsagesWithEachRedemption() {
        mockGeoLocation(CLIENT_IP_DE, COUNTRY_DE);
        Coupon coupon = couponStoreService.saveCoupon("MULTI01", COUNTRY_DE, 3);

        couponRedeemService.redeemCoupon(coupon.getCode(), "user-a", CLIENT_IP_DE);
        couponRedeemService.redeemCoupon(coupon.getCode(), "user-b", CLIENT_IP_DE);
        couponRedeemService.redeemCoupon(coupon.getCode(), "user-c", CLIENT_IP_DE);

        Coupon updated = couponStoreService.findByCode(coupon.getCode()).orElseThrow();
        assertThat(updated.getUsages()).isEqualTo(3);
    }

    @Test
    void shouldThrowCouponNotFoundExceptionForUnknownCode() {
        mockGeoLocation(CLIENT_IP_DE, COUNTRY_DE);

        assertThatThrownBy(() -> couponRedeemService.redeemCoupon("UNKNOWN", "user-1", CLIENT_IP_DE))
            .isInstanceOf(CouponNotFoundException.class)
            .hasMessageContaining("UNKNOWN");
    }

    @Test
    void shouldThrowCouponCountryCodeExceptionWhenUserCountryDoesNotMatch() {
        mockGeoLocation(CLIENT_IP_PL, COUNTRY_PL);
        Coupon coupon = couponStoreService.saveCoupon("DONLY01", COUNTRY_DE, 5);

        assertThatThrownBy(() -> couponRedeemService.redeemCoupon(coupon.getCode(), "user-1", CLIENT_IP_PL))
            .isInstanceOf(CouponCountryCodeException.class)
            .hasMessageContaining(COUNTRY_DE)
            .hasMessageContaining(COUNTRY_PL);
    }

    @Test
    void shouldThrowCouponUsedExceptionWhenMaxUsagesReached() {
        mockGeoLocation(CLIENT_IP_DE, COUNTRY_DE);
        Coupon coupon = couponStoreService.saveCoupon("MAXUSE01", COUNTRY_DE, 1);

        couponRedeemService.redeemCoupon(coupon.getCode(), "user-1", CLIENT_IP_DE);

        assertThatThrownBy(() -> couponRedeemService.redeemCoupon(coupon.getCode(), "user-2", CLIENT_IP_DE))
            .isInstanceOf(CouponUsedException.class)
            .hasMessageContaining("MAXUSE01");
    }

    @Test
    void shouldThrowCouponUsedByUserExceptionWhenSameUserRedeemsAgain() {
        mockGeoLocation(CLIENT_IP_DE, COUNTRY_DE);
        Coupon coupon = couponStoreService.saveCoupon("DUPL01", COUNTRY_DE, 5);

        couponRedeemService.redeemCoupon(coupon.getCode(), "user-dup", CLIENT_IP_DE);

        assertThatThrownBy(() -> couponRedeemService.redeemCoupon(coupon.getCode(), "user-dup", CLIENT_IP_DE))
            .isInstanceOf(CouponUsedByUserException.class)
            .hasMessageContaining("user-dup")
            .hasMessageContaining("DUPL01");
    }

    @Test
    void shouldAllowOnlyOneRedemptionUnderConcurrentRequests() throws InterruptedException {
        mockGeoLocation(CLIENT_IP_DE, COUNTRY_DE);
        Coupon coupon = couponStoreService.saveCoupon("RACE01", COUNTRY_DE, 1);

        int threadCount = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        AtomicInteger successCount = new AtomicInteger();
        List<Exception> failures = Collections.synchronizedList(new ArrayList<>());

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        for (int i = 0; i < threadCount; i++) {
            String userId = "concurrent-user-" + i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    couponRedeemService.redeemCoupon(coupon.getCode(), userId, CLIENT_IP_DE);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failures.add(e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // release all threads simultaneously
        doneLatch.await(15, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(successCount.get())
            .as("Exactly one redemption should succeed")
            .isEqualTo(1);

        assertThat(failures)
            .as("All other threads should fail with CouponUsedException")
            .hasSize(threadCount - 1)
            .allSatisfy(e -> assertThat(e).isInstanceOf(CouponUsedException.class));

        Coupon updated = couponStoreService.findByCode(coupon.getCode()).orElseThrow();
        assertThat(updated.getUsages())
            .as("Usages must not exceed maxUsages despite concurrent access")
            .isEqualTo(1);
    }

    private void mockGeoLocation(String ip, String countryCode) {
        when(ipApiClient.getLocation(ip, "countryCode,status"))
            .thenReturn(new GeoLocationResponse(countryCode, "success"));
    }
}

