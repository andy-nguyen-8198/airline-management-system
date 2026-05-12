# SA OUTPUT — Airline Management System

**Status**: APPROVED ✅
**Agent**: SA Agent | **Date**: 2026-05-07 (Rev 3 — Timezones Feature Added)
**Quality Gate**: Rev 3 — 14/14 PASS ✅ APPROVED 2026-05-07
**Prerequisite**: BA Output APPROVED ✅

---

## 1. System Context

```mermaid
C4Context
    title Airline Management System — System Context

    Person(traveler, "Traveler / Travel Agent", "End user browsing flights, airlines, airports, and countries")

    System_Boundary(ams_boundary, "Airline Management System") {
        System(ams, "AMS Spring Boot App", "Spring Boot 3.2. Serves Thymeleaf HTML for airline, airport, flight, and country lookup. No database.")
    }

    System_Ext(airlabs, "AirLabs Aviation API", "External REST API. Provides real-time flight, airline, airport, and country data via HTTPS. Requires API key.")

    Rel(traveler, ams, "Uses via browser", "HTTP/HTML GET")
    Rel(ams, airlabs, "Fetches reference & live data", "HTTPS/JSON, ?api_key= query param")
```

---

## 2. Component Architecture (3-Layer)

```mermaid
graph TB
    Browser["🌐 Browser\n(Traveler / Travel Agent)"]

    subgraph "Spring Boot Application (port 8080)"
        subgraph "Presentation Layer"
            AC["AirlineController\nGET /\nGET /airlines"]
            APC["AirportController\nGET /airports"]
            FC["FlightController\nGET /flights\nGET /flights/search"]
            CC["CountryController ★NEW\nGET /countries"]
            TV["Thymeleaf Templates\nindex / airlines / airports\nflights / countries ★NEW"]
        end

        subgraph "Service Layer"
            AS["AirlineService (I)"]
            ASI["AirlineServiceImpl"]
            APS["AirportService (I)"]
            APSI["AirportServiceImpl"]
            FS["FlightService (I)"]
            FSI["FlightServiceImpl"]
            CS["CountryService (I) ★NEW"]
            CSI["CountryServiceImpl ★NEW"]
        end

        subgraph "Infrastructure Layer"
            WCC["WebClientConfig\nbaseUrl: airlabs.co/api\n10MB buffer · 30s timeout"]
            WC["WebClient Bean\n(Reactor Netty)"]
        end

        subgraph "Domain Layer"
            M1["Airline\nname · iata · icao"]
            M2["Airport\nname · iata · icao\ncountry · lat · lng"]
            M3["Flight\nflightNumber · airlineName\ndep/arr · status · times"]
            M4["Country ★NEW\nname · code · code3\ncontinent · currency · population"]
            D1["AirlineDto\n{response:[AirlineResponse]}"]
            D2["AirportDto\n{response:[AirportResponse]}"]
            D3["FlightDto\n{response:[FlightResponse]}"]
            D4["CountryDto ★NEW\n{response:[CountryResponse]}"]
        end
    end

    subgraph "External System"
        AL["AirLabs API\nhttps://airlabs.co/api/v9"]
    end

    Browser -->|HTTP GET| AC
    Browser -->|HTTP GET| APC
    Browser -->|HTTP GET| FC
    Browser -->|HTTP GET| CC
    AC --> TV
    APC --> TV
    FC --> TV
    CC --> TV
    TV -->|HTML| Browser

    AC --> AS --> ASI --> WC
    APC --> APS --> APSI --> WC
    FC --> FS --> FSI --> WC
    CC --> CS --> CSI --> WC

    WC --> WCC
    WC -->|HTTPS| AL

    ASI --> D1 --> M1
    APSI --> D2 --> M2
    FSI --> D3 --> M3
    CSI --> D4 --> M4
```

> **Pattern reference**: All service impls follow `webflux-mono-pattern.md` — see `.claude/patterns/webflux-mono-pattern.md`

> **Note**: Controllers return `Mono<String>` (ViewName) except `GET /flights` and `GET /` which return plain `String`. This mixes reactive and blocking paradigms — see AG-005.

---

## 3. Data Flow Diagrams

### Flow 1: Browse All Airlines

```
Browser
  │ GET /airlines
  ▼
AirlineController.showAirlinesPage(Model)
  │ Mono<String> — reactive controller
  ▼
AirlineServiceImpl.getAllAirlines()
  │ WebClient GET https://airlabs.co/api/v9/airlines?api_key=KEY
  ▼
AirLabs API
  │ { "response": [ {name, iata_code, icao_code}, ... ] }
  ▼
AirlineServiceImpl
  │ bodyToMono(AirlineDto.class)     ← dto-wrapper-pattern: {"response":[...]}
  │ .doOnNext(log JSON)              ← ⚠️ debug log in production
  │ .map(dto → List<Airline>)
  ▼
AirlineController
  │ model.addAttribute("airlines", airlines)
  │ .thenReturn("airlines")
  ▼
Thymeleaf: airlines.html
  │ th:each="airline : ${airlines}"
  ▼
Browser (HTML)

ERROR PATH: doOnError logs, model gets "error" attribute, template shows alert banner
```

### Flow 2: Search Airports by Name

```
Browser
  │ GET /airports?name=hanoi
  ▼
AirportController.showAirportsPage(name="hanoi", country=null, Model)
  │ name != null → calls getAirportsByName("hanoi")
  ▼
AirportServiceImpl.getAirportsByName("hanoi")
  │ calls getAllAirports() first (fetches ALL ~6000+ airports)
  ▼
AirportServiceImpl.getAllAirports()
  │ WebClient GET https://airlabs.co/api/v9/airports?api_key=KEY
  ▼
AirLabs API
  │ { "response": [ {name, iata_code, icao_code, country_code, lat, lng}, ... ] }
  ▼
AirportServiceImpl
  │ bodyToMono(AirportDto.class)
  │ .map(dto → List<Airport>)        full list in memory
  │ .filter(a → a.name.toLowerCase().contains("hanoi"))
  │ Return filtered List<Airport>    ← ⚠️ in-memory filter of 6000+ records
  ▼
AirportController
  │ model.addAttribute("airports", ...)
  │ model.addAttribute("filterType", "name")
  │ model.addAttribute("filterValue", "hanoi")
  ▼
Thymeleaf: airports.html
  ▼
Browser (HTML)

ERROR PATH: doOnError logs, model gets "error" attribute
```

