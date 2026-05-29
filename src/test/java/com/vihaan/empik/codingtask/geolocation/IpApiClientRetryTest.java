package com.vihaan.empik.codingtask.geolocation;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.vihaan.empik.codingtask.AbstractIntegrationTest;
import com.vihaan.empik.codingtask.geolocation.dto.GeoLocationResponse;

import feign.FeignException;

/**
 * Integration tests for the @Retryable behaviour on IpApiClient.getLocation.
 *
 * The real Feign bean is used (NOT mocked) so that the Spring-Retry proxy is active.
 * WireMock acts as the remote ip-api.com server.
 */
@SpringBootTest(properties = "geolocation.base-url=http://localhost:${wiremock.server.port}")
@AutoConfigureWireMock(port = 0)
@Testcontainers
class IpApiClientRetryTest extends AbstractIntegrationTest {

private static final String IP = "1.2.3.4";
    private static final String URL_PATH = "/json/" + IP;
    private static final String FIELDS = "countryCode,status";
    private static final String SUCCESS_BODY = """
            {"countryCode":"PL","status":"success"}
            """;

    @Autowired
    private IpApiClient ipApiClient;

    @BeforeEach
    void resetWireMock() {
        WireMock.reset();
    }

    @Test
    void shouldRetryOnceAndSucceedAfterTransient503() {
        // First request → 503, second request → 200
        stubFor(get(urlPathEqualTo(URL_PATH))
                .inScenario("retry-success")
                .whenScenarioStateIs("Started")
                .willReturn(serverError())
                .willSetStateTo("Retry"));

        stubFor(get(urlPathEqualTo(URL_PATH))
                .inScenario("retry-success")
                .whenScenarioStateIs("Retry")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(SUCCESS_BODY)));

        GeoLocationResponse response = ipApiClient.getLocation(IP, FIELDS);

        assertThat(response.countryCode()).isEqualTo("PL");
        assertThat(response.status()).isEqualTo("success");

        WireMock.verify(2, getRequestedFor(urlPathEqualTo(URL_PATH)));
    }

    @Test
    void shouldThrowFeignExceptionAfterAllRetryAttemptsExhausted() {
        // Every request → 503
        stubFor(get(urlPathEqualTo(URL_PATH))
                .willReturn(serverError()));

        assertThatThrownBy(() -> ipApiClient.getLocation(IP, FIELDS))
                .isInstanceOf(FeignException.FeignServerException.class);

        WireMock.verify(3, getRequestedFor(urlPathEqualTo(URL_PATH)));
    }

    @Test
    void shouldNotRetryOnClientError() {
        stubFor(get(urlPathEqualTo(URL_PATH))
                .willReturn(aResponse().withStatus(400)));

        assertThatThrownBy(() -> ipApiClient.getLocation(IP, FIELDS))
                .isInstanceOf(FeignException.FeignClientException.class);

        // No retry – exactly 1 HTTP request
        WireMock.verify(1, getRequestedFor(urlPathEqualTo(URL_PATH)));
    }
}

