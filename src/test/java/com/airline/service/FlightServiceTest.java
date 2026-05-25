package com.airline.service;

import com.airline.model.Flight;
import com.airline.model.dto.FlightDto;
import com.airline.service.impl.FlightServiceImpl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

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

    // ── Existing tests (unchanged) ─────────────────────────────────────────────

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

    // ── New tests ──────────────────────────────────────────────────────────────

    // TC-010: US-001 AC-001-1 — multiple flights returned and all fields mapped
    @Test
    void getFlightsByDeparture_multipleFlights_returnsFullList() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {
                          "response": [
                            {"flight_number":"VN101","airline_iata":"VN","airline_icao":"HVN",
                             "dep_iata":"SGN","arr_iata":"HAN","status":"en-route",
                             "dep_time":"2024-01-15 14:30","arr_time":"2024-01-15 16:00"},
                            {"flight_number":"VN202","airline_iata":"VN","airline_icao":"HVN",
                             "dep_iata":"SGN","arr_iata":"DAD","status":"scheduled",
                             "dep_time":"2024-01-15 18:00","arr_time":"2024-01-15 19:00"}
                          ]
                        }
                        """)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(flightService.getFlightsByDeparture("SGN"))
                .assertNext(flights -> {
                    assertThat(flights).hasSize(2);
                    assertThat(flights.get(0).getFlightNumber()).isEqualTo("VN101");
                    assertThat(flights.get(0).getDepartureAirport()).isEqualTo("SGN");
                    assertThat(flights.get(1).getFlightNumber()).isEqualTo("VN202");
                    assertThat(flights.get(1).getArrivalAirport()).isEqualTo("DAD");
                })
                .verifyComplete();
    }

    // TC-011: CI-003 regression — airlineName stores IATA code, NOT airline name
    // This test DOCUMENTS current behavior; it must be updated when CI-003 is fixed.
    @Test
    void getFlightsByDeparture_airlineNameStoresIataCode_documentedBehavior() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"flight_number":"VN101","airline_iata":"VN","airline_icao":"HVN",
                           "dep_iata":"SGN","arr_iata":"HAN","status":"en-route",
                           "dep_time":"2024-01-15 14:30","arr_time":"2024-01-15 16:00"}
                        ]}
                        """)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(flightService.getFlightsByDeparture("SGN"))
                .assertNext(flights -> {
                    assertThat(flights).hasSize(1);
                    // CI-003: airlineName holds the IATA code "VN", not "Vietnam Airlines"
                    assertThat(flights.get(0).getAirlineName()).isEqualTo("VN");
                })
                .verifyComplete();
    }

    // TC-012: US-001 AC-001-2 — valid dep_time and arr_time parsed to LocalDateTime
    @Test
    void getFlightsByDeparture_validDepTime_parsedToLocalDateTime() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"flight_number":"VN101","airline_iata":"VN","airline_icao":"HVN",
                           "dep_iata":"SGN","arr_iata":"HAN","status":"en-route",
                           "dep_time":"2024-01-15 14:30","arr_time":"2024-01-15 16:00"}
                        ]}
                        """)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(flightService.getFlightsByDeparture("SGN"))
                .assertNext(flights -> {
                    Flight flight = flights.get(0);
                    assertThat(flight.getDepartureTime())
                            .isEqualTo(LocalDateTime.of(2024, 1, 15, 14, 30));
                    assertThat(flight.getArrivalTime())
                            .isEqualTo(LocalDateTime.of(2024, 1, 15, 16, 0));
                })
                .verifyComplete();
    }

    // TC-013: CI-004 regression — null dep_time must NOT throw; departureTime stays null
    @Test
    void getFlightsByDeparture_nullDepTime_departureTimeIsNull() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"flight_number":"VN202","airline_iata":"VN","airline_icao":"HVN",
                           "dep_iata":"SGN","arr_iata":"DAD","status":"scheduled",
                           "dep_time":null,"arr_time":null}
                        ]}
                        """)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(flightService.getFlightsByDeparture("SGN"))
                .assertNext(flights -> {
                    assertThat(flights).hasSize(1);
                    Flight flight = flights.get(0);
                    // CI-004: null is gracefully handled — no exception, field stays null
                    assertThat(flight.getDepartureTime()).isNull();
                    assertThat(flight.getArrivalTime()).isNull();
                    assertThat(flight.getFlightNumber()).isEqualTo("VN202");
                })
                .verifyComplete();
    }

    // TC-014: CI-004 regression (variant) — ISO 8601 format triggers parse failure → null
    @Test
    void getFlightsByDeparture_wrongDateFormat_departureTimeIsNull() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("""
                        {"response":[
                          {"flight_number":"VN303","airline_iata":"VN","airline_icao":"HVN",
                           "dep_iata":"SGN","arr_iata":"HAN","status":"scheduled",
                           "dep_time":"2024-01-15T14:30:00Z","arr_time":"2024-01-15T16:00:00Z"}
                        ]}
                        """)
                .addHeader("Content-Type", "application/json"));

        // ISO 8601 format does not match pattern "yyyy-MM-dd HH:mm" → parse fails silently
        StepVerifier.create(flightService.getFlightsByDeparture("SGN"))
                .assertNext(flights -> {
                    assertThat(flights).hasSize(1);
                    Flight flight = flights.get(0);
                    assertThat(flight.getDepartureTime()).isNull();
                    assertThat(flight.getArrivalTime()).isNull();
                })
                .verifyComplete();
    }

    // TC-016: API returns 401 Unauthorized — exception propagated
    @Test
    void getFlightsByDeparture_apiReturns401_propagatesException() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(401)
                .setBody("{\"error\": \"Unauthorized\"}"));

        StepVerifier.create(flightService.getFlightsByDeparture("SGN"))
                .expectError(WebClientResponseException.class)
                .verify();
    }

    // TC-018: Response timeout — exception propagated
    // Uses a dedicated short-timeout WebClient (100ms) independent of WebClientConfig.
    @Test
    void getFlightsByDeparture_responseTimeout_propagatesException() throws IOException {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"response\":[]}")
                .setBodyDelay(500, TimeUnit.MILLISECONDS));

        HttpClient nettyClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(100));
        WebClient shortTimeoutWebClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .clientConnector(new ReactorClientHttpConnector(nettyClient))
                .build();
        FlightServiceImpl timeoutService = new FlightServiceImpl(shortTimeoutWebClient);

        StepVerifier.create(timeoutService.getFlightsByDeparture("SGN"))
                .expectError()
                .verify();
    }

    // TC-019: Malformed / unexpected JSON structure — deserialization error propagated
    @Test
    void getFlightsByDeparture_malformedJson_propagatesError() {
        // "response" key absent — Jackson maps flights field to null
        // FlightServiceImpl.convertToFlights() calls null.stream() → NullPointerException
        // propagated as error signal by the reactive .map() operator
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"unexpected\": \"structure\"}")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(flightService.getFlightsByDeparture("SGN"))
                .expectError()
                .verify();
    }
}
