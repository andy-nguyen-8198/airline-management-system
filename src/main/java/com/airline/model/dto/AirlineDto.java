package com.airline.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AirlineDto {
    @JsonProperty("response")
    private List<AirlineResponse> airlines;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AirlineResponse {
        private String name;
        private String iata;
        private String icao;
        private String country;
        private String status;
    }
}