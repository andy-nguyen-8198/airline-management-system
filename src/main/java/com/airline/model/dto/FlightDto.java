package com.airline.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightDto {
    @JsonProperty("response")
    private List<FlightResponse> flights;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlightResponse {
        @JsonProperty("flight_number")
        private String flightNumber;

        @JsonProperty("airline_iata")
        private String airlineIata;

        @JsonProperty("airline_icao")
        private String airlineIcao;

        @JsonProperty("dep_iata")
        private String depIata;

        @JsonProperty("arr_iata")
        private String arrIata;

        @JsonProperty("status")
        private String status;

        @JsonProperty("dep_time")
        private String depTime;

        @JsonProperty("arr_time")
        private String arrTime;
    }
}