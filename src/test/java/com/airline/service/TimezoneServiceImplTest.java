package com.airline.service;

import com.airline.client.AirLabsClient;
import com.airline.model.Timezone;
import com.airline.service.impl.TimezoneServiceImpl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class TimezoneServiceImplTest {

    private MockWebServer mockWebServer;
    private TimezoneServiceImpl timezoneService;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();
        // TimezoneServiceImpl uses AirLabsClient — same pattern as CountryServiceImpl (Template D)
        AirLabsClient airLabsClient = new AirLabsClient(webClient);
        timezoneService = new TimezoneServiceImpl(airLabsClient);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    // ── getAllTimezones() ──────────────────────────────────────────────────────

    // TC-032: BR-017 regression — sorted by gmt ASC, then by name ASC
    @Test
    void getAllTimezones_validResponse_returnsSortedByGmtThenName() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"timezone":"Asia/Ho_Chi_Minh", "country_code":"VN","gmt":7, "dst":7},
                          {"timezone":"America/Chicago",  "country_code":"US","gmt":-6,"dst":-5},
                          {"timezone":"America/New_York", "country_code":"US","gmt":-5,"dst":-4},
                          {"timezone":"Europe/London",    "country_code":"GB","gmt":0, "dst":1},
                          {"timezone":"Asia/Kolkata",     "country_code":"IN","gmt":6, "dst":6}
                        ]}""")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getAllTimezones())
                .assertNext(timezones -> {
                    assertThat(timezones).hasSize(5);
                    // BR-017: sorted by gmt ASC, then by name ASC
                    assertThat(timezones.get(0).getName()).isEqualTo("America/Chicago");   // gmt -6
                    assertThat(timezones.get(1).getName()).isEqualTo("America/New_York");  // gmt -5
                    assertThat(timezones.get(2).getName()).isEqualTo("Europe/London");     // gmt  0
                    assertThat(timezones.get(3).getName()).isEqualTo("Asia/Kolkata");      // gmt  6
                    assertThat(timezones.get(4).getName()).isEqualTo("Asia/Ho_Chi_Minh"); // gmt  7
                })
                .verifyComplete();
    }

    // TC-033: US-009 AC-009-5 — empty response array returns empty list
    @Test
    void getAllTimezones_emptyResponse_returnsEmptyList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"response\":[]}")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getAllTimezones())
                .assertNext(timezones -> assertThat(timezones).isEmpty())
                .verifyComplete();
    }

    // TC-034: CI-016 regression — null response array returns empty list, no NPE
    @Test
    void getAllTimezones_nullResponseArray_returnsEmptyListNoException() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"response\": null}")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getAllTimezones())
                .assertNext(timezones -> assertThat(timezones).isEmpty())
                .verifyComplete();
    }

    // TC-035: CI-016 regression — null gmt field must not throw NPE during sort; treated as 0
    @Test
    void getAllTimezones_nullGmtField_treatedAsZeroInSortNoException() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"timezone":"Zone/NullGmt",    "country_code":"XX","gmt":null,"dst":null},
                          {"timezone":"Asia/Ho_Chi_Minh","country_code":"VN","gmt":7,  "dst":7}
                        ]}""")
                .addHeader("Content-Type", "application/json"));

        // null gmt treated as 0 for sorting — Zone/NullGmt (0) appears before Ho_Chi_Minh (7)
        StepVerifier.create(timezoneService.getAllTimezones())
                .assertNext(timezones -> {
                    assertThat(timezones).hasSize(2);
                    assertThat(timezones.get(0).getName()).isEqualTo("Zone/NullGmt");
                    assertThat(timezones.get(0).getGmt()).isNull();
                })
                .verifyComplete();
    }

    // TC-036: BR-015 — gmt == dst; both fields preserved so template can render "No DST"
    @Test
    void getAllTimezones_gmtEqualsDst_bothFieldsPreserved() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"timezone":"Asia/Ho_Chi_Minh","country_code":"VN","gmt":7,"dst":7}
                        ]}""")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getAllTimezones())
                .assertNext(timezones -> {
                    Timezone tz = timezones.get(0);
                    assertThat(tz.getGmt()).isEqualTo(7);
                    assertThat(tz.getDst()).isEqualTo(7);
                    // BR-015: gmt.equals(dst) — template will render "No DST"
                    assertThat(tz.getGmt()).isEqualTo(tz.getDst());
                })
                .verifyComplete();
    }

    // TC-037: US-009 AC-009-4 — HTTP 401 propagated as error signal
    @Test
    void getAllTimezones_apiReturns401_propagatesException() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(401));

        StepVerifier.create(timezoneService.getAllTimezones())
                .expectError()
                .verify();
    }

    // TC-038: HTTP 429 (rate limit) propagated as error signal
    @Test
    void getAllTimezones_apiReturns429_propagatesException() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(429));

        StepVerifier.create(timezoneService.getAllTimezones())
                .expectError()
                .verify();
    }

    // TC-044: CI-017 regression — raw array instead of {"response":[...]} envelope triggers error
    @Test
    void getAllTimezones_rawArrayInsteadOfEnvelope_emitsError() {
        // CI-017: confirms behavior when AirLabs /v9/timezones returns raw array (not envelope)
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        [{"timezone":"Asia/Ho_Chi_Minh","country_code":"VN","gmt":7,"dst":7}]""")
                .addHeader("Content-Type", "application/json"));

        // Jackson fails to map raw array into TimezoneResponseDTO — Mono emits error
        // NOTE: if this test fails (no error emitted), update TimezoneResponseDTO to handle
        // raw-array responses and resolve CI-017 accordingly
        StepVerifier.create(timezoneService.getAllTimezones())
                .expectError()
                .verify();
    }

    // ── getTimezonesByCountry() ────────────────────────────────────────────────

    // TC-039: BR-016 — country filter exact match; result also sorted by gmt ASC (BR-017)
    @Test
    void getTimezonesByCountry_matchingCode_returnsFilteredSortedList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"timezone":"Asia/Ho_Chi_Minh", "country_code":"VN","gmt":7, "dst":7},
                          {"timezone":"America/Chicago",  "country_code":"US","gmt":-6,"dst":-5},
                          {"timezone":"America/New_York", "country_code":"US","gmt":-5,"dst":-4}
                        ]}""")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getTimezonesByCountry("US"))
                .assertNext(timezones -> {
                    assertThat(timezones).hasSize(2);
                    assertThat(timezones).allMatch(tz -> "US".equals(tz.getCountryCode()));
                    // BR-017: sorted by gmt ASC within filtered result
                    assertThat(timezones.get(0).getName()).isEqualTo("America/Chicago");  // -6
                    assertThat(timezones.get(1).getName()).isEqualTo("America/New_York"); // -5
                })
                .verifyComplete();
    }

    // TC-040: BR-016 — country filter is case-insensitive
    @Test
    void getTimezonesByCountry_lowercaseCode_matchesCaseInsensitively() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"timezone":"Asia/Ho_Chi_Minh","country_code":"VN","gmt":7, "dst":7},
                          {"timezone":"America/New_York","country_code":"US","gmt":-5,"dst":-4}
                        ]}""")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getTimezonesByCountry("vn"))
                .assertNext(timezones -> {
                    assertThat(timezones).hasSize(1);
                    assertThat(timezones.get(0).getName()).isEqualTo("Asia/Ho_Chi_Minh");
                })
                .verifyComplete();
    }

    // TC-041: US-010 AC-010-3 — no matching country code returns empty list
    @Test
    void getTimezonesByCountry_noMatch_returnsEmptyList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"timezone":"Asia/Ho_Chi_Minh","country_code":"VN","gmt":7,"dst":7}
                        ]}""")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getTimezonesByCountry("XX"))
                .assertNext(timezones -> assertThat(timezones).isEmpty())
                .verifyComplete();
    }

    // TC-042: CI-018 regression — null country_code in data must not throw NPE; entry skipped
    @Test
    void getTimezonesByCountry_nullCountryCodeInData_skipsEntryNoException() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"timezone":"Zone/NoCountry",  "country_code":null,"gmt":0,"dst":0},
                          {"timezone":"Asia/Ho_Chi_Minh","country_code":"VN","gmt":7,"dst":7}
                        ]}""")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(timezoneService.getTimezonesByCountry("VN"))
                .assertNext(timezones -> {
                    assertThat(timezones).hasSize(1);
                    assertThat(timezones.get(0).getName()).isEqualTo("Asia/Ho_Chi_Minh");
                })
                .verifyComplete();
    }

    // TC-043: US-010 AC-010-5 — HTTP 500 from country filter method propagated as error signal
    @Test
    void getTimezonesByCountry_apiError_propagatesException() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        StepVerifier.create(timezoneService.getTimezonesByCountry("US"))
                .expectError()
                .verify();
    }
}
