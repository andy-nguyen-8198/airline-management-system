# BA OUTPUT — Airline Management System
**Status**: APPROVED ✅
**Agent**: BA Agent | **Date**: 2026-05-07 (Rev 3 — Timezones Feature Added)
**Quality Gate**: 14/14 PASS (Rev 3)

---

## 1. Actors & Stakeholders

| Actor | Type | Description | Goals |
|-------|------|-------------|-------|
| **Traveler** | Human | Primary user. Searches flight info, airlines, airports, countries | Find departure info; identify country of an airport |
| **Travel Agent** | Human | Professional user. Needs bulk aviation + geography data | Quick lookup of codes; country-continent breakdown for routing |
| **AirLabs API** | External System | Provides real-time aviation and geography data | Expose flight, airline, airport, country data via REST |

---

## 2. Feature Matrix

| Feature ID | Feature Name | Endpoint | Priority | Description |
|-----------|-------------|----------|---------|-------------|
| F-001 | Home Page | `GET /` | P1 | Landing page with navigation to all features |
| F-002 | Browse Airlines | `GET /airlines` | P1 | View all airlines with IATA/ICAO codes |
| F-003 | Search Airports by Name | `GET /airports?name=` | P1 | Filter airports by partial name match |
| F-004 | Search Airports by Country | `GET /airports?country=` | P1 | Filter airports by country code or name |
| F-005 | Search Flights by Departure | `GET /flights/search?departureIata=` | P1 | Search live flights from a departure airport |
| F-006 | Browse Countries | `GET /countries` | P2 | View all countries with ISO codes and basic data |
| F-007 | Filter Countries by Continent | `GET /countries?continent=` | P2 | Narrow country list to a specific continent |
| F-008 | Look Up Country by Code | `GET /countries?code=` | P2 | Find a specific country by ISO-2 or ISO-3 code |

---

## 3. User Stories

### US-001: View Home Page
**As a** traveler,
**I want to** see a home page when I access the application,
**So that** I can navigate to the features I need.

#### Acceptance Criteria
- **AC-001-1**: Given I open the application URL, When the page loads, Then I see the home page with navigation links to Airlines, Airports, Flights, and Countries.
- **AC-001-2**: Given I am on the home page, When I click any navigation card, Then I am taken to the corresponding feature page.
- **AC-001-3**: Given the server is unavailable, When I try to access the home page, Then I see an error page instead of a blank screen.

---

### US-002: Browse Airlines
**As a** traveler or travel agent,
**I want to** see a complete list of all airlines with their codes,
**So that** I can identify airlines by their IATA or ICAO codes.

#### Acceptance Criteria
- **AC-002-1**: Given I navigate to the Airlines page, When the page loads, Then I see a table of airlines with columns: Name, IATA code, and ICAO code.
- **AC-002-2**: Given the Airlines page loads, When data is fetched successfully, Then all airlines from the AirLabs database are displayed in the table.
- **AC-002-3**: Given I am on the Airlines page, When the external data source is unavailable, Then I see a descriptive error message instead of a blank page.

---

### US-003: Search Airports by Name
**As a** traveler,
**I want to** search for airports by name,
**So that** I can find the airport code for a city or airport I know by name.

#### Acceptance Criteria
- **AC-003-1**: Given I am on the Airports page, When I enter a partial name (e.g., "Hanoi") in the name filter and submit, Then I see only airports whose name contains that text.
- **AC-003-2**: Given I search for a name that matches no airports, When results are returned, Then I see a "No airports found" message rather than a blank area.
- **AC-003-3**: Given I search for "HANOI" (uppercase), When results display, Then I see the same airports as searching "hanoi" — the search is case-insensitive.
- **AC-003-4**: Given the data source fails during a name search, When the page responds, Then I see an error message explaining the data could not be loaded.

---

### US-004: Search Airports by Country
**As a** travel agent,
**I want to** filter airports by country,
**So that** I can find all airports in a specific country quickly.

#### Acceptance Criteria
- **AC-004-1**: Given I am on the Airports page, When I enter a country code or name (e.g., "VN") in the country filter and submit, Then I see only airports whose country field matches.
- **AC-004-2**: Given I apply a country filter, When results display, Then each airport row shows: Name, IATA code, ICAO code, Country, Latitude, and Longitude.
- **AC-004-3**: Given I clear all filters, When I submit the empty form, Then all airports are displayed again.
- **AC-004-4**: Given the data source fails during a country filter search, When the page responds, Then I see an error message explaining the failure.

---

### US-005: Search Flights by Departure Airport
**As a** traveler,
**I want to** search for flights departing from a specific airport,
**So that** I can see what flights are currently active from that location.

