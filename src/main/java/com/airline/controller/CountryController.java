package com.airline.controller;

import com.airline.service.CountryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

/**
 * Handles the Countries Directory screen.
 *
 * Follows controller-view-pattern.md:
 *   - Returns Mono<String> (ViewName) for reactive MVC
 *   - doOnNext populates model attributes
 *   - doOnError sets "error" attribute for template error banner
 *
 * Endpoint: GET /countries
 * Supports optional filters:
 *   ?continent=AS   → server-side continent filter
 *   ?code=VN        → ISO-2 lookup (2 chars)
 *   ?code=VNM       → ISO-3 lookup (3 chars, auto-detected by CountryService)
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class CountryController {

    private static final int MAX_CODE_LENGTH = 3;

    private final CountryService countryService;

    @GetMapping("/countries")
    public Mono<String> showCountriesPage(
            @RequestParam(required = false) String continent,
            @RequestParam(required = false) String code,
            Model model) {

        // ── Input validation (CI-011: validate before calling service) ─────────
        if (code != null && !code.isBlank()) {
            String trimmedCode = code.trim().toUpperCase();
            if (trimmedCode.length() < 2 || trimmedCode.length() > MAX_CODE_LENGTH) {
                model.addAttribute("error",
                        "Invalid code '" + code + "'. Enter a 2-letter (ISO-2) or 3-letter (ISO-3) country code.");
                model.addAttribute("searchCode", code);
                model.addAttribute("selectedContinent", continent);
                return Mono.just("countries");
            }
            code = trimmedCode; // normalize to uppercase
        }

        // ── Re-populate form fields regardless of result ───────────────────────
        model.addAttribute("selectedContinent", continent);
        model.addAttribute("searchCode", code);

        // ── Resolve which service method to call ──────────────────────────────
        // Precedence: code > continent > all (documented in dev-output CI-015)
        final String finalCode = code;
        var result = (finalCode != null && !finalCode.isBlank())
                ? countryService.getCountriesByCode(finalCode)
                : (continent != null && !continent.isBlank())
                        ? countryService.getCountriesByContinent(continent)
                        : countryService.getAllCountries();

        // ── Reactive chain ────────────────────────────────────────────────────
        return result
                .doOnNext(countries -> model.addAttribute("countries", countries))
                .doOnError(error -> {
                    log.error("Error loading countries page: {}", error.getMessage());
                    // User-facing message: generic — never expose API key, stack trace, or URL
                    model.addAttribute("error",
                            "Failed to fetch country data. Please try again later.");
                })
                .onErrorReturn("countries");
    }
}