### Flow 3: Search Flights by Departure

```
Browser
  │ GET /flights/search?departureIata=SGN
  ▼
FlightController.searchFlights(departureIata="SGN", Model)
  │ Mono<String> — returns reactive view name
  ▼
FlightServiceImpl.getFlightsByDeparture("SGN")
  │ WebClient GET https://airlabs.co/api/v9/flights?api_key=KEY&dep_iata=SGN
  ▼
AirLabs API
  │ { "response": [ {flight_number, airline_iata, dep_iata, arr_iata, status, dep_time, arr_time}, ... ] }
  ▼
FlightServiceImpl
  │ bodyToMono(FlightDto.class)
  │ .map(dto → List<Flight>)
  │   Per FlightResponse:
  │     airlineName = airlineIata  (not full name — see issue in dev-output)
  │     depTime: parse "yyyy-MM-dd HH:mm" → LocalDateTime; null on failure
  │     arrTime: same pattern; null on failure
  ▼
FlightController
  │ model.addAttribute("flights", ...)
  │ model.addAttribute("departureIata", ...)
  │ .thenReturn("flights")
  ▼
Thymeleaf: flights.html
  ▼
Browser (HTML)

ERROR PATH: doOnError logs, model gets "error" attribute
```

### Flow 4 ★NEW: Browse / Filter Countries

```
Browser
  │ GET /countries                        (all countries)
  │ GET /countries?continent=AS           (filter by continent)
  │ GET /countries?code=VN                (lookup by ISO-2)
  │ GET /countries?code=VNM               (lookup by ISO-3, 3 chars)
  ▼
CountryController.showCountriesPage(continent?, code?, Model)
  │ Determines filter type from params:
  │   code != null, len==2 → getCountryByCode(code, "code")
  │   code != null, len==3 → getCountryByCode(code, "code3")
  │   continent != null    → getCountriesByContinent(continent)
  │   none                 → getAllCountries()
  ▼
CountryServiceImpl.[method]()
  │ WebClient GET https://airlabs.co/api/v9/countries
  │   + ?api_key=KEY
  │   + ?continent=AS       (if continent filter)
  │   + ?code=VN            (if ISO-2 lookup)
  │   + ?code3=VNM          (if ISO-3 lookup)
  ▼
AirLabs API
  │ { "response": [ {code, code3, name, continent, currency, population}, ... ] }
  ▼
CountryServiceImpl
  │ bodyToMono(CountryDto.class)     ← dto-wrapper-pattern
  │ .map(dto → List<Country>)
  │ .map(list → sorted by name)      ← BR-009: alphabetical order
  ▼
CountryController
  │ model.addAttribute("countries", countries)
  │ model.addAttribute("selectedContinent", continent)
  │ model.addAttribute("searchCode", code)
  │ .thenReturn("countries")
  ▼
Thymeleaf: countries.html
  │ th:each="country : ${countries}"
  ▼
Browser (HTML)

KEY DIFFERENCE vs Airports:
  Countries filtering is SERVER-SIDE (via AirLabs API params)
  Airports filtering is CLIENT-SIDE (fetch all → filter in-memory)
  → Countries pattern is architecturally superior

ERROR PATH: doOnError logs, model gets "error" attribute, template shows alert banner
```

---

## 4. API Contracts

### 4.1 GET /

**Description**: Home page — navigation hub
**Template**: `index.html`
**Query Params**: None
**Model**: None
**Error**: HTTP 500 if Thymeleaf template error (unlikely)

---

### 4.2 GET /airlines

**Description**: Display full airline directory
**Template**: `airlines.html`
**Query Params**: None
**Model Attributes**:

```
airlines : List<Airline>   [name, iata, icao]
error    : String          (present only on AirLabs API failure)
```

**Error Behavior**: AirLabs timeout/error → `doOnError` logs → model gets `error` attribute → template shows `<div th:if="${error}">` alert

---

### 4.3 GET /airports

**Description**: Airport directory with optional in-memory filtering
**Template**: `airports.html`
**Query Params**:
| Param | Type | Required | Description |
|-------|------|---------|-------------|
| `name` | String | No | Substring match on airport name (case-insensitive) |
| `country` | String | No | Substring match on country code (case-insensitive) |

**Precedence**: `name` takes priority if both params present (country ignored)
**Model Attributes**:

```
airports     : List<Airport>   [name, iata, icao, country, lat, lng]
filterType   : String          ("name" | "country" | null)
filterValue  : String          (the filter value, or null)
error        : String          (present only on AirLabs API failure)
```

**Error Behavior**: Same as airlines — `doOnError` → error attribute → alert banner

---

### 4.4 GET /flights

**Description**: Show empty flight search form
**Template**: `flights.html`
**Query Params**: None
**Model**: Empty — no data fetch
**Error**: None possible (no external call)

---

### 4.5 GET /flights/search

**Description**: Search live flights by departure airport
**Template**: `flights.html`
**Query Params**:
| Param | Type | Required | Description |
|-------|------|---------|-------------|
| `departureIata` | String | Yes | IATA code of departure airport (e.g., "SGN") |

**Model Attributes**:

```
flights        : List<Flight>
  - flightNumber   : String
  - airlineName    : String  ← actually airlineIata (bug: see dev-output)
  - departureAirport: String
  - arrivalAirport  : String
  - status         : String
  - departureTime  : LocalDateTime (nullable — null if parse fails)
  - arrivalTime    : LocalDateTime (nullable — null if parse fails)
departureIata  : String   (echo back for form re-population)
error          : String   (present only on failure)
```

**Error Behavior**: AirLabs error → `doOnError` → error attribute → alert banner

---

### 4.6 GET /countries ★NEW

**Description**: Country directory with optional server-side filtering
**Template**: `countries.html`
**Query Params**:
| Param | Type | Required | Description |
|-------|------|---------|-------------|
| `continent` | String | No | Filter by continent code: AF / AN / AS / EU / NA / OC / SA |
| `code` | String | No | ISO-2 code (2 chars) or ISO-3 code (3 chars) — auto-detected by length |

**Filter Logic**:

- Neither param → `GET /v9/countries?api_key=KEY` (all countries)
- `continent=AS` → `GET /v9/countries?api_key=KEY&continent=AS`
- `code=VN` (len=2) → `GET /v9/countries?api_key=KEY&code=VN`
- `code=VNM` (len=3) → `GET /v9/countries?api_key=KEY&code3=VNM`
- Both present → `continent` takes precedence, `code` passed alongside if both provided