#### Acceptance Criteria
- **AC-005-1**: Given I am on the Flights page and enter a departure IATA code (e.g., "SGN"), When I submit the search, Then I see a list of flights departing from that airport.
- **AC-005-2**: Given flight results are displayed, When I view each row, Then I see: Flight Number, Airline IATA, Departure Airport, Arrival Airport, Status, Departure Time, and Arrival Time.
- **AC-005-3**: Given I have not performed a search yet, When I visit the Flights page, Then I see the search form with no results shown — no default flight list.
- **AC-005-4**: Given I enter a valid departure code with no active flights, When results are returned, Then I see an empty list with an informative message.
- **AC-005-5**: Given the data source is unavailable during a flight search, When the page responds, Then I see a clear error message explaining the failure.

---

### US-006: Browse All Countries
**As a** traveler or travel agent,
**I want to** see a list of all countries with their codes and basic information,
**So that** I can look up a country's ISO code, continent, or currency quickly.

#### Acceptance Criteria
- **AC-006-1**: Given I navigate to the Countries page, When the page loads successfully, Then I see a table listing countries with columns: Country Name, ISO-2 Code, ISO-3 Code, Continent, Currency, and Population.
- **AC-006-2**: Given the Countries page loads, When data is fetched, Then countries are displayed in alphabetical order by name.
- **AC-006-3**: Given I am on the Countries page, When the data source is unavailable, Then I see a descriptive error message instead of an empty table.

---

### US-007: Filter Countries by Continent
**As a** travel agent,
**I want to** filter the country list by continent,
**So that** I can quickly see all countries in a region I am working with.

#### Acceptance Criteria
- **AC-007-1**: Given I am on the Countries page, When I select a continent from the dropdown (e.g., "Asia") and click Filter, Then only countries from that continent are shown.
- **AC-007-2**: Given I have filtered by continent, When I select "All Continents" from the dropdown and click Filter, Then the full country list is restored.
- **AC-007-3**: Given I select a continent with no results (edge case), When results display, Then I see a "No countries found for this continent" message.
- **AC-007-4**: Given the data source fails while filtering by continent, When the page responds, Then I see an error message.

---

### US-008: Look Up Country by Code
**As a** travel agent,
**I want to** search for a country by its ISO code,
**So that** I can verify the name and details of a country when I know only its code.

#### Acceptance Criteria
- **AC-008-1**: Given I am on the Countries page, When I type a 2-letter code (e.g., "VN") in the code search box and submit, Then I see the matching country row.
- **AC-008-2**: Given I type a 3-letter code (e.g., "VNM") in the code search box, When I submit, Then I see the matching country row — both ISO-2 and ISO-3 lookups are supported.
- **AC-008-3**: Given I enter a code that matches no country, When results display, Then I see a "No country found for this code" message.
- **AC-008-4**: Given the data source fails during a code lookup, When the page responds, Then I see an error message.

---

## 4. Business Rules

| Rule ID | Rule | Type | Source / Enforcement |
|--------|------|------|---------------------|
| BR-001 | Airport name search is case-insensitive | Mandatory | AirportService in-memory filter |
| BR-002 | Airport country search is case-insensitive | Mandatory | AirportService in-memory filter |
| BR-003 | Airport search uses partial/substring matching (not exact) | Mandatory | AirportService in-memory filter |
| BR-004 | Flight search requires exactly one parameter: departure IATA code | Mandatory | FlightController — single `@RequestParam` |
| BR-005 | Flight times are displayed in UTC — no timezone conversion | Constraint | AirLabs API returns UTC; no conversion in UI |
| BR-006 | If departure or arrival time is unavailable, that field shows blank | Mandatory | FlightServiceImpl parse-failure handling |
| BR-007 | Visiting `/flights` without a search shows an empty form only | Mandatory | FlightController — `GET /flights` returns template, no data fetch |
| BR-008 | All data is fetched live from AirLabs on each page load — no local caching | Constraint | Stateless architecture; no persistence layer |
| BR-009 | Country list is displayed in alphabetical order by country name | Mandatory | CountryService sort before returning |
| BR-010 | Continent filter uses standardized AirLabs codes: AF, AN, AS, EU, NA, OC, SA | Mandatory | CountryController — passed as query param to AirLabs |
| BR-011 | Code lookup auto-detects ISO-2 (2 chars) vs ISO-3 (3 chars) by input length | Optional | CountryController — routes to `code` or `code3` param accordingly |
| BR-012 | Population is displayed as a formatted number with thousand separators | Optional | Thymeleaf template formatting |
| BR-013 | The `names` multilingual field is not displayed in the UI (v1 scope) | Constraint | Out of scope — field excluded from Country model in v1 |

---

## 5. External Dependencies

### AirLabs REST API
- **Base URL**: `https://airlabs.co/api/v9`
- **Authentication**: API key via query parameter `?api_key={key}` on every request
- **Endpoints Used**:

| Endpoint | Feature | Key Parameters |
|---------|---------|---------------|
| `GET /v9/airlines` | F-002 Browse Airlines | — |
| `GET /v9/airports` | F-003, F-004 Airport Search | — (client-side filter) |
| `GET /v9/flights?dep_iata={code}` | F-005 Flight Search | `dep_iata` required |
| `GET /v9/countries` | F-006, F-007, F-008 Countries | `code`, `code3`, `continent` optional |

