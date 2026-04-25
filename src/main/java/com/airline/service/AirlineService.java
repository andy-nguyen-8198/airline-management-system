package com.airline.service;

import com.airline.model.Airline;
import reactor.core.publisher.Mono;

import java.util.List;

public interface AirlineService {
    Mono<List<Airline>> getAllAirlines();
}