**Model Attributes**:

```
countries          : List<Country>
  - name           : String          (English country name)
  - code           : String          (ISO-2, e.g., "VN")
  - code3          : String          (ISO-3, e.g., "VNM")
  - continent      : String          (AF/AN/AS/EU/NA/OC/SA; null if free plan)
  - currency       : String          (e.g., "VND"; null if free plan)
  - population     : Long            (null if free plan)
selectedContinent  : String          (for form re-population)
searchCode         : String          (for form re-population)
error              : String          (present only on AirLabs API failure)
```

**Error Behavior**: AirLabs error → `doOnError` → error attribute → alert banner

---

## 5. AirLabs Integration Specification

**Base URL**: `https://airlabs.co/api`
**WebClient config base**: `https://airlabs.co/api` (set in `WebClientConfig.java:29`)
**Auth Mechanism**: Query parameter `?api_key={key}` appended to every request

**Response Envelope** (dto-wrapper-pattern):

```json
{
  "response": [ { ...item... }, { ...item... } ]
}
```

All AirLabs endpoints wrap data in a `"response"` array. Java mapping:

```java
public class XxxDto {
    @JsonProperty("response")
    private List<XxxResponse> items;   // ← @JsonProperty("response") is mandatory
}
```

> **Pattern reference**: `.claude/patterns/dto-wrapper-pattern.md`

**Endpoints Used**:

| Endpoint                    | Feature               | Server/Client Filter                 | Notes          |
| --------------------------- | --------------------- | ------------------------------------ | -------------- |
| `GET /v9/airlines`          | Browse Airlines       | None — fetch all                     | ~1000+ records |
| `GET /v9/airports`          | Airport Search        | Client-side (in-memory)              | ~6000+ records |
| `GET /v9/flights?dep_iata=` | Flight Search         | Server-side by `dep_iata`            | Real-time data |
| `GET /v9/countries`         | Country Browse/Filter | Server-side (continent, code, code3) | ~250 records   |

**Infrastructure Settings** (`WebClientConfig.java`):

- `maxInMemorySize(10MB)`: Required because airports list response exceeds default 256KB buffer
- `responseTimeout(30s)`: Guard against AirLabs slow responses; prevents thread hold
- `baseUrl("https://airlabs.co/api")`: Shared across all service impls via injected `WebClient` bean

---

## 6. Domain Model

```mermaid
classDiagram
    class Country {
        +String name
        +String code
        +String code3
        +String continent
        +String currency
        +Long population
    }

    class CountryDto {
        +List~CountryResponse~ response
    }

    class CountryResponse {
        +String name
        +String code
        +String code3
        +String continent
        +String currency
        +Long population
    }

    class Flight {
        +String flightNumber
        +String airlineName
        +String departureAirport
        +String arrivalAirport
        +String status
        +LocalDateTime departureTime
        +LocalDateTime arrivalTime
    }

    class Airline {
        +String name
        +String iata
        +String icao
    }

    class Airport {
        +String name
        +String iata
        +String icao
        +String country
        +Double lat
        +Double lng
    }

    class FlightDto {
        +List~FlightResponse~ response
    }

    class AirlineDto {
        +List~AirlineResponse~ response
    }

    class AirportDto {
        +List~AirportResponse~ response
    }

    CountryDto --> CountryResponse : contains
    CountryResponse ..> Country : maps to

    FlightDto ..> Flight : maps to
    AirlineDto ..> Airline : maps to
    AirportDto ..> Airport : maps to

    note for Country "★NEW\nNo database — POJO only\npopulation/continent/currency\nmay be null on free plan"
    note for Flight "airlineName stores airlineIata\n(known issue — see dev-output)"
    note for Airport "country field = country_code\nfrom AirLabs (2-letter code)"
```

> **No JPA, no JDBC, no SQL** — all domain objects are plain POJOs populated fresh from AirLabs on each request. Stateless architecture by design.

---

## 7. Deployment Architecture

```
┌──────────────────────────────────────────────────────────────┐
│  Docker Compose                                               │
│                                                              │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  Service: airline-app                                  │  │
│  │  Image: built from ./Dockerfile (multi-stage)          │  │
│  │  Port: 8080 (container) → 8080 (host)                  │  │
│  │  Restart: unless-stopped                               │  │
│  │  ENV: AIRLABS_API_KEY=<inject from secret>             │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘

Dockerfile Stages:
  Stage 1 — Build (eclipse-temurin:21-jdk-alpine)
    COPY pom.xml + mvnw + .mvn
    RUN ./mvnw dependency:go-offline
    COPY src/
    RUN ./mvnw clean package -DskipTests
    → target/airline-management-system-1.0.0.jar

  Stage 2 — Runtime (eclipse-temurin:21-jre-alpine)
    RUN addgroup/adduser spring (non-root)
    COPY --from=builder app.jar /app/app.jar
    USER spring
    EXPOSE 8080
    CMD java -jar app.jar --server.port=${PORT:-8080}

  Security note: non-root user 'spring' — good practice ✅
```

**Runtime Configuration**:
| Property | Value | Notes |
|---------|-------|-------|
| `server.port` | `8080` | Overridable via `PORT` env var |
| `server.address` | `0.0.0.0` | Required for Docker container exposure |
| `airlabs.api.key` | `${AIRLABS_API_KEY:ecbd4e2e-...}` | ⚠️ CRITICAL: hardcoded fallback key in source |
| `spring.thymeleaf.cache` | `false` | ⚠️ Dev-only setting — hot reload; disable in prod |
| `logging.level.com.airline` | `INFO` | Standard |
| `logging.level.org.springframework.web` | `DEBUG` | ⚠️ Too verbose for production |

**vercel.json**: `{"version":2}` — minimal config; implies Vercel serverless deployment also targeted. PORT env var in CMD supports this.

---

## 8. Architecture Gaps & Recommendations