- **Countries Endpoint — Response Fields**:

| Field | Type | Plan | Description |
|-------|------|------|-------------|
| `code` | String | Free | ISO 2-letter country code (e.g., "VN") |
| `code3` | String | Free | ISO 3-letter country code (e.g., "VNM") |
| `name` | String | Free | Country name in English (e.g., "Vietnam") |
| `population` | Integer | Paid | Total population |
| `continent` | String | Paid | Continent code: AF / AN / AS / EU / NA / OC / SA |
| `currency` | String | Paid | Primary currency code (e.g., "VND") |
| `names` | Object | Paid | Alternative names in multiple languages (not used in v1) |

- **Data Freshness**: Near-real-time for flights; static reference data for airlines, airports, countries
- **Constraints**:
  - API key required on every request — missing key = 403 error
  - Response size can be large (airports ~MB; countries dataset moderate)
  - Rate limits apply — specific limits depend on subscription tier (not publicly documented)
  - 30-second timeout configured in WebClient
  - Some fields (population, continent, currency) may require paid plan access

---

## 6. Known Limitations

| Limitation | Business Impact | Workaround |
|-----------|----------------|-----------|
| No user authentication | Anyone with the URL can access all features including real-time flight data | Accept as current design; add auth in future iteration |
| No local data storage — all data fetched live | If AirLabs is down, all pages show errors; no fallback | Monitor AirLabs uptime; consider caching in future |
| Flight search limited to departure airport only | Cannot search by arrival airport, airline name, or date range | Users must know the departure IATA code |
| No flight date filter | Shows only current/recent active flights — no historical or future schedule | Depends on AirLabs subscription; future enhancement |
| Airport filtering is entirely in-memory | Fetches ALL airports (~6,000+) first then filters locally — slow initial load | Server-side filtering would require paid AirLabs plan |
| No pagination — full datasets loaded at once | Countries (~250), airlines (~1,000+), airports (~6,000+) displayed in single page | Future: add client-side pagination |
| Countries data availability depends on subscription tier | `population`, `continent`, `currency` fields may be empty on Free plan | Test API response to confirm field availability; display "N/A" for empty fields |
| `names` multilingual field excluded from v1 | International users cannot see country name in their language | Out of scope for v1; add in v2 if needed |
| No drill-down from country to airports | Cannot click a country and see its airports | Would require cross-feature navigation not in current scope |

---

## 7. Countries Feature — UI Flow

### Screen: Countries Directory (`/countries`)

```
┌─────────────────────────────────────────────────────────────┐
│  NAVBAR: Home | Flights | Airports | Airlines | Countries    │
├─────────────────────────────────────────────────────────────┤
│  Countries Directory                                         │
│                                                             │
│  ┌──────────────────────┐ ┌──────────────┐ ┌────────────┐  │
│  │ Continent: [Dropdown]│ │Code: [______]│ │  [Filter]  │  │
│  └──────────────────────┘ └──────────────┘ └────────────┘  │
│                                                             │
│  [Error alert — shown if fetch fails]                       │
│                                                             │
│  ┌──────┬──────┬──────┬───────────┬──────────┬────────────┐│
│  │ Name │ ISO2 │ ISO3 │ Continent │ Currency │ Population ││
│  ├──────┼──────┼──────┼───────────┼──────────┼────────────┤│
│  │ ...  │  ..  │  ... │    ...    │   ...    │    ...     ││
│  └──────┴──────┴──────┴───────────┴──────────┴────────────┘│
└─────────────────────────────────────────────────────────────┘
```

**Filter interactions:**
- `continent` dropdown: AF (Africa) | AN (Antarctica) | AS (Asia) | EU (Europe) | NA (North America) | OC (Oceania) | SA (South America) | — (All)
- `code` text input: accepts both 2-letter and 3-letter ISO codes
- Both filters submitted together via `GET /countries?continent=AS&code=`
- Clearing both fields and submitting returns full list

---

---

## [TIMEZONES FEATURE — Added: 2026-05-07]

### Feature Matrix Update

| Feature ID | Feature Name | Endpoint | Priority | Description |
|-----------|-------------|----------|---------|-------------|
| F-009 | Browse Timezones | `GET /timezones` | P2 | View all world timezones with UTC and DST offsets |
| F-010 | Filter Timezones by Country | `GET /timezones?country=` | P2 | Narrow timezone list by 2-letter country code (client-side filter) |

---

### US-009: Browse All Timezones
**As a** traveler or travel agent,
**I want to** see a list of all world timezones with their UTC offsets and DST information,
**So that** I can understand what time zone an airport or country operates in.

