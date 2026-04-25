package com.airline.service;

import com.airline.model.Flight;
import reactor.core.publisher.Mono;

import java.util.List;

public interface FlightService {
    Mono<List<Flight>> getFlightsByDeparture(String departureIata);
}