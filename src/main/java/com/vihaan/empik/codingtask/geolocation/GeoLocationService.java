package com.vihaan.empik.codingtask.geolocation;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.vihaan.empik.codingtask.error.ApplicationException;
import com.vihaan.empik.codingtask.geolocation.dto.GeoLocationResponse;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeoLocationService {

    public static final String CACHE_NAME = "ipCountryCode";
    private static final String CIRCUIT_BREAKER_NAME = "geolocation";
    private static final String RETRY_NAME = "geolocation";
    private static final String RATE_LIMITER_NAME = "geolocation";
    private static final String FIELDS = "countryCode,status";

    private final IpApiClient ipApiClient;

    @Cacheable(cacheNames = CACHE_NAME, key = "#ip")
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "getIpCountryCodeFallback")
    @RateLimiter(name = RATE_LIMITER_NAME)
    public String getIpCountryCode(@NonNull String ip) {
        GeoLocationResponse response = ipApiClient.getLocation(ip, FIELDS);
        if (response != null && "success".equalsIgnoreCase(response.status())) {
            String countryCode = response.countryCode();
            log.info("Successfully retrieved country code {} from IP address", countryCode);
            return countryCode;
        }
        log.warn("Geolocation lookup from IP failed");
        throw new ApplicationException();
    }

    @SuppressWarnings("unused")
    private String getIpCountryCodeFallback(@NonNull String ip, Throwable ex) {
        log.error("Circuit breaker triggered for geolocation service, cause: {}", ex.getMessage());
        throw new ApplicationException(ex);
    }
}
