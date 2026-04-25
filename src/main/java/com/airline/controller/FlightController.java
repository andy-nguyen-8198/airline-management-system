package com.airline.controller;

import com.airline.model.Flight;
import com.airline.service.FlightService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class FlightController {

    private final FlightService flightService;

    @GetMapping("/flights")
    public String showFlightsPage() {
        return "flights";
    }

    @GetMapping("/flights/search")
    public Mono<String> searchFlights(@RequestParam String departureIata, Model model) {
        log.info("Searching flights for departure: {}", departureIata);

        return flightService.getFlightsByDeparture(departureIata)
                .doOnNext(flights -> {
                    model.addAttribute("flights", flights);
                    model.addAttribute("departureIata", departureIata);
                })
                .doOnError(error -> {
                    log.error("Error searching flights: {}", error.getMessage());
                    model.addAttribute("error", "Failed to fetch flight data. Please try again.");
                })
                .thenReturn("flights");
    }
}