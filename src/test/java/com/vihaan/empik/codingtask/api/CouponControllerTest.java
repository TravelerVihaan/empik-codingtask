package com.vihaan.empik.codingtask.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.vihaan.empik.codingtask.api.dto.CouponCreateResponse;
import com.vihaan.empik.codingtask.api.mapper.CouponMapper;
import com.vihaan.empik.codingtask.coupon.CouponCreateService;
import com.vihaan.empik.codingtask.coupon.CouponRedeemService;
import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import com.vihaan.empik.codingtask.error.CouponCountryCodeException;
import com.vihaan.empik.codingtask.error.CouponNotFoundException;
import com.vihaan.empik.codingtask.error.CouponUsedByUserException;
import com.vihaan.empik.codingtask.error.CouponUsedException;

@WebMvcTest(CouponController.class)
public class CouponControllerTest {

    private static final String CREATE_URL = "/api/v1/coupon";
    private static final String REDEEM_URL = "/api/v1/coupon/redeem";
    private static final String IP_DE = "10.0.0.1";
    private static final String IP_PL = "10.0.0.2";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CouponCreateService couponCreateService;

    @MockitoBean
    private CouponRedeemService couponRedeemService;

    @MockitoBean
    private CouponMapper couponMapper;

    // =========================================================================
    // POST /api/v1/coupon  –  create
    // =========================================================================

    @Test
    void createCoupon_shouldReturn200WithCouponDetails() throws Exception {
        Coupon coupon = Coupon.builder().code("NEWCODE1").countryCode("DE").maxUsages(5).build();
        when(couponCreateService.createCoupon(any())).thenReturn(coupon);
        when(couponMapper.toCreateResponse(coupon))
            .thenReturn(new CouponCreateResponse(Instant.now(), "NEWCODE1", "DE"));

        mockMvc.perform(post(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "country_code": "DE", "max_usages": 5 }
                        """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("NEWCODE1"))
            .andExpect(jsonPath("$.country_code").value("DE"))
            .andExpect(jsonPath("$.created_at").isNotEmpty());
    }

    @Test
    void createCoupon_shouldReturn400WhenCountryCodeIsLowercase() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "country_code": "de", "max_usages": 5 }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createCoupon_shouldReturn400WhenCountryCodeIsTooLong() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "country_code": "DEU", "max_usages": 5 }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createCoupon_shouldReturn400WhenCountryCodeIsNull() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "max_usages": 5 }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createCoupon_shouldReturn400WhenMaxUsagesIsZero() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "country_code": "DE", "max_usages": 0 }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createCoupon_shouldReturn400WhenMaxUsagesIsNegative() throws Exception {
        mockMvc.perform(post(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "country_code": "DE", "max_usages": -3 }
                        """))
            .andExpect(status().isBadRequest());
    }

    // =========================================================================
    // POST /api/v1/coupon/redeem  –  redeem
    // =========================================================================

    @Test
    void redeemCoupon_shouldReturn200OnSuccess() throws Exception {
        // redeemCoupon is void — default Mockito no-op means success
        mockMvc.perform(post(REDEEM_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", IP_DE)
                .content("""
                        { "code": "REDEEMOK1", "userId": "user-1" }
                        """))
            .andExpect(status().isOk());
    }

    @Test
    void redeemCoupon_shouldReturn404WhenCouponNotFound() throws Exception {
        doThrow(new CouponNotFoundException("UNKNOWN99"))
            .when(couponRedeemService).redeemCoupon(eq("UNKNOWN99"), any(), any());

        mockMvc.perform(post(REDEEM_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", IP_DE)
                .content("""
                        { "code": "UNKNOWN99", "userId": "user-1" }
                        """))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("The coupon with code UNKNOWN99 does not exist"));
    }

    @Test
    void redeemCoupon_shouldReturn403WhenUserCountryDoesNotMatchCouponCountry() throws Exception {
        doThrow(new CouponCountryCodeException("DEONLY02", "DE", "PL"))
            .when(couponRedeemService).redeemCoupon(eq("DEONLY02"), any(), any());

        mockMvc.perform(post(REDEEM_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", IP_PL)
                .content("""
                        { "code": "DEONLY02", "userId": "user-1" }
                        """))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403))
            .andExpect(jsonPath("$.message").value("Coupon is not valid for user's country"));
    }

    @Test
    void redeemCoupon_shouldReturn400WhenCouponIsExhausted() throws Exception {
        doThrow(new CouponUsedException("MAXUSED1", 1))
            .when(couponRedeemService).redeemCoupon(eq("MAXUSED1"), any(), any());

        mockMvc.perform(post(REDEEM_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", IP_DE)
                .content("""
                        { "code": "MAXUSED1", "userId": "user-1" }
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Coupon has already been used maximum times"));
    }

    @Test
    void redeemCoupon_shouldReturn400WhenSameUserRedeemsAgain() throws Exception {
        doThrow(new CouponUsedByUserException("user-dup", "DUPUSER1"))
            .when(couponRedeemService).redeemCoupon(eq("DUPUSER1"), eq("user-dup"), any());

        mockMvc.perform(post(REDEEM_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", IP_DE)
                .content("""
                        { "code": "DUPUSER1", "userId": "user-dup" }
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Coupon has already been used by that user"));
    }

    @Test
    void redeemCoupon_shouldReturn400WhenCodeIsBlank() throws Exception {
        mockMvc.perform(post(REDEEM_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", IP_DE)
                .content("""
                        { "code": "", "userId": "user-1" }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void redeemCoupon_shouldReturn400WhenUserIdIsBlank() throws Exception {
        mockMvc.perform(post(REDEEM_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", IP_DE)
                .content("""
                        { "code": "SOMECODE", "userId": "" }
                        """))
            .andExpect(status().isBadRequest());
    }
}
