package com.airline.service.impl;

import com.airline.model.Flight;
import com.airline.model.dto.FlightDto;
import com.airline.service.FlightService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private static final Logger log = LoggerFactory.getLogger(FlightServiceImpl.class);

    private final WebClient webClient;

    @Value("${airlabs.api.key}")
    private String apiKey;

    public FlightServiceImpl(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Mono<List<Flight>> getFlightsByDeparture(String departureIata) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v9/flights")
                        .queryParam("api_key", apiKey)
                        .queryParam("dep_iata", departureIata)
                        .build())
                .retrieve()
                .bodyToMono(FlightDto.class)
                .map(this::convertToFlights)
                .doOnError(error -> log.error("Error fetching flights for departure {}: {}", departureIata, error.getMessage()));
    }

    private List<Flight> convertToFlights(FlightDto flightDto) {
        return flightDto.getFlights().stream()
                .map(this::convertToFlight)
                .collect(Collectors.toList());
    }

    private Flight convertToFlight(FlightDto.FlightResponse response) {
        Flight flight = new Flight();
        flight.setFlightNumber(response.getFlightNumber());
        flight.setAirlineName(response.getAirlineIata()); // Using IATA as airline name for simplicity
        flight.setDepartureAirport(response.getDepIata());
        flight.setArrivalAirport(response.getArrIata());
        flight.setStatus(response.getStatus());

        // Parse departure time
        if (response.getDepTime() != null && !response.getDepTime().isEmpty()) {
            try {
                flight.setDepartureTime(LocalDateTime.parse(response.getDepTime(),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            } catch (Exception e) {
                log.warn("Failed to parse departure time: {}", response.getDepTime());
            }
        }

        // Parse arrival time
        if (response.getArrTime() != null && !response.getArrTime().isEmpty()) {
            try {
                flight.setArrivalTime(LocalDateTime.parse(response.getArrTime(),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            } catch (Exception e) {
                log.warn("Failed to parse arrival time: {}", response.getArrTime());
            }
        }

        return flight;
    }
}