#### Acceptance Criteria
- **AC-009-1**: Given I navigate to the Timezones page, When the page loads successfully, Then I see a table listing timezones with columns: Timezone Name, Country Code, UTC Offset, and DST Offset.
- **AC-009-2**: Given the Timezones page loads, When data is fetched, Then timezones are displayed sorted by UTC offset (ascending), then by timezone name alphabetically.
- **AC-009-3**: Given the Timezones page displays data, When a timezone has the same UTC offset and DST offset, Then the DST column shows a visual indicator that no DST transition applies.
- **AC-009-4**: Given I am on the Timezones page, When the data source is unavailable, Then I see a descriptive error message instead of an empty table.
- **AC-009-5**: Given the Timezones page loads but the API returns an empty list, When results display, Then I see a "No timezone data available" message.

---

### US-010: Look Up Timezones by Country Code
**As a** travel agent,
**I want to** filter the timezone list by country code,
**So that** I can quickly find all timezones that apply to a specific country.

#### Acceptance Criteria
- **AC-010-1**: Given I am on the Timezones page, When I enter a 2-letter country code (e.g., "US") in the filter box and click Filter, Then I see only timezones whose country code matches.
- **AC-010-2**: Given I filter by country code, When I enter an uppercase or lowercase code (e.g., "us" or "US"), Then the results are the same — the filter is case-insensitive.
- **AC-010-3**: Given I enter a country code that matches no timezone, When results display, Then I see a "No timezones found for this country code" message.
- **AC-010-4**: Given I clear the filter field, When I submit the empty form, Then the full timezone list is restored.
- **AC-010-5**: Given the data source fails during a filtered timezone lookup, When the page responds, Then I see an error message explaining the failure.

---

### Business Rules — Timezones (Added: 2026-05-07)

| Rule ID | Rule | Type | Source / Enforcement |
|--------|------|------|---------------------|
| BR-014 | `gmt` and `dst` fields from AirLabs are Integer values representing hours (can be negative, e.g., -8) | Constraint | AirLabs API — store as Integer/Long in DTO |
| BR-015 | When `gmt == dst`, no DST transition applies for that timezone; UI displays "No DST" in the DST column | Mandatory | TimezoneService — compare gmt and dst before display |
| BR-016 | Country code filter uses exact 2-letter ISO match (case-insensitive) — not substring | Mandatory | TimezoneService in-memory filter |
| BR-017 | Timezones are displayed sorted by UTC offset (gmt ascending), then alphabetically by timezone name | Mandatory | TimezoneService sort before returning |
| BR-018 | Timezone names (e.g., "America/New_York") are displayed as returned by AirLabs — no reformatting | Constraint | AirLabs API field `timezone` used directly |
| BR-019 | UTC and DST offsets are displayed as formatted strings: "UTC+N" for positive, "UTC-N" for negative, "UTC+0" for zero | Mandatory | Thymeleaf template or TimezoneService format helper |

---

### Known Limitations — Timezones (Added: 2026-05-07)

| Limitation | Business Impact | Workaround |
|-----------|----------------|-----------|
| AirLabs `/v9/timezones` does not support server-side filtering by country | Full timezone dataset (~400+ entries) is fetched and filtered in memory on every request | Accept for v1; consider caching if performance degrades |
| UTC offsets are static configuration values, not real-time clock data | Does not reflect whether a region is currently in summer or winter time — only shows offset values | Display static offset clearly; do not claim "current time" |
| DST transition dates (start/end) are not provided by AirLabs | Users cannot determine when DST begins or ends for a timezone | Out of scope for v1; link to external timezone reference if needed |
| Some countries span multiple timezones — country code filter returns all of them | User sees multiple rows for large countries (e.g., US has 6+ entries) | This is correct behavior; document it as expected |

---

### External Dependencies Update — Timezones (Added: 2026-05-07)

Additional endpoint added to Section 5 AirLabs Endpoints:

| Endpoint | Feature | Key Parameters |
|---------|---------|---------------|
| `GET /v9/timezones` | F-009, F-010 Timezones | — (client-side filter only) |

**Timezones Endpoint — Response Fields**:

| Field | Type | Plan | Description |
|-------|------|------|-------------|
| `timezone` | String | Free | IANA timezone name (e.g., "America/New_York") |
| `country_code` | String | Free | ISO 2-letter country code (e.g., "US") |
| `gmt` | Integer | Free | UTC offset in hours (can be negative, e.g., -5 for EST) |
| `dst` | Integer | Free | DST offset in hours (same as `gmt` if no DST applied) |

---

### UI Flow — Timezones Directory (`/timezones`) (Added: 2026-05-07)

