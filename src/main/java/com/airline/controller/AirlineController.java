package com.airline.controller;

import com.airline.model.Airline;
import com.airline.service.AirlineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AirlineController {

    private final AirlineService airlineService;

    @GetMapping("/")
    public String showHomePage() {
        return "index";
    }

    @GetMapping("/airlines")
    public Mono<String> showAirlinesPage(Model model) {
        return airlineService.getAllAirlines()
                .doOnNext(airlines -> model.addAttribute("airlines", airlines))
                .doOnError(error -> {
                    log.error("Error fetching airlines: {}", error.getMessage());
                    model.addAttribute("error", "Failed to fetch airline data. Please try again.");
                })
                .onErrorReturn("airlines");
    }
}