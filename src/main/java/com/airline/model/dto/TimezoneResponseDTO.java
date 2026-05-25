package com.airline.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Wraps AirLabs /v9/timezones response envelope: {"response":[...]}
 * Follows dto-wrapper-pattern.md — @JsonProperty("response") on the list field is MANDATORY.
 *
 * All four fields (timezone, country_code, gmt, dst) are available on the free AirLabs plan.
 * gmt and dst are Integer (not int) to safely handle null values from the API (AG-011).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimezoneResponseDTO {

    @JsonProperty("response")
    private List<TimezoneItem> response;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TimezoneItem {

        /** IANA timezone name (e.g., "America/New_York"). */
        @JsonProperty("timezone")
        private String timezone;

        /** ISO 3166-1 alpha-2 country code (e.g., "US"). */
        @JsonProperty("country_code")
        private String countryCode;

        /**
         * UTC offset in hours. Can be negative (e.g., -5 for EST).
         * Integer (not int) — AirLabs may omit this field; primitive would default to 0 and hide null.
         */
        @JsonProperty("gmt")
        private Integer gmt;

        /**
         * DST offset in hours. Equals gmt when no DST transition applies.
         * Integer (not int) — same null-safety reason as gmt.
         */
        @JsonProperty("dst")
        private Integer dst;
    }
}
