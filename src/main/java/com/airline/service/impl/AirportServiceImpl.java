package com.airline.service.impl;

import com.airline.model.Airport;
import com.airline.model.dto.AirportDto;
import com.airline.service.AirportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AirportServiceImpl implements AirportService {

    private final WebClient webClient;

    @Override
    public Mono<List<Airport>> getAllAirports() {
        return webClient.get()
                .uri("/v9/airports")
                .retrieve()
                .bodyToMono(AirportDto.class)
                .map(this::convertToAirports)
                .doOnError(error -> log.error("Error fetching airports: {}", error.getMessage()));
    }

    @Override
    public Mono<List<Airport>> getAirportsByCity(String city) {
        return getAllAirports()
                .map(airports -> airports.stream()
                        .filter(airport -> airport.getCity() != null &&
                                airport.getCity().toLowerCase().contains(city.toLowerCase()))
                        .collect(Collectors.toList()));
    }

    @Override
    public Mono<List<Airport>> getAirportsByCountry(String country) {
        return getAllAirports()
                .map(airports -> airports.stream()
                        .filter(airport -> airport.getCountry() != null &&
                                airport.getCountry().toLowerCase().contains(country.toLowerCase()))
                        .collect(Collectors.toList()));
    }

    private List<Airport> convertToAirports(AirportDto airportDto) {
        return airportDto.getAirports().stream()
                .map(this::convertToAirport)
                .collect(Collectors.toList());
    }

    private Airport convertToAirport(AirportDto.AirportResponse response) {
        Airport airport = new Airport();
        airport.setName(response.getName());
        airport.setIata(response.getIata());
        airport.setCity(response.getCity());
        airport.setCountry(response.getCountry());
        airport.setLat(response.getLat());
        airport.setLng(response.getLng());
        return airport;
    }
}