```
┌─────────────────────────────────────────────────────────────┐
│  NAVBAR: Home | Flights | Airports | Airlines | Countries    │
│         | Timezones                                          │
├─────────────────────────────────────────────────────────────┤
│  Timezones Directory                                         │
│                                                             │
│  ┌─────────────────────────┐  ┌────────────┐               │
│  │ Country Code: [________]│  │  [Filter]  │               │
│  └─────────────────────────┘  └────────────┘               │
│                                                             │
│  [Error alert — shown if fetch fails]                       │
│                                                             │
│  ┌──────────────────────┬──────────────┬───────┬──────────┐ │
│  │ Timezone Name        │ Country Code │  UTC  │   DST    │ │
│  ├──────────────────────┼──────────────┼───────┼──────────┤ │
│  │ America/New_York     │ US           │ UTC-5 │ UTC-4    │ │
│  │ Asia/Ho_Chi_Minh     │ VN           │ UTC+7 │ No DST   │ │
│  │ ...                  │ ...          │  ...  │  ...     │ │
│  └──────────────────────┴──────────────┴───────┴──────────┘ │
└─────────────────────────────────────────────────────────────┘
```

**Filter interaction:**
- `country_code` text input: accepts 2-letter ISO country code (case-insensitive)
- Submitting empty field returns full timezone list
- Submitted via `GET /timezones?country=` (client-side filter — UI param, not forwarded to AirLabs)

---

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
BA AGENT — QUALITY GATE REPORT (Rev 2 — 14 Criteria)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date      : 2026-04-29
Feature   : Countries (F-006/F-007/F-008) — added to existing KB

### SECTION A — COMPLETENESS (All 7 must pass)

| ID | Criterion | Result | Comment |
|----|-----------|--------|---------|
| BQ-01 | Actor Identification ≥2 | ✅ PASS | 2 human actors + 1 external system |
| BQ-02 | 1 US per endpoint minimum | ✅ PASS | 8 US covering 5 endpoints (F-001 to F-008) |
| BQ-03 | ≥3 ACs per US incl. 1 failure path | ✅ PASS | Each US has 3-5 ACs; all include error AC |
| BQ-04 | ≥6 BRs with Source column | ✅ PASS | 13 BRs, all have Type + Source columns |
| BQ-05 | AirLabs: URL, auth, 3+ endpoints, rate caveat | ✅ PASS | 4 endpoints documented; rate limit caveat noted |
| BQ-06 | ≥5 limitations with Business Impact | ✅ PASS | 9 limitations, all with Business Impact column |
| BQ-07 | UI Flow documented (airports + countries) | ✅ PASS | Airports filter + Countries filter both documented |

**Section A: 7/7**

### SECTION B — QUALITY (≥5/7 must pass)

| ID | Criterion | Result | Comment |
|----|-----------|--------|---------|
| BQ-08 | No technical jargon in US prose | ✅ PASS | No WebClient, Mono, Spring, DTO, @Controller in user stories |
| BQ-09 | All ACs use Given/When/Then format | ✅ PASS | 100% of ACs use G/W/T |
| BQ-10 | Every US has ≥1 failure-path AC | ✅ PASS | All 8 US have error/unavailability AC |
| BQ-11 | Each BR has Type: Mandatory/Optional/Constraint | ✅ PASS | Type column added to all 13 BRs |
| BQ-12 | Flight search limitation explicitly documented | ✅ PASS | BR-004 + BR-007 + Known Limitations row |
| BQ-13 | No database assumption in output | ✅ PASS | BR-008 explicitly states stateless, no persistence |
| BQ-14 | Feature matrix paths match @GetMapping exactly | ✅ PASS | /flights/search matches FlightController; /countries planned |

**Section B: 7/7**

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Total      : 14/14 PASS ✅

FAILED criteria : none
WARN criteria   : none

Mandatory flags confirmed:
  ✅ Flight search limitation documented (BR-004, BR-007, Known Limitations)
  ✅ No-auth documented (Known Limitations row 1)
  ✅ No-DB documented (BR-008, Known Limitations row 2)
  ✅ In-memory filtering documented (Known Limitations row 5)
  ✅ Countries paid-tier field dependency documented (Known Limitations row 7)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸  QUALITY GATE — Awaiting APPROVED from human reviewer
   → APPROVED          : Continue pipeline → SA Agent (Countries extension)
   → REVISION: [comment] : Revise and resubmit
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
BA AGENT — QUALITY GATE REPORT (Rev 3 — Timezones NEW_FEATURE)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date      : 2026-05-07
Mode      : NEW_FEATURE
Scope     : Timezones Directory (F-009, F-010)

### SECTION A — COMPLETENESS (All 7 must pass)

| ID | Criterion | Result | Comment |
|----|-----------|--------|---------|
| BQ-01 | Actor Identification ≥2 | ✅ PASS | Traveler + Travel Agent (inherited from existing actors) |
| BQ-02 | 1 US per endpoint minimum | ✅ PASS | US-009 (GET /timezones), US-010 (GET /timezones?country=) — 2 US for 2 features |
| BQ-03 | ≥3 ACs per US incl. 1 failure path | ✅ PASS | US-009: 5 ACs (incl. error + empty); US-010: 5 ACs (incl. error) |
| BQ-04 | ≥6 BRs with Source column | ✅ PASS | 6 new BRs (BR-014 to BR-019); all have Type + Source columns |
| BQ-05 | AirLabs: URL, auth, 3+ endpoints, rate caveat | ✅ PASS | New endpoint /v9/timezones documented with all 4 response fields + plan info |
| BQ-06 | ≥5 limitations with Business Impact | ✅ PASS | 4 new limitations (inherits 9 existing); total 13 limitations with Business Impact |
| BQ-07 | UI Flow documented | ✅ PASS | Timezones screen wireframe with filter and table columns documented |

