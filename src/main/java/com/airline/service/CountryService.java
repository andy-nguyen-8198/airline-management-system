package com.airline.service;

import com.airline.model.Country;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Business interface for country data operations.
 * All methods return Mono<List<Country>> following webflux-mono-pattern.md.
 */
public interface CountryService {

    /** Returns all countries sorted alphabetically by name (BR-009). */
    Mono<List<Country>> getAllCountries();

    /**
     * Returns countries belonging to the given continent.
     * Filtering is server-side via AirLabs API (superior to in-memory, CI-007 lesson).
     *
     * @param continent one of: AF, AN, AS, EU, NA, OC, SA
     */
    Mono<List<Country>> getCountriesByContinent(String continent);

    /**
     * Looks up a country by its ISO code.
     * Auto-detects ISO-2 (length 2) vs ISO-3 (length 3) from the input (BR-011).
     *
     * @param code ISO-2 (e.g., "VN") or ISO-3 (e.g., "VNM")
     */
    Mono<List<Country>> getCountriesByCode(String code);
}
