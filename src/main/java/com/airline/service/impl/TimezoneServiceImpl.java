package com.airline.service.impl;

import com.airline.client.AirLabsClient;
import com.airline.model.Timezone;
import com.airline.model.dto.TimezoneResponseDTO;
import com.airline.service.TimezoneService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Implements TimezoneService using AirLabsClient for HTTP calls.
 *
 * Follows service-impl-pattern.md:
 *   - @Service + @RequiredArgsConstructor + @Slf4j
 *   - Constructor injection of AirLabsClient
 *   - Conversion via private convertToTimezone()
 *
 * Filtering note: AirLabs /v9/timezones has no server-side filter params.
 * Country code filtering is always in-memory (AG-010, BR-016).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TimezoneServiceImpl implements TimezoneService {

    private final AirLabsClient airLabsClient;

    // ── Public interface methods ───────────────────────────────────────────────

    @Override
    public Mono<List<Timezone>> getAllTimezones() {
        return airLabsClient.fetchAllTimezones()
                .map(dto -> convertToSortedList(dto, null))
                .doOnError(e -> log.error("Failed to fetch all timezones: {}", e.getMessage()));
    }

    @Override
    public Mono<List<Timezone>> getTimezonesByCountry(String countryCode) {
        return airLabsClient.fetchAllTimezones()
                .map(dto -> convertToSortedList(dto, countryCode))
                .doOnError(e -> log.error("Failed to fetch timezones for country {}: {}", countryCode, e.getMessage()));
    }

    // ── Conversion ─────────────────────────────────────────────────────────────

    private List<Timezone> convertToSortedList(TimezoneResponseDTO dto, String countryCode) {
        if (dto == null || dto.getResponse() == null) {
            log.warn("AirLabs timezones response or response array is null");
            return List.of();
        }

        Stream<TimezoneResponseDTO.TimezoneItem> stream = dto.getResponse().stream()
                .filter(Objects::nonNull)
                .filter(item -> item.getTimezone() != null);

        // BR-016: exact case-insensitive match on country code (client-side — no server param available)
        if (countryCode != null && !countryCode.isBlank()) {
            stream = stream.filter(item ->
                    item.getCountryCode() != null &&
                    item.getCountryCode().equalsIgnoreCase(countryCode));
        }

        return stream
                .map(this::convertToTimezone)
                // BR-017: sort by gmt ASC (null treated as 0), then by name ASC
                .sorted(Comparator
                        .comparingInt((Timezone tz) -> tz.getGmt() != null ? tz.getGmt() : 0)
                        .thenComparing(Timezone::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    private Timezone convertToTimezone(TimezoneResponseDTO.TimezoneItem item) {
        Timezone tz = new Timezone();
        tz.setName(item.getTimezone());       // field name matches its data meaning (CI-003 lesson)
        tz.setCountryCode(item.getCountryCode());
        tz.setGmt(item.getGmt());             // preserved as null if AirLabs omits (AG-011)
        tz.setDst(item.getDst());             // preserved as null if AirLabs omits (AG-011)
        return tz;
    }
}
