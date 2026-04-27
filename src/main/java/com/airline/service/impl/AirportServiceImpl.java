package com.airline.service.impl;

import com.airline.model.Airport;
import com.airline.model.dto.AirportDto;
import com.airline.service.AirportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AirportServiceImpl implements AirportService {

    private static final Logger log = LoggerFactory.getLogger(AirportServiceImpl.class);

    private final WebClient webClient;

    @Value("${airlabs.api.key}")
    private String apiKey;

    public AirportServiceImpl(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Mono<List<Airport>> getAllAirports() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v9/airports")
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> {
                    log.info("===== AIRPORT API RESPONSE JSON =====");
                    log.info(json);
                    log.info("===== END JSON =====");
                })
                .flatMap(json -> webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/v9/airports")
                                .queryParam("api_key", apiKey)
                                .build())
                        .retrieve()
                        .bodyToMono(AirportDto.class))
                .map(this::convertToAirports)
                .doOnError(error -> log.error("Error fetching airports: {}", error.getMessage()));
    }

    @Override
    public Mono<List<Airport>> getAirportsByName(String name) {
        return getAllAirports()
                .map(airports -> airports.stream()
                        .filter(airport -> airport.getName() != null &&
                                airport.getName().toLowerCase().contains(name.toLowerCase()))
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
        airport.setIcao(response.getIcao());
        airport.setCountry(response.getCountry());
        airport.setLat(response.getLat());
        airport.setLng(response.getLng());
        return airport;
    }
}