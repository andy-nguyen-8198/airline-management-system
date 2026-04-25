package com.airline.controller;

import com.airline.model.Airport;
import com.airline.service.AirportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;\ư
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AirportController {

    private final AirportService airportService;

    @GetMapping("/airports")
    public Mono<String> showAirportsPage(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            Model model) {

        Mono<List<Airport>> airportsMono;

        if (city != null && !city.trim().isEmpty()) {
            airportsMono = airportService.getAirportsByCity(city.trim());
            model.addAttribute("filterType", "city");
            model.addAttribute("filterValue", city);
        } else if (country != null && !country.trim().isEmpty()) {
            airportsMono = airportService.getAirportsByCountry(country.trim());
            model.addAttribute("filterType", "country");
            model.addAttribute("filterValue", country);
        } else {
            airportsMono = airportService.getAllAirports();
        }

        return airportsMono
                .doOnNext(airports -> model.addAttribute("airports", airports))
                .doOnError(error -> {
                    log.error("Error fetching airports: {}", error.getMessage());
                    model.addAttribute("error", "Failed to fetch airport data. Please try again.");
                })
                .thenReturn("airports");
    }
}