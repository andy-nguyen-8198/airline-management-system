package com.airline.service;

import com.airline.model.Airline;
import com.airline.service.impl.AirlineServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class AirlineServiceImplTest {

    private MockWebServer mockWebServer;
    private AirlineServiceImpl airlineService;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();
        airlineService = new AirlineServiceImpl(webClient, new ObjectMapper());
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    // TC-001: US-002 AC-002-1 — happy path
    @Test
    void getAllAirlines_validResponse_returnsAirlineList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {
                          "response": [
                            {"name": "Vietnam Airlines",   "iata_code": "VN", "icao_code": "HVN"},
                            {"name": "American Airlines",  "iata_code": "AA", "icao_code": "AAL"},
                            {"name": "Singapore Airlines", "iata_code": "SQ", "icao_code": "SIA"}
                          ]
                        }
                        """)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(airlineService.getAllAirlines())
                .assertNext(airlines -> {
                    assertThat(airlines).hasSize(3);

                    Airline first = airlines.get(0);
                    assertThat(first.getName()).isEqualTo("Vietnam Airlines");
                    assertThat(first.getIata()).isEqualTo("VN");
                    assertThat(first.getIcao()).isEqualTo("HVN");

                    Airline second = airlines.get(1);
                    assertThat(second.getName()).isEqualTo("American Airlines");
                    assertThat(second.getIata()).isEqualTo("AA");

                    Airline third = airlines.get(2);
                    assertThat(third.getName()).isEqualTo("Singapore Airlines");
                    assertThat(third.getIata()).isEqualTo("SQ");
                })
                .verifyComplete();
    }

    // TC-002: US-002 AC-002-2 — empty response
    @Test
    void getAllAirlines_emptyResponse_returnsEmptyList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"response\": []}")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(airlineService.getAllAirlines())
                .assertNext(airlines -> assertThat(airlines).isEmpty())
                .verifyComplete();
    }

    // TC-003: US-002 AC-002-3 — API returns 401
    @Test
    void getAllAirlines_apiReturns401_propagatesException() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(401)
                .setBody("{\"error\": \"Unauthorized\"}"));

        StepVerifier.create(airlineService.getAllAirlines())
                .expectError(WebClientResponseException.class)
                .verify();
    }

    // TC-017: Cross-cutting — API returns 429 Rate Limited
    @Test
    void getAllAirlines_apiReturns429_propagatesException() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(429)
                .setBody("{\"error\": \"Too Many Requests\"}"));

        StepVerifier.create(airlineService.getAllAirlines())
                .expectError(WebClientResponseException.class)
                .verify();
    }
}
