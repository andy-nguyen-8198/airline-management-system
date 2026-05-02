package com.airline.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Wraps AirLabs /v9/countries response envelope: {"response":[...]}
 * Follows dto-wrapper-pattern.md — all AirLabs endpoints use this {"response":[...]} structure.
 *
 * NOTE: "flag" field is NOT present in AirLabs Countries API.
 * Available fields: code, code3, name, continent, currency, population.
 * "names" (multilingual) is intentionally excluded per BR-013 (out of scope v1).
 *
 * Fields marked nullable are empty on AirLabs free plan:
 * continent, currency, population — use null-safe display in templates (CI-013).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryResponseDTO {

    @JsonProperty("response")
    private List<CountryItem> response;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CountryItem {

        /** ISO 3166-1 alpha-2 code (e.g., "VN"). Available on free plan. */
        @JsonProperty("code")
        private String code;

        /** ISO 3166-1 alpha-3 code (e.g., "VNM"). Available on free plan. */
        @JsonProperty("code3")
        private String code3;

        /** Country name in English (e.g., "Vietnam"). Available on free plan. */
        @JsonProperty("name")
        private String name;

        /**
         * Continent code: AF / AN / AS / EU / NA / OC / SA.
         * Null on free AirLabs plan — template must use null-safe display.
         */
        @JsonProperty("continent")
        private String continent;

        /**
         * ISO 4217 currency code (e.g., "VND").
         * Null on free AirLabs plan.
         */
        @JsonProperty("currency")
        private String currency;

        /**
         * Total population. Long to safely accommodate all world populations.
         * Null on free AirLabs plan.
         */
        @JsonProperty("population")
        private Long population;

        // EXCLUDED: "names" — multilingual map, out of scope v1 (BR-013)
        // EXCLUDED: "flag"  — NOT present in AirLabs Countries API response
    }
}