| Gap ID | Area                | Current State                                                                   | Risk     | Recommendation                                                                   |
| ------ | ------------------- | ------------------------------------------------------------------------------- | -------- | -------------------------------------------------------------------------------- |
| AG-001 | Security            | No auth/authorization — all endpoints public                                    | HIGH     | Add Spring Security with at minimum rate limiting per IP                         |
| AG-002 | API Key             | Hardcoded fallback key `ecbd4e2e-...` in `application.properties`               | CRITICAL | Remove fallback; throw startup error if `AIRLABS_API_KEY` not set                |
| AG-003 | Caching             | No caching — every page load hits AirLabs                                       | HIGH     | Add Caffeine in-memory cache (5-min TTL) for airlines, airports, countries       |
| AG-004 | Error Handling      | Silent `doOnError` log only — no user-friendly fallback                         | HIGH     | Add `onErrorResume()` + `@ControllerAdvice` for structured error pages           |
| AG-005 | Reactive Mix        | `Mono<String>` controllers + `.block()` call detected — MVC+WebFlux mix         | MEDIUM   | Go fully reactive OR switch to synchronous `RestClient` (Spring 6.1)             |
| AG-006 | Airport Performance | In-memory filter fetches all ~6000 airports then discards most                  | MEDIUM   | Use AirLabs server-side country filter param (`?country_code=VN`) if available   |
| AG-007 | Countries Free Plan | `population`, `continent`, `currency` may be empty on free API plan             | MEDIUM   | Test with actual key; add null-safe display (`N/A` fallback) in template         |
| AG-008 | Config              | `thymeleaf.cache=false` and `logging.level...=DEBUG` in prod config             | LOW      | Add Spring profiles (`dev`/`prod`); enable cache and INFO level in prod          |
| AG-009 | Testing             | Only `FlightServiceImpl` has tests; Airline, Airport, Country services untested | HIGH     | Add `CountryServiceImplTest` following `FlightServiceTest` MockWebServer pattern |

---

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SA AGENT — QUALITY GATE REPORT (Rev 2 — 14 Criteria)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date : 2026-04-29
Feature : Countries (Flow 4, API Contract 4.6, Domain + Architecture) added

### SECTION A — COMPLETENESS (All 7 must pass)

| ID    | Criterion                  | Result  | Comment                                                                         |
| ----- | -------------------------- | ------- | ------------------------------------------------------------------------------- |
| SQ-01 | System Context Diagram     | ✅ PASS | Mermaid C4Context — user, AMS boundary, AirLabs external                        |
| SQ-02 | 3-Layer Architecture       | ✅ PASS | Presentation / Service / Infrastructure + Domain labeled                        |
| SQ-03 | Full API Contract Coverage | ✅ PASS | 6 endpoints: GET /, /airlines, /airports, /flights, /flights/search, /countries |
| SQ-04 | ≥3 Data Flow Diagrams      | ✅ PASS | 4 DFDs: Airlines, Airports, Flights, Countries                                  |
| SQ-05 | Deployment Architecture    | ✅ PASS | Docker stages, port, env vars, non-root user, restart policy                    |
| SQ-06 | AirLabs Integration Spec   | ✅ PASS | Base URL, auth, 4 endpoints, response envelope documented                       |
| SQ-07 | Architecture Gaps ≥6       | ✅ PASS | 9 gaps with Risk + Recommendation                                               |

**Section A: 7/7**

### SECTION B — QUALITY (≥5/7 must pass)

| ID    | Criterion                            | Result  | Comment                                                                |
| ----- | ------------------------------------ | ------- | ---------------------------------------------------------------------- |
| SQ-08 | webflux-mono-pattern documented      | ✅ PASS | Referenced in Section 2; reactive chain shown in all 4 DFDs            |
| SQ-09 | dto-wrapper-pattern documented       | ✅ PASS | Section 5 AirLabs spec; Java annotation shown; pattern file referenced |
| SQ-10 | Blocking bridge anti-pattern noted   | ✅ PASS | Section 2 note + AG-005 gap                                            |
| SQ-11 | Security gap explicitly stated       | ✅ PASS | AG-001: "No auth/authorization — all endpoints public"                 |
| SQ-12 | No-DB statement                      | ✅ PASS | Section 6 domain model note: "No JPA, no JDBC, no SQL"                 |
| SQ-13 | Mermaid diagrams syntactically valid | ✅ PASS | C4Context + graph TB + classDiagram all standard Mermaid               |
| SQ-14 | Error behavior for each endpoint     | ✅ PASS | All 6 API contracts include ERROR PATH / Error Behavior section        |

**Section B: 7/7**

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Total : 14/14 PASS ✅

FAILED criteria : none
WARN criteria : none

Patterns referenced:
✅ webflux-mono-pattern.md (Section 2, all DFDs)
✅ dto-wrapper-pattern.md (Section 5)

Project-specific flags:
✅ MVC+WebFlux combination documented (Section 2 note, AG-005)
✅ 10MB buffer rationale documented (Section 5)
✅ 30s timeout rationale documented (Section 5)
✅ Hardcoded API key flagged as CRITICAL gap (AG-002)
✅ Countries paid-tier field null-risk documented (AG-007)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
✅ APPROVED — 2026-04-29
→ Continuing pipeline → Dev Agent (Countries implementation)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

---

## [TIMEZONES FEATURE — Added: 2026-05-07]

### Component Architecture Update (Added: 2026-05-07)

New components added to all 3 layers:

```mermaid
graph TB
    subgraph "Presentation Layer ★NEW"
        TC["TimezoneController ★NEW\nGET /timezones"]
        TV["timezones.html ★NEW"]
    end

    subgraph "Service Layer ★NEW"
        TS["TimezoneService (I) ★NEW"]
        TSI["TimezoneServiceImpl ★NEW\ngetAllTimezones()\ngetTimezonesByCountry(code)"]
    end

    subgraph "Domain Layer ★NEW"
        M5["Timezone ★NEW\nname · countryCode\ngmt (Integer) · dst (Integer)"]
        D5["TimezoneDto ★NEW\n{response:[TimezoneResponse]}\nTimezoneResponse:\n  timezone · country_code\n  gmt (Integer) · dst (Integer)"]
    end

    subgraph "Infrastructure (shared)"
        WC["WebClient Bean (existing)\nhttps://airlabs.co/api"]
    end

    TC --> TV
    TC --> TS --> TSI --> WC
    TSI --> D5 --> M5
```

> **Filter note**: `TimezoneServiceImpl` has NO server-side filter. AirLabs `/v9/timezones` provides no filter query params. Country code filtering is always done **client-side (in-memory)** after fetching the full dataset. See AG-010.

---