**Section A: 7/7**

### SECTION B — QUALITY (≥5/7 must pass)

| ID | Criterion | Result | Comment |
|----|-----------|--------|---------|
| BQ-08 | No technical jargon in US prose | ✅ PASS | No WebClient, Mono, Integer, @Controller in US-009/US-010 text |
| BQ-09 | All ACs use Given/When/Then format | ✅ PASS | All 10 new ACs use G/W/T format |
| BQ-10 | Every US has ≥1 failure-path AC | ✅ PASS | US-009: AC-009-4 (error), AC-009-5 (empty); US-010: AC-010-5 (error) |
| BQ-11 | Each BR has Type: Mandatory/Optional/Constraint | ✅ PASS | All 6 new BRs have Type column |
| BQ-12 | Flight search limitation explicitly documented | ✅ PASS | Inherited from existing output (BR-004, BR-007) — not affected by Timezones |
| BQ-13 | No database assumption in output | ✅ PASS | Timezones feature is stateless; in-memory filter explicitly noted |
| BQ-14 | Feature matrix paths match intended @GetMapping exactly | ✅ PASS | F-009: /timezones; F-010: /timezones?country= match planned routes |

**Section B: 7/7**

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Total      : 14/14 PASS ✅

FAILED criteria : none
WARN criteria   : none

New items added:
  Features  : F-009, F-010
  US        : US-009, US-010 (10 new ACs total)
  BR        : BR-014 to BR-019 (6 new rules)
  Limitations: 4 new rows
  Endpoint  : GET /v9/timezones with 4 response fields

Mandatory flags confirmed:
  ✅ In-memory filtering documented (Timezones Known Limitations row 1)
  ✅ No-DB stateless confirmed for new feature
  ✅ AirLabs free-plan field availability noted (all 4 fields free)
  ✅ gmt/dst Integer type constraint documented (BR-014)
  ✅ DST no-change case documented (BR-015)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
✅ APPROVED — 2026-05-07
   → Continuing pipeline → SA Agent (NEW_FEATURE: Timezones)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

---

## [CITIES FEATURE — Added: 2026-05-12]

### Feature Matrix Update

| Feature ID | Feature Name | Endpoint | Priority | Description |
|-----------|-------------|----------|---------|-------------|
| F-011 | Browse Cities | `GET /cities` | P2 | View all world cities with IATA code, country, timezone, and population |
| F-012 | Filter Cities by Country Code | `GET /cities?country_code=` | P2 | Narrow city list to a specific country using 2-letter ISO country code |
| F-013 | Look Up City by IATA Code | `GET /cities?city_code=` | P2 | Find a specific city by its IATA city code |

---

### US-011: Browse All Cities

**As a** traveler or travel agent,
**I want to** see a list of all cities with their IATA codes, country, timezone, and population,
**So that** I can identify cities and their associated travel information for planning purposes.

#### Acceptance Criteria
- **AC-011-1**: Given I navigate to the Cities page, When the page loads successfully, Then I see a table of cities with columns: City Name, IATA Code, Country Code, Timezone, and Population.
- **AC-011-2**: Given the Cities page loads, When data is fetched, Then cities are displayed in alphabetical order by city name.
- **AC-011-3**: Given a city's population data is not available, When the Cities page displays that city, Then the Population column shows "N/A" instead of blank or zero.
- **AC-011-4**: Given I am on the Cities page, When the data source is unavailable, Then I see a descriptive error message instead of an empty table.
- **AC-011-5**: Given the Cities page loads but the response contains no cities, When results display, Then I see a "No cities found" message.

---

### US-012: Filter Cities by Country Code

**As a** travel agent,
**I want to** filter the city list by entering a 2-letter country code (e.g., "VN", "SG"),
**So that** I can quickly see all cities in a specific country without scrolling through the full list.

#### Acceptance Criteria
- **AC-012-1**: Given I am on the Cities page, When I enter a 2-letter country code (e.g., "VN") in the country filter and click Filter, Then I see only cities whose country code matches.
- **AC-012-2**: Given I enter a country code in lowercase (e.g., "vn"), When results display, Then I see the same cities as entering "VN" — the filter is case-insensitive.
- **AC-012-3**: Given I enter a country code that matches no city, When results display, Then I see a "No cities found for this country" message.
- **AC-012-4**: Given I clear the country filter field, When I submit the empty form, Then the full city list is restored.
- **AC-012-5**: Given the data source fails while filtering by country code, When the page responds, Then I see an error message explaining the failure.

