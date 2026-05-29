package com.vihaan.empik.codingtask.geolocation;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.vihaan.empik.codingtask.geolocation.dto.GeoLocationResponse;

import feign.FeignException;

@FeignClient(name = "ip-api-client", url = "${geolocation.base-url:http://ip-api.com}")
public interface IpApiClient {

    @Retryable(
            retryFor = { FeignException.FeignServerException.class, feign.RetryableException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 100, multiplier = 2, maxDelay = 500)
    )
    @GetMapping("/json/{ip}")
    GeoLocationResponse getLocation(
            @PathVariable("ip") String ip,
            @RequestParam("fields") String fields
    );
}
