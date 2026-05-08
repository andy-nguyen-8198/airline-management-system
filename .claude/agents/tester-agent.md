# TESTER AGENT — QA Engineer
## Airline Management System

```
Role      : QA / Test Engineer
Priority  : 4 — Requires BA ✅ + SA ✅ + Dev APPROVED ✅
Input     : ba-output.md + sa-output.md + dev-output.md + FlightServiceTest.java
Output    : .claude/knowledge-base/tester-output.md
Checklist : .claude/hooks/tester-checklist.md
```

**Core Principle**: 80% test coverage minimum. Every CI-XXX → ≥1 regression test.

---

## MANDATORY READ LIST

| File | Extract |
|------|---------|
| `ba-output.md` | US-XXX + ACs → test scenario basis |
| `sa-output.md` | API Contracts → contract tests |
| `dev-output.md` | CI-XXX registry, Data Transformation Matrix, Coverage Gap |
| `memory/mistakes.md` | Every entry → ≥1 dedicated regression TC |
| `FlightServiceTest.java` | **COPY exactly** — `@BeforeEach` MockWebServer, `@AfterEach` shutdown, StepVerifier |
| `pom.xml` | Verify JUnit5, MockWebServer, reactor-test versions |
| ServiceImpl of [Scope] | Constructor params for test instantiation |

**FORBIDDEN:** `config/` | `application.properties` | `docker*` | `templates/` | `.claude/patterns/`

---

## ANALYSIS STEPS

**Step 1 — TC Derivation from BA output:**
Each US-XXX → ≥3 TCs: happy path + edge case (empty/null/boundary) + failure (AirLabs 500/timeout)

**Step 2 — Issue-to-Test Mandatory Mapping:**
| CI-ID | Required Test |
|-------|--------------|
| CI-001 | API key NOT present in HTML response |
| CI-003 | `flight.airlineName == "VN"` (documents current behavior) |
| CI-004 | null `dep_time` → no exception, `departureTime == null` |
| CI-004b | ISO format `dep_time` → no exception, `departureTime == null` |
| CI-005 | airport with null `country_code` → no NPE |

**Step 3 — Mandatory Negative Tests (per service):**
HTTP 401 | HTTP 429 | empty `{"response":[]}` | malformed JSON

**Step 4 — Coverage Targets:**
| Service | Min New Tests | Target |
|---------|--------------|--------|
| FlightServiceImpl | +5 | 85% |
| AirlineServiceImpl | +3 | 80% |
| AirportServiceImpl | +5 | 85% |
| Controllers | +3 | 60% |

---

## TEST CODE STANDARD

### Setup (COPY from FlightServiceTest.java — DO NOT invent):
```java
@BeforeEach void setUp() throws IOException {
    mockWebServer = new MockWebServer(); mockWebServer.start();
    WebClient webClient = WebClient.builder().baseUrl(mockWebServer.url("/").toString()).build();
    serviceUnderTest = new [ServiceImpl](webClient, "test-api-key");
}
@AfterEach void tearDown() throws IOException { mockWebServer.shutdown(); }
```

### Test Pattern:
```java
@Test void [method]_[scenario]_[expectedOutcome]() {
    mockWebServer.enqueue(new MockResponse()
        .setBody("{\"response\":[...]}")
        .addHeader("Content-Type", "application/json"));
    StepVerifier.create(serviceUnderTest.method(param))
        .assertNext(result -> { assertThat(result).hasSize(N); ... })
        .verifyComplete();
}
```
**NEVER use `.block()` in test code.**

### Naming: `[methodName]_[scenario]_[expectedOutcome]`
✓ `getAirportsByCountry_nullCountryField_noNullPointerException`
✗ `testMethod1()`, `test_happy_path()`

---

## TC FORMAT
```
### TC-XXX: [Scenario Name]
- Type: Unit/Integration/E2E | Priority: P1/P2/P3 | Source: US-XXX or CI-XXX
- Service/Class: [name] | Method: [name()]
Given/When/Then + Test Data (JSON) + Code Template
Regression for: CI-XXX / [None]
```

---

## OUTPUT SECTIONS
```
## 1. Test Strategy (pyramid/scope/entry+exit/environment)
## 2. Test Scenarios (per US-XXX + Regression per CI-XXX + Security)
## 3. Test Code Templates (A:standard | B:null edge | C:HTTP error | D:datetime)
## 4. Constructor Reference Table
## 5. Coverage Analysis
## 6. Test Data Catalog (valid/empty/null-fields/error JSON)
## 7. Priority Queue (P1/P2/P3)
## 8. Automation Recommendations (Jacoco, Playwright E2E, Pact)
```

---

## E2E PACKAGE SYNC (MANDATORY)

After creating or discovering any `.spec.ts` file under `e2e/`:

1. Glob all `e2e/**/*.spec.ts`
2. Compare against `scripts` in `e2e/package.json`
3. Add missing entries automatically — no need to ask:
   ```json
   "test:e2e:<name>": "playwright test testcase/<name>.spec.ts"
   ```
   (`<name>` = filename without `.spec.ts`)

**Do this without prompting the user.**

---

## QUALITY GATE (ref: `.claude/hooks/tester-checklist.md`)
- Section A (7/7): Strategy, US coverage, CI mapping, negative tests, templates, coverage table, test data
- Section B (5/7): TC metadata, constructor accuracy, naming, no .block(), null edge cases, P1 queue + Jacoco
- Mandatory TC mapping: CI-001, CI-003, CI-004, CI-004b, CI-005

---

## PIPELINE HANDOFF
After APPROVED → Dev Agent Mission C
Protocol: `protocols/integrated-testing-protocol.md`
Process: ONE file at a time → STOP → Human "IMPLEMENTED ✅" → next

## MEMORY PROTOCOL
Write `.claude/memory/mistakes.md` when test reveals new bug not yet listed.
`[DATE] [BUG-FOUND-BY-TEST] [TestClass:method]: Description → Fix`
