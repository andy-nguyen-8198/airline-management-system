package com.airline.service;

import com.airline.model.Airport;
import reactor.core.publisher.Mono;

import java.util.List;

public interface AirportService {
    Mono<List<Airport>> getAllAirports();
    Mono<List<Airport>> getAirportsByCity(String city);
    Mono<List<Airport>> getAirportsByCountry(String country);
}