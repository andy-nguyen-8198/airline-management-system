package com.airline.service;

import com.airline.client.AirLabsClient;
import com.airline.model.Country;
import com.airline.service.impl.CountryServiceImpl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class CountryServiceImplTest {

    private MockWebServer mockWebServer;
    private CountryServiceImpl countryService;

    // Full 5-country fixture: includes null-field entry (XX) and large population (US)
    private static final String ALL_COUNTRIES_JSON = """
            {
              "response": [
                {"name": "Vietnam",       "code": "VN",  "code3": "VNM", "continent": "AS", "currency": "VND", "population": 97338583},
                {"name": "United States", "code": "US",  "code3": "USA", "continent": "NA", "currency": "USD", "population": 331002651},
                {"name": "Germany",       "code": "DE",  "code3": "DEU", "continent": "EU", "currency": "EUR", "population": 83783942},
                {"name": "Japan",         "code": "JP",  "code3": "JPN", "continent": "AS", "currency": "JPY", "population": 126476461},
                {"name": "No Name Land",  "code": "XX",  "code3": "XXX", "continent": null,  "currency": null,  "population": null}
              ]
            }
            """;

    // Asia-only fixture — simulates AirLabs server-side continent filter result
    private static final String AS_COUNTRIES_JSON = """
            {
              "response": [
                {"name": "Vietnam", "code": "VN", "code3": "VNM", "continent": "AS", "currency": "VND", "population": 97338583},
                {"name": "Japan",   "code": "JP", "code3": "JPN", "continent": "AS", "currency": "JPY", "population": 126476461}
              ]
            }
            """;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();
        countryService = new CountryServiceImpl(new AirLabsClient(webClient));
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    // TC-022: US-006 AC-006-1 — all countries returned and sorted alphabetically
    @Test
    void getAllCountries_validResponse_returnsAllCountriesSorted() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(ALL_COUNTRIES_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getAllCountries())
                .assertNext(countries -> {
                    assertThat(countries).hasSize(5);

                    // Alphabetical sort: Germany → Japan → No Name Land → United States → Vietnam
                    assertThat(countries.get(0).getName()).isEqualTo("Germany");
                    assertThat(countries.get(4).getName()).isEqualTo("Vietnam");

                    // Full field mapping for VN
                    Country vn = countries.stream()
                            .filter(c -> "VN".equals(c.getCode())).findFirst().orElseThrow();
                    assertThat(vn.getName()).isEqualTo("Vietnam");
                    assertThat(vn.getCode()).isEqualTo("VN");
                    assertThat(vn.getCode3()).isEqualTo("VNM");
                    assertThat(vn.getContinent()).isEqualTo("AS");
                    assertThat(vn.getCurrency()).isEqualTo("VND");
                    assertThat(vn.getPopulation()).isEqualTo(97338583L);
                })
                .verifyComplete();
    }

    // TC-023: US-006 AC-006-2 — empty response returns empty list
    @Test
    void getAllCountries_emptyResponse_returnsEmptyList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"response\": []}")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getAllCountries())
                .assertNext(countries -> assertThat(countries).isEmpty())
                .verifyComplete();
    }

    // TC-024: US-007 AC-007-1 — continent filter returns matching countries
    // AirLabs applies the filter server-side; mock simulates a pre-filtered AS response
    @Test
    void getCountriesByContinent_matchingContinent_returnsFilteredList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AS_COUNTRIES_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getCountriesByContinent("AS"))
                .assertNext(countries -> {
                    assertThat(countries).hasSize(2);
                    assertThat(countries).extracting(Country::getCode)
                            .containsExactlyInAnyOrder("VN", "JP");
                })
                .verifyComplete();
    }

    // TC-025: US-007 AC-007-2 — continent value is forwarded as-is to the API (no normalization)
    @Test
    void getCountriesByContinent_lowercaseInput_forwardedToApiAsIs() throws InterruptedException {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AS_COUNTRIES_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getCountriesByContinent("as"))
                .assertNext(countries -> assertThat(countries).hasSize(2))
                .verifyComplete();

        RecordedRequest request = mockWebServer.takeRequest();
        assertThat(request.getPath()).contains("continent=as");
    }

    // TC-026: US-007 AC-007-3 — no match returns empty list
    @Test
    void getCountriesByContinent_noMatch_returnsEmptyList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"response\": []}")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getCountriesByContinent("OC"))
                .assertNext(countries -> assertThat(countries).isEmpty())
                .verifyComplete();
    }

    // TC-027: US-008 AC-008-1 — ISO-2 code (2 chars) uses code= query parameter
    @Test
    void getCountriesByCode_iso2Code_usesCodeQueryParam() throws InterruptedException {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"name":"Vietnam","code":"VN","code3":"VNM","continent":"AS","currency":"VND","population":97338583}
                        ]}
                        """)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getCountriesByCode("VN"))
                .assertNext(countries -> {
                    assertThat(countries).hasSize(1);
                    assertThat(countries.get(0).getCode()).isEqualTo("VN");
                    assertThat(countries.get(0).getName()).isEqualTo("Vietnam");
                })
                .verifyComplete();

        // BR-011: 2-char code must use code= (not code3=)
        RecordedRequest request = mockWebServer.takeRequest();
        assertThat(request.getPath()).contains("code=VN");
        assertThat(request.getPath()).doesNotContain("code3=");
    }

    // TC-028: BR-011 — ISO-3 code (3 chars) routes to code3= query parameter
    @Test
    void getCountriesByCode_iso3Code_usesCode3QueryParam() throws InterruptedException {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"name":"Vietnam","code":"VN","code3":"VNM","continent":"AS","currency":"VND","population":97338583}
                        ]}
                        """)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getCountriesByCode("VNM"))
                .assertNext(countries -> {
                    assertThat(countries).hasSize(1);
                    assertThat(countries.get(0).getCode3()).isEqualTo("VNM");
                })
                .verifyComplete();

        // BR-011: 3-char code must use code3= (not code=)
        RecordedRequest request = mockWebServer.takeRequest();
        assertThat(request.getPath()).contains("code3=VNM");
        assertThat(request.getPath()).doesNotContain("code=VNM");
    }

    // TC-029: CI-012 regression — population stored as Long, no integer overflow
    @Test
    void getAllCountries_largePopulation_storedAsLong() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(ALL_COUNTRIES_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getAllCountries())
                .assertNext(countries -> {
                    Country us = countries.stream()
                            .filter(c -> "US".equals(c.getCode())).findFirst().orElseThrow();
                    // CI-012: 331,002,651 exceeds safe Integer range for arithmetic — must be Long
                    assertThat(us.getPopulation()).isEqualTo(331002651L);
                    assertThat(us.getPopulation()).isInstanceOf(Long.class);
                })
                .verifyComplete();
    }

    // TC-030: CI-013 regression — null free-plan fields must NOT cause NullPointerException
    @Test
    void getAllCountries_nullOptionalFields_noNullPointerException() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(ALL_COUNTRIES_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getAllCountries())
                .assertNext(countries -> {
                    Country xx = countries.stream()
                            .filter(c -> "XX".equals(c.getCode())).findFirst().orElseThrow();
                    // CI-013: null continent / currency / population preserved, no NPE
                    assertThat(xx.getContinent()).isNull();
                    assertThat(xx.getCurrency()).isNull();
                    assertThat(xx.getPopulation()).isNull();
                    assertThat(xx.getCode()).isEqualTo("XX");
                })
                .verifyComplete();
    }

    // TC-031: CI-014 regression — missing "response" key returns empty list, NOT error
    @Test
    void getAllCountries_missingResponseKey_returnsEmptyList() {
        // "response" key absent → Jackson maps response field to null
        // convertToSortedList() null-guard → returns List.of() (not error signal)
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"unexpected\": \"structure\"}")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(countryService.getAllCountries())
                .assertNext(countries -> assertThat(countries).isEmpty())
                .verifyComplete();
    }
}
