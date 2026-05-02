# Pattern: WebFlux Mono Service Chain

## Context
Project: Airline Management System
Discovered in: `FlightServiceImpl`, `AirlineServiceImpl`, `AirportServiceImpl`

---

## Pattern Description

All service methods return `Mono<List<T>>` and follow the same reactive chain pattern.

## Code Template

```java
@Override
public Mono<List<Model>> getData(String param) {
    return webClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/v9/{endpoint}")
            .queryParam("api_key", apiKey)
            .queryParam("filter_param", param)   // optional
            .build("endpoint"))
        .retrieve()
        .bodyToMono(DtoClass.class)
        .map(dto -> dto.getResponse().stream()
            .map(this::convertToModel)
            .collect(Collectors.toList()));
}

private Model convertToModel(DtoClass.DtoResponse dtoResponse) {
    Model model = new Model();
    model.setField(dtoResponse.getJsonField());
    return model;
}
```

## Key Points

1. **WebClient** is injected as Spring bean (configured in `WebClientConfig`)
2. **API key** is injected via `@Value("${airlabs.api.key}")`
3. **DTO wrapper** has `@JsonProperty("response")` matching AirLabs envelope
4. **Conversion** is done in a separate private `convertToModel()` method
5. **No error handling** at service level — exceptions propagate to controller

## When to Use

- Adding new AirLabs API endpoints
- Any new external API integration following request-response pattern

## Caveat

The pattern has NO error handling for:
- API key invalid (401)
- Rate limit exceeded (429)
- Network timeout (after 30s)
- Malformed JSON response

Consider adding `.onErrorResume()` or `.onErrorMap()` for production use.
