package com.airline.service.impl;

import com.airline.model.Airline;
import com.airline.model.dto.AirlineDto;
import com.airline.service.AirlineService;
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
public class AirlineServiceImpl implements AirlineService {

    private final WebClient webClient;

    @Override
    public Mono<List<Airline>> getAllAirlines() {
        return webClient.get()
                .uri("/v9/airlines")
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