### DFD Flow 5 ★NEW: Browse / Filter Timezones (Added: 2026-05-07)

```
Browser
  │ GET /timezones                     (all timezones)
  │ GET /timezones?country=US          (filter by country code — CLIENT-SIDE)
  ▼
TimezoneController.showTimezonesPage(country?, Model)
  │ ALWAYS calls getAllTimezones() — no server-side filter available
  │ country param only used for post-fetch in-memory filter
  ▼
TimezoneServiceImpl.getAllTimezones()
  │ WebClient GET https://airlabs.co/api/v9/timezones?api_key=KEY
  ▼
AirLabs API
  │ { "response": [ {timezone, country_code, gmt, dst}, ... ] }
  │                 ↑ String      ↑ String     ↑ Int  ↑ Int
  │   ⚠️ Envelope format assumed same as other endpoints — verify on first run
  ▼
TimezoneServiceImpl
  │ bodyToMono(TimezoneDto.class)            ← dto-wrapper-pattern
  │ .map(dto → List<Timezone>)
  │   null guard: dto.getItems() == null → return List.of()
  │   gmt/dst: Integer (can be negative — e.g., -8 for PST)
  │   if country != null:
  │     .filter(tz → tz.countryCode.equalsIgnoreCase(country))  ← CLIENT-SIDE
  │   .sorted by gmt ASC, then by name ASC
  ▼
TimezoneController
  │ model.addAttribute("timezones", timezones)
  │ model.addAttribute("searchCountry", country)
  │ .thenReturn("timezones")
  ▼
Thymeleaf: timezones.html
  │ th:each="tz : ${timezones}"
  │ UTC offset displayed as: "UTC+" / "UTC-" + |gmt| (BR-019)
  │ DST column: if gmt == dst → "No DST" else formatted DST offset (BR-015)
  ▼
Browser (HTML)

KEY DIFFERENCE vs Countries:
  Countries filtering is SERVER-SIDE (via AirLabs API params)   ← preferred
  Timezones filtering is CLIENT-SIDE (no AirLabs filter param)  ← see AG-010

ERROR PATH: doOnError logs, model gets "error" attribute, template shows alert banner
```

---

### API Contract 4.7 ★NEW: GET /timezones (Added: 2026-05-07)

**Description**: Timezone directory with optional client-side country code filter
**Template**: `timezones.html`
**Query Params**:
| Param | Type | Required | Description |
|-------|------|---------|-------------|
| `country` | String | No | ISO-2 country code (e.g., "US") — filtered client-side after full fetch |

**Filter Logic**:

- No param → fetch all timezones from `/v9/timezones`, return full list sorted by gmt then name
- `country=US` → fetch all, filter in-memory where `country_code.equalsIgnoreCase("US")`, return sorted subset
- ⚠️ Unlike Countries: the `country` param is NOT forwarded to AirLabs (no server-side support)

**Model Attributes**:

```
timezones      : List<Timezone>
  - name         : String   (IANA timezone name, e.g., "America/New_York")
  - countryCode  : String   (ISO-2 country code, e.g., "US")
  - gmt          : Integer  (UTC offset in hours, can be negative — e.g., -5 for EST)
  - dst          : Integer  (DST offset in hours — equals gmt when no DST applied)
searchCountry  : String    (echo back for form re-population)
error          : String    (present only on AirLabs API failure)
```

**Display Rules**:

- `gmt` and `dst` rendered as "UTC+N" or "UTC-N" where N = absolute value
- When `gmt == dst`: DST column shows "No DST" (BR-015)
- Sorted: gmt ascending, then name ascending (BR-017)

**Error Behavior**: AirLabs timeout/error → `doOnError` logs → model gets `error` attribute → `<div th:if="${error}">` alert banner

---

### AirLabs Integration Update (Added: 2026-05-07)

Additional endpoint added to Section 5 table:

| Endpoint            | Feature                | Server/Client Filter                  | Notes                               |
| ------------------- | ---------------------- | ------------------------------------- | ----------------------------------- |
| `GET /v9/timezones` | Timezone Browse/Filter | ⚠️ Client-side only (no filter param) | ~400+ records; all fields free plan |

**Timezones Response Fields**:

```json
{
  "response": [
    {
      "timezone": "America/New_York",
      "country_code": "US",
      "gmt": -5,
      "dst": -4
    }
  ]
}
```

> ⚠️ **Verification required**: The `{"response":[...]}` envelope is assumed consistent with other AirLabs endpoints. Confirm on first integration test. If envelope differs, `TimezoneDto` mapping must be adjusted.

**DTO Mapping**:

```java
public class TimezoneDto {
    @JsonProperty("response")
    private List<TimezoneResponse> items;   // ← mandatory @JsonProperty

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class TimezoneResponse {
        @JsonProperty("timezone")     private String  timezone;
        @JsonProperty("country_code") private String  countryCode;
        @JsonProperty("gmt")          private Integer gmt;   // Integer, not int — nullable
        @JsonProperty("dst")          private Integer dst;   // Integer, not int — nullable
    }
}
```

> Use `Integer` (not `int`) for `gmt`/`dst` — avoids NPE if AirLabs returns null for these fields.

---

### Domain Model Update (Added: 2026-05-07)

New classes added to Section 6 domain model:

```mermaid
classDiagram
    class Timezone {
        +String name
        +String countryCode
        +Integer gmt
        +Integer dst
    }
    class TimezoneDto {
        +List~TimezoneResponse~ response
    }
    class TimezoneResponse {
        +String timezone
        +String countryCode
        +Integer gmt
        +Integer dst
    }
    TimezoneDto --> TimezoneResponse : contains
    TimezoneResponse ..> Timezone : maps to

    note for Timezone "★NEW\ngmt/dst are Integer (nullable)\ngmt==dst means No DST\nAll fields available on Free plan"
    note for TimezoneDto "★NEW\nSame dto-wrapper-pattern\nas AirlineDto/CountryDto"
```

---

### Architecture Gaps Update (Added: 2026-05-07)

New gaps added to Section 8 gap table:

| Gap ID | Area                      | Current State                                                                                                               | Risk   | Recommendation                                                                                           |
| ------ | ------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ------ | -------------------------------------------------------------------------------------------------------- |
| AG-010 | Timezone Performance      | No server-side country filter — full ~400+ record dataset fetched and filtered in-memory for every country-filtered request | MEDIUM | Accept for v1 (dataset smaller than airports); consider caching full dataset with short TTL (e.g., 1h)   |
| AG-011 | Null Safety               | `gmt` and `dst` are Integer — AirLabs could theoretically return null; unhandled NPE in sort/display comparator             | MEDIUM | Null-check before comparator: treat null gmt as 0; display "N/A" for null offsets                        |
| AG-012 | API Contract Verification | `{"response":[...]}` envelope for `/v9/timezones` is assumed — not yet confirmed from live API call                         | HIGH   | Confirm envelope on first integration test; if response is a raw array, adjust `TimezoneDto` accordingly |

---

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SA AGENT — QUALITY GATE REPORT (Rev 3 — Timezones NEW_FEATURE)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date : 2026-05-07
Mode : NEW_FEATURE
Scope : Timezones Directory (F-009, F-010)

### SECTION A — COMPLETENESS (All 7 must pass)

| ID    | Criterion                     | Result  | Comment                                                                   |
| ----- | ----------------------------- | ------- | ------------------------------------------------------------------------- |
| SQ-01 | System Context Diagram        | ✅ PASS | Inherited from Rev 2 — AirLabs external system unchanged                  |
| SQ-02 | 3-Layer Architecture          | ✅ PASS | Component update diagram shows TC/TS/TSI/Domain/DTO across all 3 layers   |
| SQ-03 | API Contract for new endpoint | ✅ PASS | Contract 4.7 GET /timezones — params, model, filter logic, error behavior |
| SQ-04 | ≥1 DFD per primary use case   | ✅ PASS | DFD Flow 5 covers Browse + Country Filter (both paths shown)              |
| SQ-05 | Deployment Architecture       | ✅ PASS | Inherited from Rev 2 — no change needed for new feature                   |
| SQ-06 | AirLabs integration spec      | ✅ PASS | /v9/timezones endpoint added; response fields + DTO mapping documented    |
| SQ-07 | Architecture Gaps             | ✅ PASS | 3 new gaps (AG-010 to AG-012) — all with risk + recommendation            |

**Section A: 7/7**

### SECTION B — QUALITY (≥5/7 must pass)

| ID    | Criterion                            | Result  | Comment                                                                  |
| ----- | ------------------------------------ | ------- | ------------------------------------------------------------------------ |
| SQ-08 | webflux-mono-pattern documented      | ✅ PASS | DFD Flow 5 shows Mono chain: bodyToMono → .map → .thenReturn             |
| SQ-09 | dto-wrapper-pattern documented       | ✅ PASS | TimezoneDto mapping shown; @JsonProperty("response") mandatory note      |
| SQ-10 | Blocking bridge anti-pattern noted   | ✅ PASS | Inherited AG-005 from Rev 2; Timezones follows same Mono<String> pattern |
| SQ-11 | No-auth stated explicitly            | ✅ PASS | Inherited AG-001 from Rev 2                                              |
| SQ-12 | No-DB stated explicitly              | ✅ PASS | Inherited domain note from Rev 2; Timezone POJO is stateless             |
| SQ-13 | Mermaid diagrams syntactically valid | ✅ PASS | graph TB + classDiagram — standard Mermaid syntax                        |
| SQ-14 | Error behavior for new endpoint      | ✅ PASS | Contract 4.7 includes Error Behavior; DFD shows ERROR PATH               |

**Section B: 7/7**

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Total : 14/14 PASS ✅

FAILED criteria : none
WARN criteria : none

New items added:
Components : TimezoneController, TimezoneService, TimezoneServiceImpl, TimezoneDto, Timezone
DFDs : Flow 5 (Browse + Country Filter — both paths)
API Contracts : 4.7 GET /timezones
AirLabs Endpoints: GET /v9/timezones (+ response fields + DTO mapping)
Domain Model : Timezone + TimezoneDto + TimezoneResponse
Architecture Gaps: AG-010, AG-011, AG-012

Critical design decisions documented:
✅ Country filter is CLIENT-SIDE — AirLabs has no filter param for /v9/timezones
✅ gmt/dst use Integer (not int) — null safety documented
✅ Envelope format verification flagged as HIGH gap (AG-012)
✅ gmt==dst → "No DST" display rule documented (from BR-015)
✅ Sort order: gmt ASC then name ASC documented (from BR-017)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
✅ APPROVED — 2026-05-08
→ Continuing pipeline → Dev Agent Mission B (NEW_FEATURE: Timezones — implementation)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

---

## [CITIES FEATURE — Added: 2026-05-12]

### Component Architecture Update (Added: 2026-05-12)

New components added to all 3 layers:

```mermaid
graph TB
    subgraph "Presentation Layer ★NEW"
        CitC["CitiesController ★NEW\nGET /cities"]
        CitV["cities.html ★NEW"]
    end

    subgraph "Service Layer ★NEW"
        CitS["CityService (I) ★NEW"]
        CitSI["CityServiceImpl ★NEW\ngetAllCities()\ngetCitiesByCountry(code)\ngetCityByCode(cityCode)"]
    end

    subgraph "Domain Layer ★NEW"
        M6["City ★NEW\ncityCode · cityName\ncountryCode · timezone\npopulation (Long — nullable)"]
        D6["CityResponseDTO ★NEW\n{response:[CityResponse]}\nCityResponse:\n  city_code · city_name\n  country_code · timezone\n  population (Long)"]
    end

    subgraph "Infrastructure (extended)"
        ALC["AirLabsClient (existing)\n+ fetchAllCities() ★NEW\n+ fetchCitiesByCountry(code) ★NEW\n+ fetchCityByCode(cityCode) ★NEW"]
        WC["WebClient Bean (existing)"]
    end

    CitC --> CitV
    CitC --> CitS --> CitSI --> ALC --> WC
    CitSI --> D6 --> M6
```

> **Filter note**: `CityServiceImpl` uses **server-side** filters — `country_code` and `city_code` are passed as query params to AirLabs `/v9/cities`. This is the same pattern as Countries (AG-004 server-side preferred), NOT the client-side pattern used by Timezones (AG-010). ⚠️ See AG-013: server-side filter support must be verified on first integration test.

> **Precedence rule (BR-025)**: When both `country_code` and `city_code` are provided, `city_code` takes precedence and `country_code` is ignored. CitiesController handles this before delegating to the service.

---

### DFD Flow 6 ★NEW: Browse / Filter Cities (Added: 2026-05-12)

