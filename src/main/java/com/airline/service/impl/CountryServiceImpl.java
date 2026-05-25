package com.airline.service.impl;

import com.airline.client.AirLabsClient;
import com.airline.model.Country;
import com.airline.model.dto.CountryResponseDTO;
import com.airline.service.CountryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implements CountryService using AirLabsClient for HTTP calls.
 *
 * Follows service-impl-pattern.md:
 *   - @Service + @RequiredArgsConstructor + @Slf4j
 *   - Constructor injection of AirLabsClient (not WebClient directly)
 *   - Conversion via private convertToCountry()
 *
 * Architectural note: uses AirLabsClient (new pattern) instead of embedding
 * WebClient calls directly, which separates infrastructure from business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CountryServiceImpl implements CountryService {

    private final AirLabsClient airLabsClient;

    // ── Public interface methods ───────────────────────────────────────────────

    @Override
    public Mono<List<Country>> getAllCountries() {
        return airLabsClient.fetchAllCountries()
                .map(this::convertToSortedList)
                .doOnError(e -> log.error("Failed to fetch all countries: {}", e.getMessage()));
    }

    @Override
    public Mono<List<Country>> getCountriesByContinent(String continent) {
        return airLabsClient.fetchCountriesByContinent(continent)
                .map(this::convertToSortedList)
                .doOnError(e -> log.error("Failed to fetch countries for continent {}: {}", continent, e.getMessage()));
    }

    @Override
    public Mono<List<Country>> getCountriesByCode(String code) {
        // BR-011: auto-detect ISO-2 (len=2) vs ISO-3 (len=3)
        Mono<CountryResponseDTO> apiCall = (code.length() == 3)
                ? airLabsClient.fetchCountryByCode3(code)
                : airLabsClient.fetchCountryByCode(code);

        return apiCall
                .map(this::convertToSortedList)
                .doOnError(e -> log.error("Failed to fetch country for code {}: {}", code, e.getMessage()));
    }

    // ── Conversion ─────────────────────────────────────────────────────────────

    private List<Country> convertToSortedList(CountryResponseDTO dto) {
        if (dto == null || dto.getResponse() == null) {
            // CI-014: null guard — AirLabs may return {"response": null} on some error states
            log.warn("AirLabs countries response or response array is null");
            return List.of();
        }

        return dto.getResponse().stream()
                .filter(item -> item != null && item.getName() != null)
                .map(this::convertToCountry)
                .sorted(Comparator.comparing(
                        Country::getName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))  // BR-009: alphabetical
                .collect(Collectors.toList());
    }

    private Country convertToCountry(CountryResponseDTO.CountryItem item) {
        Country country = new Country();
        country.setName(item.getName());           // field name matches its data meaning (CI-003 lesson)
        country.setCode(item.getCode());
        country.setCode3(item.getCode3());
        country.setContinent(item.getContinent()); // preserved as null if free plan
        country.setCurrency(item.getCurrency());   // preserved as null if free plan
        country.setPopulation(item.getPopulation()); // preserved as null if free plan
        return country;
    }
}
