package com.airline.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AirportDto {
    @JsonProperty("response")
    private List<AirportResponse> airports;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AirportResponse {
        private String name;
        private String iata;
        private String city;
        private String country;
        private Double lat;
        private Double lng;
    }
}