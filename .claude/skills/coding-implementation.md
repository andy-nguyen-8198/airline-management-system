# SKILL: Coding Implementation Handbook
## Dev Agent — Airline Management System

**Purpose**: Practical programming handbook for the Dev Agent.
**Scope**: Convert BA User Stories → production-ready code following established project patterns.
**Cross-reference**: `agents/dev-agent.md` (protocol) | `hooks/dev-checklist.md` (QG) | `memory/mistakes.md` (known bugs)

---

## TABLE OF CONTENTS

1. [Step-by-step Coding](#1-step-by-step-coding--ba-requirements--actual-code)
2. [Error Handling](#2-error-handling--external-api-calls)
3. [Efficiency — Lombok & DTO Wrapper](#3-efficiency--lombok--dto-wrapper)
4. [Self-Correction Protocol](#4-self-correction-protocol)

---

## 1. STEP-BY-STEP CODING — BA Requirements → Actual Code

### Overall Process

```
BA User Story
    │
    ▼
[1.1] Read User Story → identify API endpoint + data fields
    │
    ▼
[1.2] Design DTO class from API response JSON
    │
    ▼
[1.3] Design Domain Model from DTO
    │
    ▼
[1.4] Write Service Interface
    │
    ▼
[1.5] Write ServiceImpl (reactive chain)
    │
    ▼
[1.6] Write Controller
    │
    ▼
[1.7] Write Thymeleaf Template
    │
    ▼
[1.8] Update NavBar in all templates
```

---

### 1.1 Read User Story → Identify Technical Requirements

**Sample input** (from `ba-output.md`):

> **US-006: Browse All Countries**
> As a traveler, I want to see a list of all countries with their codes,
> So that I can look up a country's ISO code quickly.
>
> **AC-006-1**: Given I navigate to `/countries`, When the page loads, Then I see a table with: Name, ISO-2, ISO-3, Continent, Currency, Population.
> **AC-006-2**: Given the page loads, When data is fetched, Then countries are in alphabetical order.
> **AC-006-3**: Given the API is unavailable, When the page loads, Then I see an error message.

**Extraction checklist from User Story**:

```
From AC-006-1 → need to extract:
  ✓ Endpoint: GET /countries
  ✓ Data fields to display: name, code (ISO-2), code3 (ISO-3), continent, currency, population
  ✓ Template name: "countries"

From AC-006-2 → need to implement:
  ✓ Sort: alphabetical by name (BR-009)

From AC-006-3 → need to implement:
  ✓ Error handling: model.addAttribute("error", message)
  ✓ Template: th:if="${error}" alert banner

From US-007 (filter by continent) → add:
  ✓ Query param: ?continent=AS (server-side via AirLabs)

From US-008 (lookup by code) → add:
  ✓ Query param: ?code=VN (ISO-2) or ?code3=VNM (ISO-3)
  ✓ Auto-detect: if input.length() == 2 → code, == 3 → code3
```

---

### 1.2 Design DTO from API Response

**Principle**: DTO maps **exactly 1-1** with JSON response. Do not skip fields that are used. Do not copy fields that are not used.

**AirLabs `/v9/countries` response**:
```json
{
  "response": [
    {
      "code": "VN",
      "code3": "VNM",
      "name": "Vietnam",
      "continent": "AS",
      "currency": "VND",
      "population": 97338000,
      "names": { "en": "Vietnam", "vi": "Việt Nam" }
    }
  ]
}
```

**Generated DTO** (`src/main/java/com/airline/model/dto/CountryDto.java`):

```java
package com.airline.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryDto {

    @JsonProperty("response")                  // ← MUST: AirLabs envelope key
    private List<CountryResponse> countries;   // ← field name matters for getter

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CountryResponse {

        @JsonProperty("code")
        private String code;                   // ISO-2 (e.g., "VN")

        @JsonProperty("code3")
        private String code3;                  // ISO-3 (e.g., "VNM")

        @JsonProperty("name")
        private String name;                   // Country name in English

        @JsonProperty("continent")
        private String continent;              // AF/AN/AS/EU/NA/OC/SA — null on free plan

        @JsonProperty("currency")
        private String currency;               // e.g., "VND" — null on free plan

        @JsonProperty("population")
        private Long population;               // Long NOT Integer — null on free plan

        // EXCLUDED: "names" (multilingual) — BR-013, out of scope v1
    }
}
```

**Key design decisions recorded**:

| Field | Type | Reason |
|-------|------|--------|
| `population` | `Long` | Avoids overflow for large populations; `Integer.MAX_VALUE` ≈ 2.1B — sufficient but `Long` is safer (CI-012) |
| `continent`/`currency` | `String` (nullable) | Returns null on free plan — do not use `@NonNull` (CI-013) |
| `names` | *excluded* | BR-013: multilingual names out of scope v1 — no need for `@JsonIgnoreProperties` |

---

### 1.3 Design Domain Model

**Principle**: Model is a pure POJO. No Jackson, JPA, or Spring annotations. Contains only fields **displayed in the UI**.

```java
// FILE: src/main/java/com/airline/model/Country.java
package com.airline.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Country {
    private String name;
    private String code;
    private String code3;
    private String continent;
    private String currency;
    private Long population;
}
```

**DTO vs Model comparison**:

```
CountryDto.CountryResponse    →    Country
─────────────────────────────────────────────
code (String)                 →    code (String)      ✅ 1-1
code3 (String)                →    code3 (String)     ✅ 1-1
name (String)                 →    name (String)      ✅ 1-1
continent (String, nullable)  →    continent (String) ✅ 1-1, null preserved
currency (String, nullable)   →    currency (String)  ✅ 1-1, null preserved
population (Long, nullable)   →    population (Long)  ✅ 1-1, null preserved
[excluded: names]             →    [not present]      ✅ intentional
```

---

### 1.4 Service Interface

```java
// FILE: src/main/java/com/airline/service/CountryService.java
package com.airline.service;

import com.airline.model.Country;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CountryService {
    Mono<List<Country>> getAllCountries();
    Mono<List<Country>> getCountriesByContinent(String continent);
    Mono<List<Country>> getCountryByCode(String code);
}
```

**Rule**: Interface only declares the signature. No implementation, no `@Service` annotation.

---

### 1.5 ServiceImpl — Reactive Chain

```java
// FILE: src/main/java/com/airline/service/impl/CountryServiceImpl.java
package com.airline.service.impl;

import com.airline.model.Country;
import com.airline.model.dto.CountryDto;
import com.airline.service.CountryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CountryServiceImpl implements CountryService {

    private final WebClient webClient;

    @Value("${airlabs.api.key}")         // ← NO fallback value (CI-001 lesson)
    private String apiKey;

    @Override
    public Mono<List<Country>> getAllCountries() {
        return fetchCountries(uriBuilder -> uriBuilder
                .path("/v9/countries")
                .queryParam("api_key", apiKey)
                .build());
    }

    @Override
    public Mono<List<Country>> getCountriesByContinent(String continent) {
        return fetchCountries(uriBuilder -> uriBuilder
                .path("/v9/countries")
                .queryParam("api_key", apiKey)
                .queryParam("continent", continent)  // server-side filter (superior to in-memory)
                .build());
    }

    @Override
    public Mono<List<Country>> getCountryByCode(String code) {
        // Auto-detect ISO-2 vs ISO-3 by length (BR-011)
        String paramName = (code.length() == 3) ? "code3" : "code";
        return fetchCountries(uriBuilder -> uriBuilder
                .path("/v9/countries")
                .queryParam("api_key", apiKey)
                .queryParam(paramName, code)
                .build());
    }

    // ── Shared fetch helper ────────────────────────────────────────────────────

    private Mono<List<Country>> fetchCountries(
            java.util.function.Function<org.springframework.web.util.UriBuilder,
                    java.net.URI> uriFunction) {
        return webClient.get()
                .uri(uriFunction)
                .retrieve()
                .bodyToMono(CountryDto.class)
                .map(this::convertToCountries)
                .doOnError(e -> log.error("Error fetching countries: {}", e.getMessage()));
                // ← see Section 2 for enhanced error handling
    }

    // ── Conversion ─────────────────────────────────────────────────────────────

    private List<Country> convertToCountries(CountryDto dto) {
        if (dto.getCountries() == null) return List.of();   // ← null guard (CI-014 lesson)
        return dto.getCountries().stream()
                .filter(r -> r != null && r.getName() != null)   // defensive filter
                .map(this::convertToCountry)
                .sorted(Comparator.comparing(Country::getName,   // BR-009: alphabetical
                        Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    private Country convertToCountry(CountryDto.CountryResponse r) {
        Country c = new Country();
        c.setName(r.getName());
        c.setCode(r.getCode());
        c.setCode3(r.getCode3());
        c.setContinent(r.getContinent());   // nullable — null preserved as-is
        c.setCurrency(r.getCurrency());     // nullable
        c.setPopulation(r.getPopulation()); // nullable (Long)
        return c;
        // NOTE: field names match their actual meaning (CI-003 lesson — no airlineName=iataCode)
    }
}
```

---

### 1.6 Controller

```java
// FILE: src/main/java/com/airline/controller/CountryController.java
package com.airline.controller;

import com.airline.model.Country;
import com.airline.service.CountryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CountryController {

    private final CountryService countryService;

    @GetMapping("/countries")
    public Mono<String> showCountriesPage(
            @RequestParam(required = false) String continent,
            @RequestParam(required = false) String code,
            Model model) {

        // Input validation BEFORE calling service (CI-011 lesson)
        if (code != null && !code.isBlank() && code.length() != 2 && code.length() != 3) {
            model.addAttribute("error", "Invalid code. Please enter a 2 or 3 letter ISO code.");
            model.addAttribute("selectedContinent", continent);
            model.addAttribute("searchCode", code);
            return Mono.just("countries");
        }

        // Determine which service method to call
        Mono<List<Country>> result;
        if (code != null && !code.isBlank()) {
            result = countryService.getCountryByCode(code);
        } else if (continent != null && !continent.isBlank()) {
            result = countryService.getCountriesByContinent(continent);
        } else {
            result = countryService.getAllCountries();
        }

        // Re-populate form fields
        model.addAttribute("selectedContinent", continent);
        model.addAttribute("searchCode", code);

        return result
                .doOnNext(countries -> model.addAttribute("countries", countries))
                .doOnError(error -> {
                    log.error("Error fetching countries: {}", error.getMessage());
                    model.addAttribute("error", "Failed to fetch country data. Please try again.");
                })
                .thenReturn("countries");
    }
}
```

---

### 1.7 Thymeleaf Template

```html
<!-- FILE: src/main/resources/templates/countries.html -->
<!doctype html>
<html xmlns:th="http://www.thymeleaf.org" lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Countries - Airline Information System</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <link href="/css/style.css" rel="stylesheet"/>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
  <div class="container">
    <a class="navbar-brand" href="/">Airline Info System</a>
    <div class="collapse navbar-collapse" id="navbarNav">
      <ul class="navbar-nav">
        <li class="nav-item"><a class="nav-link" href="/">Home</a></li>
        <li class="nav-item"><a class="nav-link" href="/flights">Flights</a></li>
        <li class="nav-item"><a class="nav-link" href="/airports">Airports</a></li>
        <li class="nav-item"><a class="nav-link" href="/airlines">Airlines</a></li>
        <li class="nav-item"><a class="nav-link active" href="/countries">Countries</a></li>
      </ul>
    </div>
  </div>
</nav>

<main class="container mt-4">
  <div class="row">
    <div class="col-md-12">
      <h2>Country Directory</h2>

      <!-- FILTER FORM -->
      <form action="/countries" method="get" class="mb-4">
        <div class="row">
          <div class="col-md-4">
            <select class="form-select" name="continent">
              <option value="">All Continents</option>
              <option value="AF" th:selected="${selectedContinent == 'AF'}">Africa (AF)</option>
              <option value="AN" th:selected="${selectedContinent == 'AN'}">Antarctica (AN)</option>
              <option value="AS" th:selected="${selectedContinent == 'AS'}">Asia (AS)</option>
              <option value="EU" th:selected="${selectedContinent == 'EU'}">Europe (EU)</option>
              <option value="NA" th:selected="${selectedContinent == 'NA'}">North America (NA)</option>
              <option value="OC" th:selected="${selectedContinent == 'OC'}">Oceania (OC)</option>
              <option value="SA" th:selected="${selectedContinent == 'SA'}">South America (SA)</option>
            </select>
          </div>
          <div class="col-md-4">
            <input type="text" class="form-control" name="code"
                   placeholder="ISO code (e.g. VN or VNM)"
                   th:value="${searchCode}"/>
          </div>
          <div class="col-md-2">
            <button class="btn btn-primary w-100" type="submit">Filter</button>
          </div>
          <div class="col-md-2">
            <a href="/countries" class="btn btn-outline-secondary w-100">Clear</a>
          </div>
        </div>
      </form>

      <!-- ERROR BANNER — always include -->
      <div th:if="${error}" class="alert alert-danger" role="alert">
        <span th:text="${error}"></span>
      </div>

      <!-- DATA TABLE -->
      <div th:if="${countries}">
        <div th:if="${#lists.isEmpty(countries)}" class="alert alert-info">
          No countries found matching the filter criteria.
        </div>
        <div th:if="${!#lists.isEmpty(countries)}" class="table-responsive">
          <table class="table table-striped">
            <thead>
              <tr>
                <th>Country Name</th>
                <th>ISO-2</th>
                <th>ISO-3</th>
                <th>Continent</th>
                <th>Currency</th>
                <th>Population</th>
              </tr>
            </thead>
            <tbody>
              <tr th:each="country : ${countries}">
                <td th:text="${country.name}"></td>
                <td><code th:text="${country.code}"></code></td>
                <td><code th:text="${country.code3 != null ? country.code3 : 'N/A'}"></code></td>
                <!-- NULLABLE FIELDS: always use ternary (CI-013 lesson) -->
                <td th:text="${country.continent != null ? country.continent : 'N/A'}"></td>
                <td th:text="${country.currency != null ? country.currency : 'N/A'}"></td>
                <td th:text="${country.population != null
                    ? #numbers.formatInteger(country.population, 1, 'COMMA')
                    : 'N/A'}"></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

    </div>
  </div>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
```

---

### 1.8 NavBar Update — MANDATORY

After adding Countries, update nav-item in **all** existing templates:

```html
<!-- Add to navbar in: index.html, airlines.html, airports.html, flights.html -->
<li class="nav-item">
  <a class="nav-link" href="/countries">Countries</a>
</li>
```

---

## 2. ERROR HANDLING — External API Calls

### 2.1 AirLabs Error Hierarchy

```
AirLabs API call failures:
├── Network/Timeout (30s)       → WebClientRequestException
├── HTTP 4xx
│   ├── 401 Unauthorized        → WebClientResponseException.Unauthorized
│   ├── 403 Forbidden           → WebClientResponseException.Forbidden
│   └── 429 Too Many Requests   → WebClientResponseException (rate limit)
├── HTTP 5xx (AirLabs down)     → WebClientResponseException.ServiceUnavailable
├── Malformed JSON              → DecodingException
└── Buffer overflow (>10MB)     → DataBufferLimitException
```

### 2.2 Current Project Standard (Minimal)

Current pattern in the project (FlightServiceImpl, AirlineServiceImpl):

```java
.doOnError(e -> log.error("Error fetching xxx: {}", e.getMessage()))
// ↑ Log only — error propagates to controller → controller sets error attribute
```

**When to use**: Every new feature must have at least this pattern.

### 2.3 Enhanced Error Handling (Recommended)

Improvement recommended per AG-004 from `sa-output.md`:

```java
private Mono<List<Country>> fetchCountries(/* ... */) {
    return webClient.get()
            .uri(uriFunction)
            .retrieve()
            // ── Classify HTTP errors ───────────────────────────────────────────
            .onStatus(status -> status.value() == 401, response ->
                Mono.error(new IllegalStateException(
                    "AirLabs API key invalid (401). Check AIRLABS_API_KEY env var.")))
            .onStatus(status -> status.value() == 429, response ->
                Mono.error(new IllegalStateException(
                    "AirLabs rate limit exceeded (429). Retry after delay.")))
            .onStatus(status -> status.is5xxServerError(), response ->
                Mono.error(new IllegalStateException(
                    "AirLabs server error (" + response.statusCode() + "). Service may be down.")))
            // ── Deserialize ────────────────────────────────────────────────────
            .bodyToMono(CountryDto.class)
            .map(this::convertToCountries)
            // ── Timeout (belt-and-suspenders — WebClientConfig has 30s at TCP level) ──
            .timeout(java.time.Duration.ofSeconds(25),
                Mono.error(new java.util.concurrent.TimeoutException("AirLabs timed out after 25s")))
            // ── Graceful fallback ─────────────────────────────────────────────
            .onErrorResume(java.util.concurrent.TimeoutException.class, e -> {
                log.warn("AirLabs timeout: {}", e.getMessage());
                return Mono.just(List.of());          // degrade: empty list, no crash
            })
            .onErrorResume(IllegalStateException.class, e -> {
                log.error("AirLabs API error: {}", e.getMessage());
                return Mono.error(e);                 // re-throw → controller shows error banner
            })
            .doOnError(e -> log.error("Unexpected error fetching countries: {}", e.getMessage()));
}
```

### 2.4 Retry Pattern (for rate-limited endpoints)

```java
import reactor.util.retry.Retry;
import java.time.Duration;

.bodyToMono(CountryDto.class)
.retryWhen(
    Retry.backoff(3, Duration.ofSeconds(1))         // 3 retries, exponential backoff
         .maxBackoff(Duration.ofSeconds(10))         // max 10 seconds wait
         .filter(e -> e instanceof WebClientResponseException.TooManyRequests)  // retry 429 only
         .onRetryExhaustedThrow((spec, signal) ->
             new IllegalStateException("AirLabs rate limit. Max retries exhausted."))
)
```

**Note**: Retry is only for **idempotent GET requests**. Do not use for POST/PUT.

### 2.5 Fallback Data Pattern

```java
// When "degrade gracefully" is needed instead of crashing:
.onErrorResume(Exception.class, e -> {
    log.warn("AirLabs unavailable, returning empty list: {}", e.getMessage());
    return Mono.just(List.of());    // user sees empty table, not error page
})

// When error message must be shown to user (current project standard):
// → Do NOT use onErrorResume in service
// → Let error propagate to controller
// → Controller's doOnError sets model.addAttribute("error", message)
```

### 2.6 Controller-level Error Display

Template pattern must include:

```html
<!-- In EVERY template that fetches data from external API -->
<div th:if="${error}" class="alert alert-danger" role="alert">
  <span th:text="${error}"></span>
</div>
```

Controller must ensure:

```java
.doOnError(error -> {
    // Log full details on server
    log.error("Error fetching countries: {}", error.getMessage());
    // User-facing message must be generic — do not expose stack trace, key, or URL
    model.addAttribute("error", "Failed to fetch country data. Please try again later.");
})
```

---

## 3. EFFICIENCY — Lombok & DTO Wrapper

### 3.1 Lombok — Required Annotation Set

#### @Data + @NoArgsConstructor + @AllArgsConstructor (for DTO and Model)

```java
// INSTEAD OF writing manually:
public class Country {
    private String name;
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean equals(Object o) { /* ... */ }
    public int hashCode() { /* ... */ }
    public String toString() { /* ... */ }
    public Country() {}
    public Country(String name) { this.name = name; }
}

// USE:
@Data               // getter + setter + equals + hashCode + toString
@NoArgsConstructor  // Country()
@AllArgsConstructor // Country(name, code, ...)
public class Country {
    private String name;
    private String code;
    // ... Lombok generates everything
}
```

#### @RequiredArgsConstructor (for Service and Controller)

```java
// INSTEAD OF:
@Autowired
private CountryService countryService;  // field injection — NOT testable without Spring

// USE:
@RequiredArgsConstructor    // Lombok generates constructor-based injection
public class CountryController {
    private final CountryService countryService;  // ← final required by Lombok
    // Spring injects via constructor — testable without Spring container
}
```

#### @Slf4j (for logging)

```java
// INSTEAD OF:
private static final Logger log = LoggerFactory.getLogger(CountryController.class);

// USE:
@Slf4j
public class CountryController {
    // log.info(...) ready to use — Lombok generates the field
}
```

#### Annotation matrix by class type

| Class Type | @Data | @NoArgsConstructor | @AllArgsConstructor | @RequiredArgsConstructor | @Slf4j |
|-----------|-------|--------------------|--------------------|-----------------------------|--------|
| DTO class | ✅ | ✅ | ✅ | ❌ | ❌ |
| Domain Model | ✅ | ✅ | ✅ | ❌ | ❌ |
| @Service impl | ❌ | ❌ | ❌ | ✅ | ✅ |
| @Controller | ❌ | ❌ | ❌ | ✅ | ✅ |
| @Configuration | ❌ | ❌ | ❌ | ❌ | ❌ |

### 3.2 DTO Wrapper Pattern — AirLabs Envelope

**Why it's needed**: AirLabs does not return arrays directly. All responses are wrapped in `{"response":[...]}`.

```java
// AirLabs returns:
{ "response": [ {...}, {...} ] }

// CANNOT use:
.bodyToMono(List.class)          // Jackson doesn't know this is List<Country>

// MUST use:
.bodyToMono(CountryDto.class)    // Jackson maps "response" → List<CountryResponse>
```

**Standard structure** (from `dto-wrapper-pattern.md`):

```java
@Data @NoArgsConstructor @AllArgsConstructor
public class CountryDto {

    @JsonProperty("response")           // ← key in JSON: "response"
    private List<CountryResponse> countries;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CountryResponse {
        @JsonProperty("code")           // ← "code" in JSON
        private String code;            // ← camelCase Java field
    }
}
```

**Access pattern in service**:

```java
dto.getCountries()           // Java field name (countries)
// NOT:
dto.getResponse()            // ← wrong — Java field name is "countries", not "response"
```

> **Note**: `@JsonProperty("response")` affects Jackson deserialization.
> The Java field getter (`getCountries()`) is used normally in code.

### 3.3 Concise Code with Stream API

```java
// VERBOSE (without streams):
List<Country> result = new ArrayList<>();
for (CountryDto.CountryResponse r : dto.getCountries()) {
    Country c = new Country();
    c.setName(r.getName());
    result.add(c);
}
Collections.sort(result, (a, b) -> a.getName().compareTo(b.getName()));
return result;

// CONCISE (with streams + Comparator):
return dto.getCountries().stream()
        .filter(r -> r != null && r.getName() != null)
        .map(this::convertToCountry)
        .sorted(Comparator.comparing(Country::getName,
                Comparator.nullsLast(String::compareTo)))
        .collect(Collectors.toList());
```

### 3.4 Shared fetch helper — DRY in ServiceImpl

When multiple methods call the same endpoint with different params, use a shared helper:

```java
// DON'T REPEAT:
public Mono<List<Country>> getAllCountries() {
    return webClient.get()
            .uri(b -> b.path("/v9/countries").queryParam("api_key", apiKey).build())
            .retrieve().bodyToMono(CountryDto.class).map(this::convertToCountries)
            .doOnError(e -> log.error("...", e.getMessage()));
}

public Mono<List<Country>> getCountriesByContinent(String continent) {
    return webClient.get()
            .uri(b -> b.path("/v9/countries").queryParam("api_key", apiKey)
                    .queryParam("continent", continent).build())
            .retrieve().bodyToMono(CountryDto.class).map(this::convertToCountries)
            .doOnError(e -> log.error("...", e.getMessage()));    // ← duplicated
}

// USE SHARED HELPER:
private Mono<List<Country>> fetchCountries(
        Function<UriBuilder, URI> uriFunction) {
    return webClient.get()
            .uri(uriFunction)
            .retrieve()
            .bodyToMono(CountryDto.class)
            .map(this::convertToCountries)
            .doOnError(e -> log.error("Error fetching countries: {}", e.getMessage()));
}

public Mono<List<Country>> getAllCountries() {
    return fetchCountries(b -> b.path("/v9/countries")
            .queryParam("api_key", apiKey).build());
}

public Mono<List<Country>> getCountriesByContinent(String continent) {
    return fetchCountries(b -> b.path("/v9/countries")
            .queryParam("api_key", apiKey)
            .queryParam("continent", continent).build());
}
```

---

## 4. SELF-CORRECTION PROTOCOL

Before outputting any code, Dev Agent must run through this checklist in order. **Do not submit if any item FAILs.**

### 4.1 Checklist Level 0 — Mistakes.md Cross-check

Read each issue in `mistakes.md`, verify the new code **does not repeat it**:

```
[ ] CI-001 CRITICAL — Hardcoded fallback API key
    Check: @Value("${airlabs.api.key}") — does it have ":fallback_value"?
    Pass condition: only ${airlabs.api.key}, no colon fallback

[ ] CI-002 HIGH — Raw API response log at INFO level
    Check: is there doOnNext(json -> log.info(objectMapper.writeValueAsString(json)))?
    Pass condition: no doOnNext log dump

[ ] CI-003 HIGH — Field naming mismatch
    Check: country.setName(r.getName()) — does the field name match the actual data stored?
    Pass condition: every setter uses a field name matching the real meaning of the data

[ ] CI-004 HIGH — Silent parse failure
    Check: is there a try/catch that swallows the exception silently?
    Pass condition: catch block must either (1) set a clear fallback OR (2) propagate error

[ ] CI-005/CI-014 HIGH — Missing null guard before stream
    Check: is dto.getXxx() null-checked before .stream()?
    Pass condition: if (dto.getXxx() == null) return List.of(); at top of method

[ ] CI-008 LOW — Dev settings in production
    Check: is spring.thymeleaf.cache=false being added to application.properties?
    Pass condition: no dev settings added to main properties

[ ] CI-013 MEDIUM — Nullable fields not guarded in template
    Check: are all paid-tier fields (continent, currency, population) using ternary?
    Pass condition: th:text="${x != null ? x : 'N/A'}" for all nullable fields
```

### 4.2 Checklist Level 1 — Patterns Compliance

Cross-check against all 4 pattern files:

```
[ ] webflux-mono-pattern.md
    Check: is the chain in correct order webClient.get() → .uri() → .retrieve() → .bodyToMono() → .map() → .doOnError()?
    Pass condition: no step omitted, no .block() inside service

[ ] dto-wrapper-pattern.md
    Check: does the DTO class have @JsonProperty("response") on the List field?
    Check: does every @JsonProperty value EXACTLY match the JSON key from API docs?
    Pass condition: no wrong @JsonProperty, no annotation missing on any field

[ ] service-impl-pattern.md
    Check: does the class have @Service @RequiredArgsConstructor @Slf4j?
    Check: no @Autowired field injection?
    Pass condition: all annotations in the correct position

[ ] controller-view-pattern.md
    Check: does the controller return Mono<String> (view name)?
    Check: does doOnError set model.addAttribute("error", ...)?
    Check: does model.addAttribute() exist for filter params to re-populate the form?
    Pass condition: all error paths have the error attribute
```

### 4.3 Checklist Level 2 — dev-checklist.md Section A

Must pass all 7 criteria before submitting `dev-output.md`:

```
[ ] DQ-01: Reactive chain FlightServiceImpl documented step-by-step
[ ] DQ-02: AirlineServiceImpl debug log issue documented
[ ] DQ-03: AirportServiceImpl in-memory filter + NPE risk documented
[ ] DQ-04: Data Transformation Matrix — Flight (all 8 fields)
[ ] DQ-05: Data Transformation Matrix — Airport + Airline (all fields)
[ ] DQ-06: Configuration Analysis — 10MB buffer, 30s timeout, API key flag
[ ] DQ-07: Issues Registry — ≥8 issues, each with CI-XXX ID + Severity + Location + Description + Recommendation
```

### 4.4 Checklist Level 3 — Code Correctness (Implementer mode)

When Dev Agent is in **Implementer mode** (writing actual code):

```
[ ] Every new file has the correct package declaration?
[ ] Import statements are complete (no wildcard * imports)?
[ ] All interface methods are implemented in the Impl class?
[ ] Service bean is injected via constructor (@RequiredArgsConstructor + final field)?
[ ] Template file has xmlns:th="http://www.thymeleaf.org"?
[ ] NavBar in ALL existing templates has been updated?
[ ] Model attribute name in controller matches ${xxx} in template?
[ ] All @GetMapping paths match the Feature Matrix in ba-output.md?
```

### 4.5 Output Format Verification

Before submitting, verify each code block in `dev-output.md` has:

```
[ ] File Path: src/main/java/com/airline/...
[ ] Language: Java 21 (or Thymeleaf + HTML5)
[ ] Pattern: [pattern name from .claude/patterns/]
[ ] Implementation Logic: ≥3 bullet points explaining design decisions
[ ] Known Risks: list every CI-XXX applicable to this code
```

### 4.6 Final Gate — Score Summary

```
Level 0: Mistakes.md Cross-check   — [X]/7 items PASS
Level 1: Patterns Compliance       — [X]/4 patterns PASS
Level 2: dev-checklist Section A   — [X]/7 DQ criteria PASS
Level 3: Code Correctness          — [X]/8 checks PASS (Implementer mode only)
Level 4: Output Format             — [X]/5 checks PASS

SUBMIT CONDITION:
  Level 0: ALL pass (0 repeated mistakes)
  Level 1: ALL pass (0 pattern violations)
  Level 2: ALL 7 pass (dev-checklist Section A)
  Level 3: ALL pass (if code was written)
  Level 4: ALL pass (output format complete)

BLOCK CONDITION: Any Level 0 or Level 2 failure → REVISE before submitting
```

---

## QUICK REFERENCE

### Files to create for 1 new feature (Countries example)

```
src/main/java/com/airline/
├── model/
│   ├── Country.java                          ← POJO domain model
│   └── dto/
│       └── CountryDto.java                   ← AirLabs response wrapper
├── service/
│   ├── CountryService.java                   ← interface
│   └── impl/
│       └── CountryServiceImpl.java           ← @Service implementation
└── controller/
    └── CountryController.java                ← @Controller

src/main/resources/templates/
└── countries.html                            ← Thymeleaf template

PLUS: update NavBar in index.html, airlines.html, airports.html, flights.html
```

### File creation order

```
1. CountryDto.java         ← DTO first (foundation)
2. Country.java            ← Model after DTO (derived from DTO)
3. CountryService.java     ← Interface (contract)
4. CountryServiceImpl.java ← Implementation (uses DTO + Model)
5. CountryController.java  ← Controller (uses Service)
6. countries.html          ← Template (uses Model fields)
7. NavBar updates          ← Last (cross-cutting)
```

### Quick reference — Known issues to avoid

| From mistakes.md | File affected | Prevention |
|----------------|--------------|-----------|
| CI-001 | application.properties | No `:fallback` after `${AIRLABS_API_KEY}` |
| CI-002 | *ServiceImpl.java | No `log.info(raw response)` |
| CI-003 | *ServiceImpl.java | Field name = field meaning |
| CI-004 | *ServiceImpl.java | No catch+null swallowing |
| CI-005 | *ServiceImpl.java | `.filter(a -> a.getX() != null)` before contains |
| CI-013 | *.html | `${x != null ? x : 'N/A'}` for paid fields |
| CI-014 | *ServiceImpl.java | `if (dto.getX() == null) return List.of()` |