```
Browser
  │ GET /cities                            (all cities)
  │ GET /cities?country_code=VN            (filter by country — SERVER-SIDE assumed)
  │ GET /cities?city_code=SGN              (filter by IATA code — SERVER-SIDE assumed)
  ▼
CitiesController.showCitiesPage(country_code?, city_code?, Model)
  │ Normalize: both params trimmed + uppercased (BR-023, BR-024)
  │ Priority check (BR-025):
  │   city_code != null    → cityService.getCityByCode(city_code)
  │   country_code != null → cityService.getCitiesByCountry(country_code)
  │   both null            → cityService.getAllCities()
  ▼
CityServiceImpl.[method]()
  │ → AirLabsClient.[fetch method]
  │ WebClient GET https://airlabs.co/api/v9/cities
  │   + ?api_key=KEY
  │   + ?country_code=VN   (if country filter — forwarded server-side)
  │   + ?city_code=SGN     (if city code filter — forwarded server-side)
  ▼
AirLabs API
  │ { "response": [ {city_code, city_name, country_code, timezone, population}, ... ] }
  │                  ↑ String    ↑ String   ↑ String      ↑ String  ↑ Long (Paid/nullable)
  │   ⚠️ Envelope {"response":[...]} assumed — verify on first integration test (AG-013)
  ▼
CityServiceImpl
  │ bodyToMono(CityResponseDTO.class)         ← dto-wrapper-pattern
  │ .map(dto → List<City>)
  │   null guard: dto.getItems() == null → return List.of()
  │   population: Long (nullable — null if free plan, BR-026)
  │ .map(list → sorted by cityName ASC)       ← BR-020: alphabetical order
  ▼
CitiesController
  │ model.addAttribute("cities", cities)
  │ model.addAttribute("searchCountryCode", country_code)
  │ model.addAttribute("searchCityCode", city_code)
  │ .thenReturn("cities")
  ▼
Thymeleaf: cities.html
  │ th:each="city : ${cities}"
  │ Population: formatted with thousand separators; "N/A" when null (BR-026)
  │ Timezone: displayed as-is from AirLabs (IANA name, BR-027)
  ▼
Browser (HTML)

FILTER ARCHITECTURE COMPARISON:
  Countries: SERVER-SIDE via AirLabs (confirmed)       ← preferred pattern
  Cities:    SERVER-SIDE via AirLabs (assumed — AG-013) ← same intent
  Timezones: CLIENT-SIDE in-memory (confirmed)          ← forced by AirLabs limitation

ERROR PATH: doOnError logs, model gets "error" attribute, template shows alert banner
```

---

### API Contract 4.8 ★NEW: GET /cities (Added: 2026-05-12)

**Description**: City directory with optional server-side filtering by country code or IATA city code
**Template**: `cities.html`
**Query Params**:
| Param | Type | Required | Description |
|-------|------|---------|-------------|
| `country_code` | String | No | ISO-2 country code (e.g., "VN", "SG") — forwarded to AirLabs server-side |
| `city_code` | String | No | IATA city code (e.g., "SGN", "HAN") — forwarded to AirLabs server-side |

**Filter Logic**:

- Neither param → `GET /v9/cities?api_key=KEY` (all cities)
- `country_code=VN` only → `GET /v9/cities?api_key=KEY&country_code=VN`
- `city_code=SGN` only → `GET /v9/cities?api_key=KEY&city_code=SGN`
- Both present → `city_code` takes precedence; `country_code` is dropped (BR-025)
- Both params normalized to uppercase before use (BR-023, BR-024)

**Model Attributes**:

```
cities             : List<City>
  - cityCode       : String   (IATA city code, e.g., "SGN")
  - cityName       : String   (English city name, e.g., "Ho Chi Minh City")
  - countryCode    : String   (ISO-2 country code, e.g., "VN")
  - timezone       : String   (IANA timezone name, e.g., "Asia/Saigon")
  - population     : Long     (nullable — null if free plan; display as "N/A")
searchCountryCode  : String   (echo back for form re-population)
searchCityCode     : String   (echo back for form re-population)
error              : String   (present only on AirLabs API failure)
```

**Error Behavior**: AirLabs timeout/error → `doOnError` logs → model gets `error` attribute → `<div th:if="${error}">` alert banner

---

### AirLabs Integration Update (Added: 2026-05-12)

Additional endpoint added to Section 5 table:

| Endpoint          | Feature             | Server/Client Filter                    | Notes                                 |
| ----------------- | ------------------- | --------------------------------------- | ------------------------------------- |
| `GET /v9/cities`  | Cities Browse/Filter | Server-side: `country_code`, `city_code` ⚠️ assumed | ~thousands of records; population = Paid plan |

**Cities Response Fields**:

```json
{
  "response": [
    {
      "city_code":    "SGN",
      "city_name":    "Ho Chi Minh City",
      "country_code": "VN",
      "timezone":     "Asia/Saigon",
      "population":   8993082
    }
  ]
}
```

> ⚠️ **Verification required (AG-013)**: The `{"response":[...]}` envelope and both `country_code` / `city_code` server-side filter params are **assumed** based on the Countries endpoint pattern. Must confirm on first integration test. If AirLabs does not support these params, `CityServiceImpl` must fall back to client-side in-memory filtering (same as `TimezoneServiceImpl`).

**DTO Mapping**:

```java
public class CityResponseDTO {
    @JsonProperty("response")
    private List<CityResponse> items;   // ← mandatory @JsonProperty

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CityResponse {
        @JsonProperty("city_code")    private String cityCode;
        @JsonProperty("city_name")    private String cityName;
        @JsonProperty("country_code") private String countryCode;
        @JsonProperty("timezone")     private String timezone;
        @JsonProperty("population")   private Long   population;  // Long — nullable
    }
}
```

> Use `Long` (not `long`) for `population` — same pattern as `Country.population`. Avoids NPE when AirLabs returns null on Free plan.

**AirLabsClient — New Methods**:

```java
// GET /v9/cities?api_key=KEY
public Mono<CityResponseDTO> fetchAllCities() { ... }

// GET /v9/cities?api_key=KEY&country_code=VN
public Mono<CityResponseDTO> fetchCitiesByCountry(String countryCode) { ... }

// GET /v9/cities?api_key=KEY&city_code=SGN
public Mono<CityResponseDTO> fetchCityByCode(String cityCode) { ... }
```

