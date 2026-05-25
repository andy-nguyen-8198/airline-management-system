package com.airline.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model for a timezone. POJO only — no JPA, no Jackson, no Spring annotations.
 * Populated fresh from AirLabs /v9/timezones on each request; no database persistence.
 *
 * gmt and dst are Integer (nullable) — AirLabs may omit these fields.
 * When gmt == dst, no DST transition applies (BR-015).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Timezone {

    /** IANA timezone name (e.g., "America/New_York"). */
    private String name;

    /** ISO 3166-1 alpha-2 country code (e.g., "US"). */
    private String countryCode;

    /** UTC offset in hours. Can be negative (e.g., -5 for EST). Nullable. */
    private Integer gmt;

    /** DST offset in hours. Equals gmt when no DST applies. Nullable. */
    private Integer dst;

    /** Formatted UTC offset for display: "UTC+7", "UTC-5", "UTC+0". BR-019. */
    public String getGmtDisplay() {
        if (gmt == null) return "N/A";
        return gmt >= 0 ? "UTC+" + gmt : "UTC" + gmt;
    }

    /**
     * Formatted DST offset for display.
     * Returns "No DST" when gmt == dst (BR-015).
     * Returns "N/A" when dst is null.
     */
    public String getDstDisplay() {
        if (dst == null) return "N/A";
        if (gmt != null && gmt.equals(dst)) return "No DST";
        return dst >= 0 ? "UTC+" + dst : "UTC" + dst;
    }
}
