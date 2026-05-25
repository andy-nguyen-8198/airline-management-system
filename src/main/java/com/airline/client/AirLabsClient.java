package com.airline.client;

import com.airline.model.dto.CountryResponseDTO;
import com.airline.model.dto.TimezoneResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Dedicated infrastructure client for the AirLabs Aviation API.
 *
 * Architectural note: This class introduces a new "client layer" pattern that separates
 * HTTP infrastructure concerns from business logic in ServiceImpl classes.
 * Existing services (AirlineServiceImpl, AirportServiceImpl, FlightServiceImpl) embed
 * WebClient calls directly — those can be refactored to use this client in a future sprint.
 *
 * Follows webflux-mono-pattern.md with enhanced error handling per AG-004 recommendation.
 */
@Component
@Slf4j
public class AirLabsClient {

    private static final String COUNTRIES_PATH = "/v9/countries";
    private static final String TIMEZONES_PATH = "/v9/timezones";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(25);

    private final WebClient webClient;

    @Value("${airlabs.api.key}")
    private String apiKey;

    public AirLabsClient(WebClient webClient) {
        this.webClient = webClient;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Fetches all countries from AirLabs.
     * GET /v9/countries?api_key=KEY
     */
    public Mono<CountryResponseDTO> fetchAllCountries() {
        return executeCountriesRequest(null, null, null);
    }

    /**
     * Fetches countries filtered by continent code (server-side via AirLabs).
     * GET /v9/countries?api_key=KEY&continent=AS
     *
     * @param continent one of: AF, AN, AS, EU, NA, OC, SA
     */
    public Mono<CountryResponseDTO> fetchCountriesByContinent(String continent) {
        return executeCountriesRequest(continent, null, null);
    }

    /**
     * Fetches a single country by its ISO 3166-1 alpha-2 code.
     * GET /v9/countries?api_key=KEY&code=VN
     *
     * @param code 2-letter ISO code (e.g., "VN")
     */
    public Mono<CountryResponseDTO> fetchCountryByCode(String code) {
        return executeCountriesRequest(null, code, null);
    }

    /**
     * Fetches a single country by its ISO 3166-1 alpha-3 code.
     * GET /v9/countries?api_key=KEY&code3=VNM
     *
     * @param code3 3-letter ISO code (e.g., "VNM")
     */
    public Mono<CountryResponseDTO> fetchCountryByCode3(String code3) {
        return executeCountriesRequest(null, null, code3);
    }

    // ── Timezones ─────────────────────────────────────────────────────────────

    /**
     * Fetches all timezones from AirLabs.
     * GET /v9/timezones?api_key=KEY
     *
     * AirLabs /v9/timezones provides no filter query params — country code
     * filtering is always done client-side in TimezoneServiceImpl (AG-010).
     */
    public Mono<TimezoneResponseDTO> fetchAllTimezones() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(TIMEZONES_PATH)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .onStatus(status -> status.value() == 401,
                        resp -> Mono.error(new AirLabsApiException(
                                "API key rejected (HTTP 401). Verify AIRLABS_API_KEY.")))
                .onStatus(status -> status.value() == 403,
                        resp -> Mono.error(new AirLabsApiException(
                                "Access forbidden (HTTP 403). Check plan tier for timezones endpoint.")))
                .onStatus(status -> status.value() == 429,
                        resp -> Mono.error(new AirLabsApiException(
                                "Rate limit exceeded (HTTP 429). Reduce request frequency.")))
                .onStatus(status -> status.is5xxServerError(),
                        resp -> Mono.error(new AirLabsApiException(
                                "AirLabs server error (" + resp.statusCode() + "). Service may be temporarily down.")))
                .bodyToMono(TimezoneResponseDTO.class)
                .timeout(REQUEST_TIMEOUT,
                        Mono.error(new AirLabsApiException(
                                "AirLabs request timed out after " + REQUEST_TIMEOUT.getSeconds() + "s.")))
                .doOnSuccess(dto -> {
                    int count = (dto != null && dto.getResponse() != null)
                            ? dto.getResponse().size() : 0;
                    log.debug("AirLabs timezones response: {} records", count);
                })
                .doOnError(AirLabsApiException.class,
                        e -> log.warn("AirLabs API error: {}", e.getMessage()))
                .doOnError(e -> !(e instanceof AirLabsApiException),
                        e -> log.error("Unexpected error calling AirLabs timezones: {}", e.getMessage()));
    }

    // ── Core execution ────────────────────────────────────────────────────────

    /**
     * Shared execution method for all countries endpoint variants.
     * All parameters are optional — only non-null values are appended as query params.
     */
    private Mono<CountryResponseDTO> executeCountriesRequest(
            String continent, String code, String code3) {

        return webClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path(COUNTRIES_PATH)
                            .queryParam("api_key", apiKey);
                    if (continent != null) builder.queryParam("continent", continent);
                    if (code != null)      builder.queryParam("code", code);
                    if (code3 != null)     builder.queryParam("code3", code3);
                    return builder.build();
                })
                .retrieve()
                // ── HTTP error classification ──────────────────────────────────
                .onStatus(status -> status.value() == 401,
                        resp -> Mono.error(new AirLabsApiException(
                                "API key rejected (HTTP 401). Verify AIRLABS_API_KEY.")))
                .onStatus(status -> status.value() == 403,
                        resp -> Mono.error(new AirLabsApiException(
                                "Access forbidden (HTTP 403). Check plan tier for countries endpoint.")))
                .onStatus(status -> status.value() == 429,
                        resp -> Mono.error(new AirLabsApiException(
                                "Rate limit exceeded (HTTP 429). Reduce request frequency.")))
                .onStatus(status -> status.is5xxServerError(),
                        resp -> Mono.error(new AirLabsApiException(
                                "AirLabs server error (" + resp.statusCode() + "). Service may be temporarily down.")))
                // ── Deserialize ────────────────────────────────────────────────
                .bodyToMono(CountryResponseDTO.class)
                // ── Timeout guard (supplemental to WebClientConfig 30s TCP timeout) ──
                .timeout(REQUEST_TIMEOUT,
                        Mono.error(new AirLabsApiException(
                                "AirLabs request timed out after " + REQUEST_TIMEOUT.getSeconds() + "s.")))
                // ── Logging ────────────────────────────────────────────────────
                .doOnSuccess(dto -> {
                    int count = (dto != null && dto.getResponse() != null)
                            ? dto.getResponse().size() : 0;
                    log.debug("AirLabs countries response: {} records", count);
                    // NOTE: never log raw response body at INFO level (CI-002 lesson)
                })
                .doOnError(AirLabsApiException.class,
                        e -> log.warn("AirLabs API error: {}", e.getMessage()))
                .doOnError(e -> !(e instanceof AirLabsApiException),
                        e -> log.error("Unexpected error calling AirLabs countries: {}", e.getMessage()));
    }

    // ── Exception type ────────────────────────────────────────────────────────

    /**
     * Typed exception for AirLabs API failures.
     * Allows controller-level onErrorResume to distinguish AirLabs errors from other failures.
     */
    public static class AirLabsApiException extends RuntimeException {
        public AirLabsApiException(String message) {
            super(message);
        }
    }
}
