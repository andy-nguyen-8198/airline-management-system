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
        @JsonProperty("name")
        private String name;
        
        @JsonProperty("iata_code")
        private String iata;
        
        @JsonProperty("icao_code")
        private String icao;
        
        @JsonProperty("country_code")
        private String country;
        
        @JsonProperty("lat")
        private Double lat;
        
        @JsonProperty("lng")
        private Double lng;
    }
}