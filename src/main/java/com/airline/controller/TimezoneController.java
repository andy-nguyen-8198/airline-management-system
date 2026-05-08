package com.airline.controller;

import com.airline.service.TimezoneService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

/**
 * Handles the Timezones Directory screen.
 *
 * Follows controller-view-pattern.md:
 *   - Returns Mono<String> (ViewName) for reactive MVC
 *   - doOnNext populates model attributes
 *   - doOnError sets "error" attribute for template error banner
 *
 * Endpoint: GET /timezones
 * Supports optional filter:
 *   ?country=US  → in-memory country code filter (no AirLabs server-side support, AG-010)
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class TimezoneController {

    private final TimezoneService timezoneService;

    @GetMapping("/timezones")
    public Mono<String> showTimezonesPage(
            @RequestParam(required = false) String country,
            Model model) {

        // Normalize country code: trim + uppercase before filtering (BR-016)
        final String normalizedCountry = (country != null && !country.isBlank())
                ? country.trim().toUpperCase()
                : null;

        model.addAttribute("searchCountry", normalizedCountry);

        var result = (normalizedCountry != null)
                ? timezoneService.getTimezonesByCountry(normalizedCountry)
                : timezoneService.getAllTimezones();

        return result
                .doOnNext(timezones -> model.addAttribute("timezones", timezones))
                .doOnError(error -> {
                    log.error("Error loading timezones page: {}", error.getMessage());
                    model.addAttribute("error",
                            "Failed to fetch timezone data. Please try again later.");
                })
                .thenReturn("timezones");
    }
}