---

### US-013: Look Up City by IATA Code

**As a** traveler,
**I want to** find a specific city by entering its IATA city code (e.g., "SGN", "HAN"),
**So that** I can confirm the city name, country, and timezone linked to that code.

#### Acceptance Criteria
- **AC-013-1**: Given I am on the Cities page, When I enter an IATA city code (e.g., "SGN") in the city code filter and click Filter, Then I see the city matching that IATA code.
- **AC-013-2**: Given I enter an IATA code in lowercase (e.g., "sgn"), When results display, Then I see the same result as "SGN" — the filter is case-insensitive.
- **AC-013-3**: Given I enter an IATA code that does not match any city, When results display, Then I see a "No cities found for this code" message.
- **AC-013-4**: Given the data source fails during a city code lookup, When the page responds, Then I see an error message explaining the failure.

---

### Business Rules — Cities (Added: 2026-05-12)

| Rule ID | Rule | Type | Source / Enforcement |
|--------|------|------|---------------------|
| BR-020 | Cities are displayed sorted alphabetically by city name | Mandatory | CitiesService sort before returning |
| BR-021 | Country code filter is sent to AirLabs as a server-side query param `country_code` | Mandatory | CitiesController → AirLabsClient `?country_code=` |
| BR-022 | IATA city code filter is sent to AirLabs as a server-side query param `city_code` | Mandatory | CitiesController → AirLabsClient `?city_code=` |
| BR-023 | Country code input is normalized to uppercase before sending to AirLabs (case-insensitive UX) | Mandatory | CitiesController — trim + toUpperCase |
| BR-024 | IATA city code input is normalized to uppercase before sending to AirLabs | Mandatory | CitiesController — trim + toUpperCase |
| BR-025 | When city_code is provided alongside country_code, city_code takes precedence — country_code is ignored | Mandatory | CitiesController — priority check before building request |
| BR-026 | Population is displayed as a formatted number with thousand separators; shows "N/A" when field is null or zero | Optional | Thymeleaf template formatting |
| BR-027 | Timezone is displayed as the IANA timezone name as returned by AirLabs (e.g., "Asia/Saigon") — no reformatting | Constraint | AirLabs API field `timezone` used directly |

---

### Known Limitations — Cities (Added: 2026-05-12)

| Limitation | Business Impact | Workaround |
|-----------|----------------|-----------|
| Population field may require paid AirLabs plan | Population data may be empty for all cities on Free tier | Display "N/A" for missing data; verify plan tier before launch |
| No search by partial city name — only exact IATA code or exact country code supported | Users who know a city by name but not its code cannot search by name | Use the airports page as a workaround for name-based lookup |
| No pagination — full dataset or country-filtered set loaded at once | Large countries (e.g., US, CN) may return many rows; no-filter load fetches all cities | Accept for v1; add client-side pagination in future iteration |
| No drill-down from city to airports or flights | Users cannot navigate from a city entry to its associated airports or active flights | Requires cross-feature navigation not in v1 scope |
| Data is fetched live from AirLabs on each request — no caching | If AirLabs is unavailable, cities page shows an error with no fallback data | Monitor AirLabs uptime; consider response caching in future |
| When both country_code and city_code are provided, only city_code is sent — combined filtering not supported | Users cannot narrow a country filter down by IATA code in a single query | Use one filter at a time; re-filter manually |

---

### External Dependencies Update — Cities (Added: 2026-05-12)

Additional endpoint added to Section 5 AirLabs Endpoints:

| Endpoint | Feature | Key Parameters |
|---------|---------|---------------|
| `GET /v9/cities` | F-011, F-012, F-013 Cities | `country_code`, `city_code` (both optional, mutually exclusive per BR-025) |

**Cities Endpoint — Response Fields**:

| Field | Type | Plan | Description |
|-------|------|------|-------------|
| `city_code` | String | Free | IATA city code (e.g., "SGN", "HAN") |
| `city_name` | String | Free | City name in English (e.g., "Ho Chi Minh City") |
| `country_code` | String | Free | ISO 2-letter country code (e.g., "VN") |
| `timezone` | String | Free | IANA timezone name (e.g., "Asia/Saigon") |
| `population` | Integer | Paid | City population — may be null on Free plan |

---

### UI Flow — Cities Directory (`/cities`) (Added: 2026-05-12)

