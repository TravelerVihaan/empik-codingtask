package com.vihaan.empik.codingtask.geolocation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.vihaan.empik.codingtask.AbstractIntegrationTest;
import com.vihaan.empik.codingtask.error.ApplicationException;
import com.vihaan.empik.codingtask.geolocation.dto.GeoLocationResponse;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@SpringBootTest
@Testcontainers
class GeoLocationServiceTest extends AbstractIntegrationTest {

    private static final String TEST_IP = "1.2.3.4";
    private static final String ANOTHER_IP = "5.6.7.8";
    private static final String COUNTRY_CODE = "PL";

    @Autowired
    private GeoLocationService geoLocationService;

    @MockitoBean
    private IpApiClient ipApiClient;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeEach
    void resetState() {
        var cache = cacheManager.getCache(GeoLocationService.CACHE_NAME);
        if (cache != null) {
            cache.clear();
        }
        circuitBreakerRegistry.circuitBreaker("geolocation").reset();
    }

    @Test
    void shouldReturnCountryCodeOnSuccessfulResponse() {
        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenReturn(new GeoLocationResponse(COUNTRY_CODE, "success"));

        String result = geoLocationService.getIpCountryCode(TEST_IP);

        assertThat(result).isEqualTo(COUNTRY_CODE);
    }

    @Test
    void shouldHandleStatusCaseInsensitively() {
        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenReturn(new GeoLocationResponse(COUNTRY_CODE, "SUCCESS"));

        assertThat(geoLocationService.getIpCountryCode(TEST_IP)).isEqualTo(COUNTRY_CODE);
    }

    @Test
    void shouldThrowApplicationExceptionWhenResponseIsNull() {
        when(ipApiClient.getLocation(eq(TEST_IP), anyString())).thenReturn(null);

        assertThatThrownBy(() -> geoLocationService.getIpCountryCode(TEST_IP))
                .isInstanceOf(ApplicationException.class);
    }

    @Test
    void shouldThrowApplicationExceptionWhenStatusIsNotSuccess() {
        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenReturn(new GeoLocationResponse(null, "fail"));

        assertThatThrownBy(() -> geoLocationService.getIpCountryCode(TEST_IP))
                .isInstanceOf(ApplicationException.class);
    }

    @Test
    void shouldCacheResultAndInvokeClientOnlyOnce() {
        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenReturn(new GeoLocationResponse(COUNTRY_CODE, "success"));

        String first  = geoLocationService.getIpCountryCode(TEST_IP);
        String second = geoLocationService.getIpCountryCode(TEST_IP);
        String third  = geoLocationService.getIpCountryCode(TEST_IP);

        assertThat(first).isEqualTo(COUNTRY_CODE);
        assertThat(second).isEqualTo(COUNTRY_CODE);
        assertThat(third).isEqualTo(COUNTRY_CODE);
        verify(ipApiClient, times(1)).getLocation(eq(TEST_IP), anyString());
    }

    @Test
    void shouldKeepSeparateCacheEntriesPerIp() {
        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenReturn(new GeoLocationResponse("PL", "success"));
        when(ipApiClient.getLocation(eq(ANOTHER_IP), anyString()))
                .thenReturn(new GeoLocationResponse("DE", "success"));

        assertThat(geoLocationService.getIpCountryCode(TEST_IP)).isEqualTo("PL");
        assertThat(geoLocationService.getIpCountryCode(ANOTHER_IP)).isEqualTo("DE");
        assertThat(geoLocationService.getIpCountryCode(TEST_IP)).isEqualTo("PL");
        assertThat(geoLocationService.getIpCountryCode(ANOTHER_IP)).isEqualTo("DE");

        verify(ipApiClient, times(1)).getLocation(eq(TEST_IP), anyString());
        verify(ipApiClient, times(1)).getLocation(eq(ANOTHER_IP), anyString());
    }

    @Test
    void shouldNotCacheFailedLookups() {
        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenReturn(new GeoLocationResponse(null, "fail"))
                .thenReturn(new GeoLocationResponse(COUNTRY_CODE, "success"));

        assertThatThrownBy(() -> geoLocationService.getIpCountryCode(TEST_IP))
                .isInstanceOf(ApplicationException.class);

        String result = geoLocationService.getIpCountryCode(TEST_IP);
        assertThat(result).isEqualTo(COUNTRY_CODE);
        verify(ipApiClient, times(2)).getLocation(eq(TEST_IP), anyString());
    }

    @Test
    void shouldThrowApplicationExceptionViaCbFallbackOnFeignServerException() {
        FeignException.ServiceUnavailable serverError =
                new FeignException.ServiceUnavailable("Service unavailable", buildFeignRequest(), null, null);

        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenThrow(serverError);

        assertThatThrownBy(() -> geoLocationService.getIpCountryCode(TEST_IP))
                .isInstanceOf(ApplicationException.class);

        // CB fallback converts the exception before Retry can act – only 1 invocation
        verify(ipApiClient, times(1)).getLocation(eq(TEST_IP), anyString());
    }

    @Test
    void shouldNotRetryOnNonRetryableException() {
        // ApplicationException is not in retry-exceptions, so no retry happens
        when(ipApiClient.getLocation(eq(TEST_IP), anyString()))
                .thenThrow(new ApplicationException());

        assertThatThrownBy(() -> geoLocationService.getIpCountryCode(TEST_IP))
                .isInstanceOf(ApplicationException.class);

        verify(ipApiClient, times(1)).getLocation(eq(TEST_IP), anyString());
    }

    private static Request buildFeignRequest() {
        return Request.create(
                Request.HttpMethod.GET,
                "http://ip-api.com/json/" + TEST_IP,
                Collections.emptyMap(),
                Request.Body.empty(),
                new RequestTemplate()
        );
    }
}

