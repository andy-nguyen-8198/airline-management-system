package com.airline.service;

import com.airline.model.Airport;
import com.airline.service.impl.AirportServiceImpl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class AirportServiceImplTest {

    private MockWebServer mockWebServer;
    private AirportServiceImpl airportService;

    // Reusable fixture: 4 airports incl. 1 with null country_code (TC-008)
    private static final String AIRPORTS_JSON = """
            {
              "response": [
                {"name": "Tan Son Nhat Intl",              "iata_code": "SGN", "icao_code": "VVTS", "country_code": "VN",  "lat": 10.818799,  "lng": 106.651993},
                {"name": "Noi Bai Intl Airport, Hanoi",    "iata_code": "HAN", "icao_code": "VVNB", "country_code": "VN",  "lat": 21.221201,  "lng": 105.807022},
                {"name": "John F Kennedy International",   "iata_code": "JFK", "icao_code": "KJFK", "country_code": "US",  "lat": 40.639751,  "lng": -73.778925},
                {"name": "Airport With No Country",        "iata_code": "UNK", "icao_code": "UNKN", "country_code": null,  "lat": 0.0,         "lng": 0.0}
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
        airportService = new AirportServiceImpl(webClient);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    // TC-004: US-003 AC-003-1 — load all airports, verify field mapping
    @Test
    void getAllAirports_validResponse_returnsAllAirports() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AIRPORTS_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(airportService.getAllAirports())
                .assertNext(airports -> {
                    assertThat(airports).hasSize(4);

                    Airport sgn = airports.get(0);
                    assertThat(sgn.getName()).isEqualTo("Tan Son Nhat Intl");
                    assertThat(sgn.getIata()).isEqualTo("SGN");
                    assertThat(sgn.getIcao()).isEqualTo("VVTS");
                    assertThat(sgn.getCountry()).isEqualTo("VN");
                    assertThat(sgn.getLat()).isEqualTo(10.818799);
                    assertThat(sgn.getLng()).isEqualTo(106.651993);
                })
                .verifyComplete();
    }

    // TC-005: US-004 AC-004-1 — filter by name substring
    @Test
    void getAirportsByName_matchingSubstring_returnsFilteredList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AIRPORTS_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(airportService.getAirportsByName("Hanoi"))
                .assertNext(airports -> {
                    assertThat(airports).hasSize(1);
                    assertThat(airports.get(0).getIata()).isEqualTo("HAN");
                    assertThat(airports.get(0).getName()).contains("Hanoi");
                })
                .verifyComplete();
    }

    // TC-006: US-004 AC-004-2 — name filter is case-insensitive
    @Test
    void getAirportsByName_caseInsensitiveFilter_returnsMatch() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AIRPORTS_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(airportService.getAirportsByName("HANOI"))
                .assertNext(airports -> {
                    assertThat(airports).hasSize(1);
                    assertThat(airports.get(0).getIata()).isEqualTo("HAN");
                })
                .verifyComplete();
    }

    // TC-007: US-004 AC-004-3 — no match returns empty list
    @Test
    void getAirportsByName_noMatch_returnsEmptyList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AIRPORTS_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(airportService.getAirportsByName("ZZZNOTEXIST"))
                .assertNext(airports -> assertThat(airports).isEmpty())
                .verifyComplete();
    }

    // TC-008: CI-005 regression — null country_code must NOT cause NullPointerException
    @Test
    void getAirportsByCountry_nullCountryField_noNullPointerException() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AIRPORTS_JSON)
                .addHeader("Content-Type", "application/json"));

        // Airport "UNK" has country_code: null — must be silently skipped
        StepVerifier.create(airportService.getAirportsByCountry("VN"))
                .assertNext(airports -> {
                    assertThat(airports).hasSize(2);
                    assertThat(airports).extracting(Airport::getIata)
                            .containsExactlyInAnyOrder("SGN", "HAN");
                    // "UNK" (null country) must NOT appear
                    assertThat(airports).extracting(Airport::getIata)
                            .doesNotContain("UNK");
                })
                .verifyComplete();
    }

    // TC-009: US-005 AC-005-1 — country filter returns correct subset
    @Test
    void getAirportsByCountry_matchingCountry_returnsFilteredList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(AIRPORTS_JSON)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(airportService.getAirportsByCountry("US"))
                .assertNext(airports -> {
                    assertThat(airports).hasSize(1);
                    assertThat(airports.get(0).getIata()).isEqualTo("JFK");
                    assertThat(airports.get(0).getCountry()).isEqualTo("US");
                })
                .verifyComplete();
    }
}
