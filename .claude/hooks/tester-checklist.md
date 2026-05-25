# TESTER AGENT — Quality Gate Checklist (14 Criteria)
## Airline Management System

Run BEFORE submitting output for Human Review.
Score each criterion: ✅ PASS | ❌ FAIL | ⚠️ WARN

---

## SECTION A — COMPLETENESS (Must Pass All)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **TQ-01** | **Test Strategy Completeness** | Contains: pyramid (Unit/Integration/E2E), in-scope/out-of-scope list, entry criteria, exit criteria (80% coverage), test environment spec | | |
| **TQ-02** | **User Story Coverage** | ≥ 3 TCs per User Story (5 US × 3 min = 15 TCs); each US must have ≥ 1 happy path AND ≥ 1 failure path TC | | |
| **TQ-03** | **Issues Registry Coverage** | Every CI-XXX from dev-output.md has ≥ 1 regression test TC; mandatory: CI-003, CI-004, CI-005 each have dedicated TC | | |
| **TQ-04** | **Negative Test Coverage** | ≥ 4 negative TCs covering: HTTP 401 (invalid key), HTTP 429 (rate limit), timeout, malformed JSON response | | |
| **TQ-05** | **Test Code Template Quality** | ≥ 3 compilable Java templates using `MockWebServer + StepVerifier` — pattern from `FlightServiceTest.java`; no placeholder `TODO` or `...` in critical logic | | |
| **TQ-06** | **Coverage Gap Analysis** | Table per service: current line coverage %, target %, number of new tests needed; overall gap summarized | | |
| **TQ-07** | **Test Data Catalog** | Sample data for: ≥ 3 airlines, ≥ 4 airports (incl. 1 with null country_code), ≥ 2 flights (incl. 1 with null dep_time); valid + invalid datetime strings | | |

## SECTION B — QUALITY (Must Pass ≥ 5/7)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **TQ-08** | **TC Numbering and Metadata** | All TCs have: TC-XXX ID, Type (Unit/Integration/E2E), Priority (P1/P2/P3), Source (US-XXX or CI-XXX) | | |
| **TQ-09** | **AirlineService Test Coverage** | ≥ 3 TCs for AirlineServiceImpl (currently 0 tests) — must include: happy path, empty response, error propagation | | |
| **TQ-10** | **AirportService Test Coverage** | ≥ 5 TCs for AirportServiceImpl (currently 0 tests) — must include: getByName, getByCountry, null country NPE guard, empty result, all airports | | |
| **TQ-11** | **Security Test Scenarios** | ≥ 2 security TCs: (1) verify API key NOT in HTML response, (2) document no-auth baseline (200 OK without credentials) | | |
| **TQ-12** | **Test Naming Convention** | All test method names follow: `[methodName]_[scenario]_[expectedOutcome]` — no vague names like `testMethod1()` | | |
| **TQ-13** | **StepVerifier Pattern Consistency** | All reactive tests use `StepVerifier.create().assertNext().verifyComplete()` — no `block()` in test code | | |
| **TQ-14** | **P1 Priority Queue** | P1 tests explicitly listed in priority queue; Jacoco and AirlineServiceTest mentioned in automation recommendations | | |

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

## MANDATORY TC MAPPING — Auto-FAIL if Missing

Every issue from dev-output.md must have at least 1 test:

| CI-ID | Issue | Required TC | Status |
|-------|-------|------------|--------|
| CI-001 | Hardcoded API key | TC: verify API key not in HTML response | [ ] |
| CI-003 | airlineName stores IATA code | TC: assert `flight.airlineName == "VN"` (documents current behavior) | [ ] |
| CI-004 | Silent null on datetime parse | TC: null dep_time → no exception, departureTime == null | [ ] |
| CI-004b | Wrong format datetime | TC: ISO format dep_time → no exception, departureTime == null | [ ] |
| CI-005 | NPE in getAirportsByCountry | TC: airport with null country_code → no NPE | [ ] |

---

## TEST TEMPLATE VERIFICATION

Before submitting, verify each template:

```
Template A — Standard Unit Test:
  [ ] Uses MockWebServer (not @MockBean or Mockito)
  [ ] @BeforeEach starts server; @AfterEach shuts down
  [ ] WebClient.builder().baseUrl(mockWebServer.url("/"))
  [ ] Service instantiated with mock WebClient + "test-api-key"
  [ ] StepVerifier used (no .block() in test code)

Template B — Null/Error Edge Case:
  [ ] Mock JSON contains null field (e.g., "dep_time": null)
  [ ] Assertion: field is null (not exception)
  [ ] No assertThrows for null — this should NOT throw

Template C — HTTP Error:
  [ ] mockWebServer.enqueue(new MockResponse().setResponseCode(401))
  [ ] StepVerifier.expectError() used
  [ ] Specific exception type documented if known
```

---

## COVERAGE TARGETS TO VERIFY

| Service | Current (est.) | Required | Min New Tests |
|---------|---------------|---------|---------------|
| FlightServiceImpl | ~40% | 85% | +5 TCs |
| AirlineServiceImpl | 0% | 80% | +3 TCs |
| AirportServiceImpl | 0% | 85% | +5 TCs |
| Controllers | 0% | 60% | +3 TCs |
| **Overall** | **~8%** | **80%** | **+16 TCs** |

---

## SUBMISSION BLOCK

Append this block to END of `knowledge-base/tester-output.md`:

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
TESTER AGENT — QUALITY GATE REPORT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date              : [DATE]
Section A         : [X]/7 PASS
Section B         : [X]/7 PASS
Total             : [X]/14 PASS

Test Scenarios    : [N] total
  P1 (must-have) : [N]
  P2 (important) : [N]
  P3 (nice-to-have): [N]

Coverage target   : 80% (≈ [N] new tests needed)

Mandatory CI mappings:
  [ ] CI-001: API key not in HTML
  [ ] CI-003: airlineName = IATA code
  [ ] CI-004: null datetime no exception
  [ ] CI-004b: wrong format no exception
  [ ] CI-005: null country no NPE

Templates verified:
  [ ] Template A (standard) — compilable
  [ ] Template B (null edge) — compilable
  [ ] Template C (HTTP error) — compilable

FAILED criteria : [TQ-XX, ...]
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸  QUALITY GATE — Awaiting APPROVED from human reviewer
   → APPROVED  : Pipeline COMPLETE — Knowledge Base ready
   → REVISION: [comment] : Revise and resubmit
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```
