# Pattern: AirLabs DTO Wrapper

## Context
Project: Airline Management System
Discovered in: `FlightDto`, `AirlineDto`, `AirportDto`

---

## Pattern Description

AirLabs API returns JSON with a `{ "response": [...] }` envelope. Each DTO class wraps an inner class to match this structure.

## Code Template

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityDto {

    @JsonProperty("response")
    private List<EntityResponse> response;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EntityResponse {
        
        @JsonProperty("field_name_in_json")
        private String fieldName;
        
        @JsonProperty("another_field")
        private String anotherField;
        
        // Fields with underscore_naming in JSON
        // map to camelCase Java fields via @JsonProperty
    }
}
```

## AirLabs JSON Structure

```json
{
  "response": [
    {
      "flight_number": "AA123",
      "airline_iata": "AA",
      "dep_iata": "JFK",
      "arr_iata": "LAX",
      "status": "en-route",
      "dep_time": "2024-01-15 14:30",
      "arr_time": "2024-01-15 17:45"
    }
  ]
}
```

## Field Mapping Reference

### FlightDto.FlightResponse
| JSON field | Java field |
|-----------|-----------|
| `flight_number` | `flightNumber` |
| `airline_iata` | `airlineIata` |
| `airline_icao` | `airlineIcao` |
| `dep_iata` | `depIata` |
| `arr_iata` | `arrIata` |
| `status` | `status` |
| `dep_time` | `depTime` (String) |
| `arr_time` | `arrTime` (String) |

### AirlineDto.AirlineResponse
| JSON field | Java field |
|-----------|-----------|
| `name` | `name` |
| `iata_code` | `iataCode` |
| `icao_code` | `icaoCode` |

### AirportDto.AirportResponse
| JSON field | Java field |
|-----------|-----------|
| `name` | `name` |
| `iata_code` | `iataCode` |
| `icao_code` | `icaoCode` |
| `country_code` | `countryCode` |
| `lat` | `lat` |
| `lng` | `lng` |

## When to Use

- Adding any new AirLabs API endpoint (all use same `{ "response": [...] }` envelope)
- Any external API that returns array wrapped in an object key

## Caveat

Date/time fields (`dep_time`, `arr_time`) come as `String` in DTO — conversion to `LocalDateTime` happens in `FlightServiceImpl.convertToFlight()` with format `"yyyy-MM-dd HH:mm"`.
