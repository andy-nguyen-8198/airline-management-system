package com.airline.service.impl;

import com.airline.model.Airline;
import com.airline.model.dto.AirlineDto;
import com.airline.service.AirlineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AirlineServiceImpl implements AirlineService {

    private static final Logger log = LoggerFactory.getLogger(AirlineServiceImpl.class);

    private final WebClient webClient;

    @Value("${airlabs.api.key}")
    private String apiKey;

    public AirlineServiceImpl(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Mono<List<Airline>> getAllAirlines() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v9/airlines")
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(AirlineDto.class)
                .map(this::convertToAirlines)
                .doOnError(error -> log.error("Error fetching airlines: {}", error.getMessage()));
    }

    private List<Airline> convertToAirlines(AirlineDto airlineDto) {
        return airlineDto.getAirlines().stream()
                .map(this::convertToAirline)
                .collect(Collectors.toList());
    }

    private Airline convertToAirline(AirlineDto.AirlineResponse response) {
        Airline airline = new Airline();
        airline.setName(response.getName());
        airline.setIata(response.getIata());
        airline.setIcao(response.getIcao());
        airline.setCountry(response.getCountry());
        airline.setStatus(response.getStatus());
        return airline;
    }
}