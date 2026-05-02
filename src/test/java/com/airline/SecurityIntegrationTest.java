package com.airline;

import com.airline.service.AirlineService;
import com.airline.service.AirportService;
import com.airline.service.CountryService;
import com.airline.service.FlightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Value("${airlabs.api.key}")
    private String apiKey;

    @MockBean private AirlineService airlineService;
    @MockBean private AirportService airportService;
    @MockBean private FlightService flightService;
    @MockBean private CountryService countryService;

    @BeforeEach
    void setUp() {
        when(airlineService.getAllAirlines()).thenReturn(Mono.just(List.of()));
        when(airportService.getAllAirports()).thenReturn(Mono.just(List.of()));
        when(airportService.getAirportsByName(anyString())).thenReturn(Mono.just(List.of()));
        when(airportService.getAirportsByCountry(anyString())).thenReturn(Mono.just(List.of()));
        when(flightService.getFlightsByDeparture(anyString())).thenReturn(Mono.just(List.of()));
        when(countryService.getAllCountries()).thenReturn(Mono.just(List.of()));
        when(countryService.getCountriesByContinent(anyString())).thenReturn(Mono.just(List.of()));
        when(countryService.getCountriesByCode(anyString())).thenReturn(Mono.just(List.of()));
    }

    // TC-020: Cross-cutting — all routes return HTTP 200 without any authentication
    @ParameterizedTest
    @ValueSource(strings = {"/", "/airlines", "/airports", "/flights", "/countries"})
    void allRoutes_noAuthentication_returns200(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk());
    }

    // TC-021: CI-001 regression — API key must NOT appear in any HTML response
    @ParameterizedTest
    @ValueSource(strings = {"/", "/airlines", "/airports", "/flights", "/countries"})
    void allRoutes_apiKeyNotLeakedInHtml(String path) throws Exception {
        MvcResult result = mockMvc.perform(get(path))
                .andReturn();

        String html = result.getResponse().getContentAsString();
        // CI-001: the injected API key must never be rendered in HTML
        assertThat(html).doesNotContain(apiKey);
        // Generic guard: no API key parameter names should appear in HTML either
        assertThat(html).doesNotContain("api_key");
    }
}