Follow the `executeCountriesRequest` shared-execution pattern already in `AirLabsClient`:
- Shared private `executeCitiesRequest(String countryCode, String cityCode)` method
- Only non-null params appended as query params
- Same HTTP error classification: 401 / 403 / 429 / 5xx → `AirLabsApiException`
- Same 25s timeout guard
- `CITIES_PATH = "/v9/cities"` constant

---

### Domain Model Update (Added: 2026-05-12)

New classes added to Section 6 domain model:

```mermaid
classDiagram
    class City {
        +String cityCode
        +String cityName
        +String countryCode
        +String timezone
        +Long population
    }
    class CityResponseDTO {
        +List~CityResponse~ items
    }
    class CityResponse {
        +String cityCode
        +String cityName
        +String countryCode
        +String timezone
        +Long population
    }
    CityResponseDTO --> CityResponse : contains
    CityResponse ..> City : maps to

    note for City "★NEW\npopulation Long (nullable)\nfree plan → null\nAll other fields: Free plan"
    note for CityResponseDTO "★NEW\nSame dto-wrapper-pattern\n@JsonProperty(response)"
```

---

### Architecture Gaps Update (Added: 2026-05-12)

New gaps added to Section 8 gap table:

| Gap ID | Area                          | Current State                                                                                                                     | Risk   | Recommendation                                                                                                                        |
| ------ | ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------- | ------ | ------------------------------------------------------------------------------------------------------------------------------------- |
| AG-013 | API Contract Verification     | `/v9/cities` server-side filter params (`country_code`, `city_code`) and `{"response":[...]}` envelope are assumed — not confirmed | HIGH   | Confirm on first integration test; if params not supported, fall back to client-side in-memory filter (same as `TimezoneServiceImpl`) |
| AG-014 | Cities Population Null Safety | `population` is Long — AirLabs returns null on Free plan; unhandled NPE if comparator or display code doesn't null-check           | MEDIUM | Null-check in template: `th:text="${city.population != null ? #numbers.formatInteger(...) : 'N/A'}"` |

---

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SA AGENT — QUALITY GATE REPORT (Rev 4 — Cities NEW_FEATURE)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date  : 2026-05-12
Mode  : NEW_FEATURE
Scope : Cities Directory (F-011, F-012, F-013)

### SECTION A — COMPLETENESS (All 7 must pass)

| ID    | Criterion                     | Result  | Comment                                                                                       |
| ----- | ----------------------------- | ------- | --------------------------------------------------------------------------------------------- |
| SQ-01 | System Context Diagram        | ✅ PASS | Inherited from Rev 3 — AirLabs external system unchanged; Cities adds no new external actor   |
| SQ-02 | 3-Layer Architecture          | ✅ PASS | Component update diagram shows CitC/CitS/CitSI/Domain/DTO across all 3 layers + AirLabsClient |
| SQ-03 | API Contract for new endpoint | ✅ PASS | Contract 4.8 GET /cities — params, precedence logic, model attributes, error behavior         |
| SQ-04 | ≥1 DFD per primary use case   | ✅ PASS | DFD Flow 6 covers Browse + Country filter + IATA filter (all 3 paths + precedence branch)     |
| SQ-05 | Deployment Architecture       | ✅ PASS | Inherited from Rev 3 — no env var or port change needed for Cities feature                    |
| SQ-06 | AirLabs integration spec      | ✅ PASS | /v9/cities added; response fields + DTO mapping + AirLabsClient method signatures documented  |
| SQ-07 | Architecture Gaps ≥6          | ✅ PASS | 2 new gaps (AG-013, AG-014); cumulative total = 14 gaps                                       |

**Section A: 7/7**

### SECTION B — QUALITY (≥5/7 must pass)

| ID    | Criterion                            | Result  | Comment                                                                              |
| ----- | ------------------------------------ | ------- | ------------------------------------------------------------------------------------ |
| SQ-08 | webflux-mono-pattern documented      | ✅ PASS | DFD Flow 6 shows Mono chain: bodyToMono → .map → .map(sort) → .thenReturn           |
| SQ-09 | dto-wrapper-pattern documented       | ✅ PASS | CityResponseDTO mapping shown; @JsonProperty("response") mandatory note              |
| SQ-10 | Blocking bridge anti-pattern noted   | ✅ PASS | Inherited AG-005 from Rev 2; Cities follows same Mono<String> reactive pattern       |
| SQ-11 | No-auth stated explicitly            | ✅ PASS | Inherited AG-001 from Rev 2                                                          |
| SQ-12 | No-DB stated explicitly              | ✅ PASS | Inherited domain note; City POJO is stateless — no JPA, no JDBC                     |
| SQ-13 | Mermaid diagrams syntactically valid | ✅ PASS | graph TB + classDiagram — standard Mermaid syntax; no C4 change needed              |
| SQ-14 | Error behavior for new endpoint      | ✅ PASS | Contract 4.8 includes Error Behavior; DFD Flow 6 shows ERROR PATH                   |

**Section B: 7/7**

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Total  : 14/14 PASS ✅

FAILED criteria : none
WARN criteria   : none

New items added:
  Components     : CitiesController, CityService (I), CityServiceImpl, CityResponseDTO, City
  AirLabsClient  : fetchAllCities(), fetchCitiesByCountry(), fetchCityByCode() + executeCitiesRequest() shared method
  DFDs           : Flow 6 (Browse + Country filter + IATA filter — all 3 paths + precedence)
  API Contracts  : 4.8 GET /cities
  AirLabs Endpoints: GET /v9/cities (+ response fields + DTO mapping + client method signatures)
  Domain Model   : City + CityResponseDTO + CityResponse
  Architecture Gaps: AG-013, AG-014

Critical design decisions documented:
  ✅ city_code takes precedence over country_code when both provided (BR-025 → Contract 4.8 Filter Logic)
  ✅ Both params normalized to uppercase before forwarding (BR-023, BR-024)
  ✅ population uses Long (not long) — null-safe for Free plan (BR-026 + AG-014)
  ✅ AirLabsClient extension follows executeCitiesRequest shared-method pattern
  ✅ Server-side filter assumption flagged as HIGH risk (AG-013) — verify on first integration test
  ✅ Fallback path documented: if AG-013 confirmed unsupported → client-side filter like TimezoneServiceImpl
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸ Awaiting APPROVED → Dev Agent
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
