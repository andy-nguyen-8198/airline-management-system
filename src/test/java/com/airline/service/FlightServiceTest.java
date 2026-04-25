package com.airline.service;

import com.airline.model.Flight;
import com.airline.model.dto.FlightDto;
import com.airline.service.impl.FlightServiceImpl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FlightServiceTest {

    private MockWebServer mockWebServer;
    private FlightService flightService;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();

        flightService = new FlightServiceImpl(webClient);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void getFlightsByDeparture_shouldReturnFlights() {
        // Given
        String mockResponse = """
                {
                    "response": [
                        {
                            "flight_number": "AA101",
                            "airline_iata": "AA",
                            "airline_icao": "AAL",
                            "dep_iata": "JFK",
                            "arr_iata": "LAX",
                            "status": "active",
                            "dep_time": "2024-01-15 10:30",
                            "arr_time": "2024-01-15 13:45"
                        }
                    ]
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponse)
                .addHeader("Content-Type", "application/json"));

        // When
        Mono<List<Flight>> result = flightService.getFlightsByDeparture("JFK");

        // Then
        StepVerifier.create(result)
                .assertNext(flights -> {
                    assertThat(flights).hasSize(1);
                    Flight flight = flights.get(0);
                    assertThat(flight.getFlightNumber()).isEqualTo("AA101");
                    assertThat(flight.getAirlineName()).isEqualTo("AA");
                    assertThat(flight.getDepartureAirport()).isEqualTo("JFK");
                    assertThat(flight.getArrivalAirport()).isEqualTo("LAX");
                    assertThat(flight.getStatus()).isEqualTo("active");
                })
                .verifyComplete();
    }

    @Test
    void getFlightsByDeparture_shouldHandleEmptyResponse() {
        // Given
        String mockResponse = """
                {
                    "response": []
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponse)
                .addHeader("Content-Type", "application/json"));

        // When
        Mono<List<Flight>> result = flightService.getFlightsByDeparture("XYZ");

        // Then
        StepVerifier.create(result)
                .assertNext(flights -> assertThat(flights).isEmpty())
                .verifyComplete();
    }
}