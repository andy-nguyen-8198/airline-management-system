package com.airline.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Airport {
    private String name;
    private String iata;
    private String city;
    private String country;
    private Double lat;
    private Double lng;
}