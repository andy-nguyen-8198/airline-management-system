package com.airline.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TimezoneTest {

    // TC-045a: BR-019 — getGmtDisplay() formats UTC+N, UTC-N, UTC+0, N/A
    @Test
    void timezone_getGmtDisplay_formatsCorrectlyForPositiveNegativeAndZero() {
        assertThat(new Timezone("A/Z", "VN",   7,  7).getGmtDisplay()).isEqualTo("UTC+7");
        assertThat(new Timezone("A/Z", "US",  -5, -4).getGmtDisplay()).isEqualTo("UTC-5");
        assertThat(new Timezone("A/Z", "GB",   0,  1).getGmtDisplay()).isEqualTo("UTC+0");
        assertThat(new Timezone("A/Z", "XX", null, null).getGmtDisplay()).isEqualTo("N/A");
    }

    // TC-045b: BR-015 + BR-019 — getDstDisplay() returns "No DST" when gmt==dst; formatted offset otherwise; "N/A" when null
    @Test
    void timezone_getDstDisplay_returnsNoDstWhenGmtEqualsDstAndFormatsOtherwise() {
        // BR-015: gmt == dst → "No DST"
        assertThat(new Timezone("A/Z", "VN",  7,  7).getDstDisplay()).isEqualTo("No DST");
        assertThat(new Timezone("A/Z", "IN",  6,  6).getDstDisplay()).isEqualTo("No DST");
        // gmt != dst → formatted offset
        assertThat(new Timezone("A/Z", "US", -5, -4).getDstDisplay()).isEqualTo("UTC-4");
        assertThat(new Timezone("A/Z", "GB",  0,  1).getDstDisplay()).isEqualTo("UTC+1");
        // null → "N/A"
        assertThat(new Timezone("A/Z", "XX", null, null).getDstDisplay()).isEqualTo("N/A");
    }
}
