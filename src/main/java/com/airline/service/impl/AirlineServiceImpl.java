package com.airline.service.impl;

import com.airline.model.Airline;
import com.airline.model.dto.AirlineDto;
import com.airline.service.AirlineService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final ObjectMapper objectMapper;

    @Value("${airlabs.api.key}")
    private String apiKey;

    public AirlineServiceImpl(WebClient webClient, ObjectMapper objectMapper) {
        this.webClient = webClient;
        this.objectMapper = objectMapper;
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
                .doOnNext(json -> {
                    log.info("===== AIRPORT API RESPONSE JSON =====");
                    log.info(toJsonString(json));
                    log.info("===== END JSON =====");
                })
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
        return airline;
    }

    private String toJsonString(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize value to JSON string", e);
            return String.valueOf(value);
        }
    }
}
