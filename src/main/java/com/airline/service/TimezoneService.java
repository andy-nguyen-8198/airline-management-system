package com.airline.service;

import com.airline.model.Timezone;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Business interface for timezone data operations.
 * All methods return Mono<List<Timezone>> following webflux-mono-pattern.md.
 *
 * AirLabs /v9/timezones provides no server-side filter params.
 * Country code filtering is always done client-side (in-memory) per AG-010.
 */
public interface TimezoneService {

    /**
     * Returns all timezones sorted by UTC offset ascending, then by name ascending (BR-017).
     */
    Mono<List<Timezone>> getAllTimezones();

    /**
     * Returns timezones for the given country code, filtered in-memory (BR-016).
     * Match is case-insensitive exact match on the 2-letter ISO country code.
     *
     * @param countryCode ISO 3166-1 alpha-2 code (e.g., "US")
     */
    Mono<List<Timezone>> getTimezonesByCountry(String countryCode);
}
