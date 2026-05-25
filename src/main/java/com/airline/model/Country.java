package com.airline.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model for a country. POJO only — no JPA, no Jackson, no Spring annotations.
 * Populated fresh from AirLabs on each request; no database persistence.
 *
 * continent, currency, and population may be null when using the AirLabs free plan.
 * Templates must use null-safe display for these fields (CI-013).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Country {

    /** Country name in English (e.g., "Vietnam"). */
    private String name;

    /** ISO 3166-1 alpha-2 code (e.g., "VN"). */
    private String code;

    /** ISO 3166-1 alpha-3 code (e.g., "VNM"). */
    private String code3;

    /** Continent code: AF / AN / AS / EU / NA / OC / SA. Nullable on free plan. */
    private String continent;

    /** ISO 4217 currency code (e.g., "VND"). Nullable on free plan. */
    private String currency;

    /** Total population. Nullable on free plan. */
    private Long population;
}