```
┌─────────────────────────────────────────────────────────────┐
│  NAVBAR: Home | Flights | Airports | Airlines | Countries    │
│         | Timezones | Cities                                  │
├─────────────────────────────────────────────────────────────┤
│  Cities Directory                                            │
│                                                             │
│  ┌───────────────────────┐  ┌──────────────────┐ ┌────────┐ │
│  │ Country Code: [______]│  │ IATA Code: [____]│ │[Filter]│ │
│  └───────────────────────┘  └──────────────────┘ └────────┘ │
│  (city_code takes precedence if both are filled — BR-025)   │
│                                                             │
│  [Error alert — shown if fetch fails]                       │
│                                                             │
│  ┌──────────────────┬──────┬─────────┬────────────────┬────┐│
│  │ City Name        │ IATA │ Country │   Timezone     │Pop.││
│  ├──────────────────┼──────┼─────────┼────────────────┼────┤│
│  │ Hanoi            │ HAN  │ VN      │ Asia/Bangkok   │N/A ││
│  │ Ho Chi Minh City │ SGN  │ VN      │ Asia/Saigon    │N/A ││
│  │ Singapore        │ SIN  │ SG      │ Asia/Singapore │5.9M││
│  │ ...              │ ...  │ ...     │ ...            │... ││
│  └──────────────────┴──────┴─────────┴────────────────┴────┘│
└─────────────────────────────────────────────────────────────┘
```

**Filter interactions:**
- `country_code` input: accepts 2-letter ISO country code (case-insensitive) — server-side filter via AirLabs
- `city_code` input: accepts IATA city code (case-insensitive) — server-side filter via AirLabs
- When city_code is provided, country_code is ignored (BR-025)
- Clearing both fields and submitting returns the full city list

---

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
BA AGENT — QUALITY GATE REPORT (Rev 4 — Cities NEW_FEATURE)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date      : 2026-05-12
Mode      : NEW_FEATURE
Scope     : Cities Directory (F-011, F-012, F-013)

### SECTION A — COMPLETENESS (All 7 must pass)

| ID | Criterion | Result | Comment |
|----|-----------|--------|---------|
| BQ-01 | Actor Identification ≥2 | ✅ PASS | Traveler + Travel Agent (inherited from existing actors) |
| BQ-02 | 1 US per endpoint minimum | ✅ PASS | US-011 (GET /cities), US-012 (GET /cities?country_code=), US-013 (GET /cities?city_code=) — 3 US for 3 features |
| BQ-03 | ≥3 ACs per US incl. 1 failure path | ✅ PASS | US-011: 5 ACs (incl. error + empty); US-012: 5 ACs (incl. error); US-013: 4 ACs (incl. error) |
| BQ-04 | ≥6 BRs with Source column | ✅ PASS | 8 new BRs (BR-020 to BR-027); all have Type + Source columns |
| BQ-05 | AirLabs: URL, auth, 3+ endpoints, rate caveat | ✅ PASS | New endpoint /v9/cities documented with 5 response fields + plan info; inherits base URL/auth/rate caveat |
| BQ-06 | ≥5 limitations with Business Impact | ✅ PASS | 6 new limitations; all have Business Impact and Workaround columns |
| BQ-07 | UI Flow documented | ✅ PASS | Cities screen wireframe with filter inputs, precedence note, and table columns documented |

**Section A: 7/7**

### SECTION B — QUALITY (≥5/7 must pass)

| ID | Criterion | Result | Comment |
|----|-----------|--------|---------|
| BQ-08 | No technical jargon in US prose | ✅ PASS | No WebClient, Mono, DTO, @Controller, server-side in US-011/012/013 text |
| BQ-09 | All ACs use Given/When/Then format | ✅ PASS | All 14 new ACs use G/W/T format |
| BQ-10 | Every US has ≥1 failure-path AC | ✅ PASS | US-011: AC-011-4 (error) + AC-011-5 (empty); US-012: AC-012-5 (error); US-013: AC-013-4 (error) |
| BQ-11 | Each BR has Type: Mandatory/Optional/Constraint | ✅ PASS | All 8 new BRs have Type column |
| BQ-12 | Flight search limitation explicitly documented | ✅ PASS | Inherited from existing output (BR-004, BR-007) — not affected by Cities |
| BQ-13 | No database assumption in output | ✅ PASS | Cities feature is stateless; data fetched live from AirLabs per existing BR-008 |
| BQ-14 | Feature matrix paths match intended @GetMapping exactly | ✅ PASS | F-011: /cities; F-012: /cities?country_code=; F-013: /cities?city_code= match planned CitiesController routes |

**Section B: 7/7**

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Total      : 14/14 PASS ✅

FAILED criteria : none
WARN criteria   : none

New items added:
  Features  : F-011, F-012, F-013
  US        : US-011, US-012, US-013 (14 new ACs total)
  BR        : BR-020 to BR-027 (8 new rules)
  Limitations: 6 new rows
  Endpoint  : GET /v9/cities with 5 response fields

Mandatory flags confirmed:
  ✅ Server-side filtering documented (BR-021, BR-022) — contrast with Timezones client-side pattern
  ✅ Filter precedence rule documented (BR-025)
  ✅ No-DB stateless confirmed for new feature (inherits BR-008)
  ✅ Population paid-tier dependency documented (Limitations row 1 + response fields table)
  ✅ AirLabs /v9/cities endpoint parameters documented with plan tier info
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸ Awaiting APPROVED → SA Agent
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
