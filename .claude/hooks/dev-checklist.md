# DEV AGENT — Quality Gate Checklist (14 Criteria)
## Airline Management System

Run BEFORE submitting output for Human Review.
Score each criterion: ✅ PASS | ❌ FAIL | ⚠️ WARN

---

## SECTION A — COMPLETENESS (Must Pass All)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **DQ-01** | **Reactive Chain: FlightServiceImpl** | `getFlightsByDeparture()` documented step-by-step: webClient.get() → .uri() → .retrieve() → .bodyToMono(FlightDto) → .map(convertToFlight) → [controller .block()] | | |
| **DQ-02** | **Reactive Chain: AirlineServiceImpl** | `getAllAirlines()` documented with `.doOnNext()` debug log flagged; mislabeled log message identified | | |
| **DQ-03** | **Reactive Chain: AirportServiceImpl** | Both `getAirportsByName()` and `getAirportsByCountry()` documented; in-memory filter architecture explained; NPE risk identified | | |
| **DQ-04** | **Data Transformation Matrix: Flight** | All 8 fields mapped: JSON key → @JsonProperty → DTO field → Model field; `airlineName ← airlineIata` mismatch flagged as CI-003 | | |
| **DQ-05** | **Data Transformation Matrix: Airport + Airline** | All fields for both entities mapped; `country_code → country` rename noted | | |
| **DQ-06** | **Configuration Analysis** | 10MB buffer rationale documented; 30s timeout rationale documented; hardcoded API key flagged as CRITICAL | | |
| **DQ-07** | **Code Issues Registry** | ≥ 8 issues; each has: CI-XXX ID, Severity level, exact file path, description with code evidence, specific recommendation | | |

## SECTION B — QUALITY (Must Pass ≥ 5/7)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **DQ-08** | **Severity Classification Accuracy** | Hardcoded API key = CRITICAL; debug log in prod = HIGH; NPE risk = HIGH; in-memory filter = MEDIUM | | |
| **DQ-09** | **datetime Parsing Logic Documented** | Format `"yyyy-MM-dd HH:mm"` stated; failure behavior: catch → log.warn → null assignment; timezone: UTC assumed | | |
| **DQ-10** | **Dead Code / Unused Fields Identified** | `airline_icao` in FlightDto fetched but never stored in Flight model — documented | | |
| **DQ-11** | **BA Cross-Reference** | At least 1 discrepancy between BA User Stories and actual code behavior noted (e.g., "airlineName" field stores IATA not name) | | |
| **DQ-12** | **Test Coverage Gap: Quantified** | Numeric estimate provided: current % per service, target %, missing test count per service | | |
| **DQ-13** | **All Claims Have Code Evidence** | No assertion in dev-output is unsupported — every issue references specific file + method + line (or code quote) | | |
| **DQ-14** | **Patterns Confirmed or Updated** | For each pattern in `.claude/patterns/`, either: confirmed accurate with file:line reference, OR updated with newly discovered caveat | | |

---

## SCORING RULES

```
Section A: 7 criteria — ALL must pass (minimum 7/7)
Section B: 7 criteria — minimum 5/7 must pass

TOTAL SCORE BANDS:
  12-14 PASS ✅  → SUBMIT for Human Review
  10-11 PASS ⚠️  → SUBMIT with WARNING block
   < 10 PASS ❌  → REVISE OUTPUT — do not submit
```

---

## MANDATORY ISSUES — Auto-FAIL if Missing from Issues Registry

Every one of these MUST appear with a CI-XXX entry:

- [ ] **CRITICAL**: Hardcoded fallback API key in `application.properties`
- [ ] **HIGH**: Debug log in `AirlineServiceImpl` — wrong label, INFO level, full response dump
- [ ] **HIGH**: `flight.airlineName = dto.airlineIata` — field stores IATA code, not name
- [ ] **HIGH**: `LocalDateTime.parse()` failure swallowed → silent null in Flight model
- [ ] **HIGH**: `getAirportsByCountry()` — no null check on `a.getCountry()` → NPE risk
- [ ] **MEDIUM**: `.block()` in MVC controllers — reactive+blocking anti-pattern
- [ ] **MEDIUM**: In-memory airport filtering — full list fetched for every filter request
- [ ] **LOW**: `spring.thymeleaf.cache=false` — dev setting in production config

---

## PATTERNS VERIFICATION

Before submitting, confirm these patterns are accurate vs actual code:

```
webflux-mono-pattern.md:
  → Verify: step-by-step chain matches FlightServiceImpl implementation
  → Verify: "No error handling" caveat is accurate (no .onErrorResume anywhere)

dto-wrapper-pattern.md:
  → Verify: all @JsonProperty values match actual DTO annotations
  → Verify: field mapping table is complete and accurate

service-impl-pattern.md:
  → Verify: @RequiredArgsConstructor used (not @Autowired)
  → Verify: @Slf4j is present on all impl classes

controller-view-pattern.md:
  → Verify: .block() is actually called in all controllers
  → Verify: return "template-name" is accurate for each controller
```

---

## SUBMISSION BLOCK

Append this block to END of `knowledge-base/dev-output.md`:

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
DEV AGENT — QUALITY GATE REPORT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date          : [DATE]
Section A     : [X]/7 PASS
Section B     : [X]/7 PASS
Total         : [X]/14 PASS

Issues found  : [N] total
  CRITICAL    : [N] — [list CI-IDs]
  HIGH        : [N] — [list CI-IDs]
  MEDIUM      : [N] — [list CI-IDs]
  LOW         : [N] — [list CI-IDs]

Mandatory issues verified in registry:
  [ ] Hardcoded API key (CRITICAL)
  [ ] Debug log in AirlineServiceImpl (HIGH)
  [ ] airlineName = airlineIata mismatch (HIGH)
  [ ] Silent null on datetime parse (HIGH)
  [ ] NPE risk in getAirportsByCountry (HIGH)
  [ ] .block() anti-pattern (MEDIUM)
  [ ] In-memory filtering (MEDIUM)
  [ ] thymeleaf.cache=false (LOW)

Patterns confirmed/updated: [list]

FAILED criteria : [DQ-XX, ...]
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸  QUALITY GATE — Awaiting APPROVED from human reviewer
   → APPROVED  : Continue pipeline → Tester Agent
   → REVISION: [comment] : Revise and resubmit
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```
