# INTEGRATED TESTING & IMPLEMENTATION PROTOCOL
## Airline Management System
**Version**: 1.0 | **Created**: 2026-04-30
**Applies to**: All phases after Tester Agent APPROVED

---

## OVERVIEW — Pipeline Stage 5: Implementation Sprint

After Tester Agent output is **APPROVED**, the project enters the **Implementation Sprint**:

```
BA APPROVED → SA APPROVED → Dev APPROVED → Tester APPROVED
                                                   │
                                                   ▼
                                       ★ IMPLEMENTATION SPRINT ★
                                         (This protocol applies)
                                                   │
                               ┌───────────────────┼───────────────────┐
                               ▼                   ▼                   ▼
                         Unit Tests           Integration          E2E Tests
                       (JUnit5+Mockito)       (MockMvc)           (Playwright)
```

---

## RULE 1 — Implementation Process (Two Parallel Branches)

### Branch A: Java Unit Tests

**Framework**: JUnit 5 + OkHttp MockWebServer + Reactor StepVerifier + AssertJ

**Strict compliance required**:

1. **Exact constructor** — do NOT guess, must read the Java file before writing a test:

   | Class | Constructor for Tests |
   |-------|-----------------------|
   | `FlightServiceImpl` | `new FlightServiceImpl(webClient)` |
   | `AirlineServiceImpl` | `new AirlineServiceImpl(webClient, new ObjectMapper())` |
   | `AirportServiceImpl` | `new AirportServiceImpl(webClient)` |
   | `CountryServiceImpl` | `new CountryServiceImpl(new AirLabsClient(webClient))` |

   > ⚠️ `@Value`-injected fields (apiKey) will be `null` in unit tests — this is expected.
   > MockWebServer does not validate URL params, it only returns the enqueued response.

2. **MockWebServer setup** — copy EXACTLY from `FlightServiceTest.java`:
   ```java
   @BeforeEach void setUp() throws IOException {
       mockWebServer = new MockWebServer();
       mockWebServer.start();
       WebClient webClient = WebClient.builder()
           .baseUrl(mockWebServer.url("/").toString())
           .build();
       // instantiate service here
   }
   @AfterEach void tearDown() throws IOException { mockWebServer.shutdown(); }
   ```

3. **StepVerifier** — do NOT use `.block()` in test code:
   ```java
   StepVerifier.create(service.method())
       .assertNext(result -> { assertThat(result)...; })
       .verifyComplete();
   ```

4. **Mandatory templates** — use Templates A/B/C/D from `tester-output.md`:
   - Template A: Standard unit test (AirlineServiceImplTest)
   - Template B: Null/error edge cases (AirportServiceImplTest)
   - Template C: HTTP error (401/429/timeout)
   - Template D: Two-step client setup (CountryServiceImplTest)

5. **Correct file paths**:
   ```
   src/test/java/com/airline/service/AirlineServiceImplTest.java
   src/test/java/com/airline/service/AirportServiceImplTest.java
   src/test/java/com/airline/service/CountryServiceImplTest.java
   src/test/java/com/airline/security/SecurityIntegrationTest.java
   ```

---

### Branch B: Playwright E2E Tests

**Framework**: Playwright (TypeScript) — installed via `npm init playwright@latest`

**Selector Strategy** — must scan selectors from actual source code:

| Thymeleaf attribute | HTML output | Playwright selector |
|--------------------|-------------|---------------------|
| `th:if="${error}"` | `class="alert alert-danger"` | `.alert.alert-danger` |
| `th:if="${countries}"` | div rendered | `table.table` |
| `th:each="country : ${countries}"` | `<tr>` rows | `tbody tr` |
| `th:text="${country.name}"` | text content | `tbody tr:nth-child(N) td:nth-child(1)` |
| `name="continent"` on `<select>` | id=`continentSelect` | `select#continentSelect` |
| `name="code"` on `<input>` | id=`codeInput` | `input#codeInput` |

**Mandatory wait strategies**:
```typescript
// Wait for HTTP response from Spring before asserting
await page.waitForResponse(resp => resp.url().includes('/countries') && resp.status() === 200);

// Wait for element visible (no hardcoded sleep)
await page.waitForSelector('table.table');
await expect(page.locator('table.table')).toBeVisible();

// Handle loading state
await page.waitForLoadState('networkidle');
```

**Handle UI errors (401/429/Timeout)**:
```typescript
// Verify error banner is shown (not empty page) when API fails
await expect(page.locator('.alert.alert-danger')).toBeVisible();
await expect(page.locator('.alert.alert-danger')).not.toBeEmpty();
```

**File paths**:
```
e2e/
├── countries.spec.ts
├── flights.spec.ts
├── airports.spec.ts
└── airlines.spec.ts
```

---

## RULE 2 — Additional Quality Gates

### QG-Code (Unit Tests)

Each test file must pass all checks below before STOP for Human Review:

| Check | Criterion |
|-------|-----------|
| **QG-Code-01** | Correct file path: `src/test/java/com/airline/[package]/[Name]Test.java` |
| **QG-Code-02** | Constructor arguments match the actual Java class (no extra/missing args) |
| **QG-Code-03** | `@BeforeEach` starts MockWebServer, `@AfterEach` shuts it down |
| **QG-Code-04** | No `.block()` in test code — `StepVerifier` only |
| **QG-Code-05** | Every test case has: correct name `method_scenario_outcome`, mock JSON enqueue, StepVerifier assertion |
| **QG-Code-06** | Test-scope dependencies (`mockwebserver`, `reactor-test`) are present in `pom.xml` |
| **QG-Code-07** | All TCs from tester-output.md are implemented — none missing, none added outside scope |

### QG-Selector (Playwright E2E)

| Check | Criterion |
|-------|-----------|
| **QG-Sel-01** | All selectors verified against actual HTML template (Thymeleaf → rendered HTML) |
| **QG-Sel-02** | Use `waitForResponse` or `waitForSelector` — no hardcoded `sleep()` or `timeout(N)` |
| **QG-Sel-03** | Error scenario tests present: verify `.alert.alert-danger` when API returns 4xx/5xx |
| **QG-Sel-04** | Filter scenarios: verify URL param after form submit (check `page.url()` contains param) |
| **QG-Sel-05** | Nav links tested: all navbar links navigate to the correct route |

---

## RULE 3 — "No Excess, No Gaps" Principle

### 1:1 Mapping: Business Logic ↔ Test Scenarios

**When analyzing source code**, the agent must create an explicit mapping table:

```markdown
| Business Logic (Java) | Test Scenario (TC-XXX) | Test Type |
|----------------------|----------------------|-----------|
| CountryServiceImpl.getAllCountries() — sorts alphabetically | TC-022 | Unit |
| CountryServiceImpl.getCountriesByCode("VN") — sends ?code= | TC-028 | Unit |
| CountryController — validates code length 2-3 | TC-028/029 | Unit |
| countries.html — continent dropdown | E2E-countries-02 | Playwright |
| countries.html — error banner th:if="${error}" | E2E-countries-03 | Playwright |
```

**Invariant rules**:
- Every `if/else` branch in Java → minimum 2 test cases (true path + false path)
- Every `@RequestParam` filter → minimum 1 unit test + 1 Playwright test
- Every nullable field in a template → minimum 1 test case with null value
- Every CI-XXX issue from dev-output → minimum 1 regression test

### File Impact List

Before implementing, list ALL affected files:

```markdown
## FILES TO CREATE (do not yet exist):
- src/test/java/com/airline/service/AirlineServiceImplTest.java
- src/test/java/com/airline/service/AirportServiceImplTest.java
- src/test/java/com/airline/service/CountryServiceImplTest.java
- src/test/java/com/airline/security/SecurityIntegrationTest.java
- e2e/countries.spec.ts
- e2e/flights.spec.ts
- e2e/airports.spec.ts

## FILES TO MODIFY (exist, will change):
- src/test/java/com/airline/service/FlightServiceTest.java → add TC-010 to TC-015
- pom.xml → add JaCoCo plugin

## FILES NOT TOUCHED:
- All src/main/ files (already implemented by Dev Agent)
- All .claude/ docs except PIPELINE_STATUS.md
```

---

## RULE 4 — Human-In-The-Loop

### STOP Protocol

**Mandatory STOP after generating EACH file for Human Review**:

```
[Agent generates File N]
    │
    ▼
[STOP — Display to Human]:
  "✅ Generated: [FileName]
   📋 TC Coverage: [TC-XXX, TC-YYY, TC-ZZZ]
   🔍 QG-Code checks: [list pass/fail]
   ⏸ Awaiting confirmation before next file.
   → Type 'IMPLEMENTED' to confirm and proceed to next file
   → Type 'REVISION: [comment]' to request changes"
    │
    ▼
[Human confirms]
    │
    ▼
[Proceed to File N+1]
```

### "IMPLEMENTED" Signal

When Human types **IMPLEMENTED** after each file:
- Mark file as `✅ IMPLEMENTED` in implementation tracking
- Proceed to the next file in the batch
- Do NOT skip ahead to generate all remaining files

### Implementation Tracking Format

Append to `PIPELINE_STATUS.md` after each confirmation:

```markdown
| File | TC Coverage | QG-Code | Status |
|------|------------|---------|--------|
| AirlineServiceImplTest.java | TC-001,002,003 | 7/7 | ✅ IMPLEMENTED |
| AirportServiceImplTest.java | TC-004..009 | 7/7 | ⏸ AWAITING |
```

---

## IMPLEMENTATION BATCHES — Ordered Execution Plan

### Phase 1: Unit Tests (Java) — 5 Files

| # | File | Template | TC Coverage | Priority |
|---|------|---------|------------|---------|
| 1 | `AirlineServiceImplTest.java` | Template A | TC-001, 002, 003, 017 | P1 |
| 2 | `AirportServiceImplTest.java` | Template B | TC-004, 005, 006, 007, 008, 009 | P1 |
| 3 | `FlightServiceTest.java` (extend) | Existing | TC-010, 011, 012, 013, 014, 015, 016 | P1 |
| 4 | `CountryServiceImplTest.java` | Template D | TC-022, 023, 024, 025, 026, 027, 028, 029, 030, 031 | P1 |
| 5 | `SecurityIntegrationTest.java` | MockMvc | TC-020, 021 | P2 |

**STOP after each file.**

### Phase 2: E2E Tests (Playwright) — 4 Files

| # | File | Routes Tested | TC Mapping |
|---|------|--------------|-----------|
| 6 | `countries.spec.ts` | `/countries`, `?continent=`, `?code=` | E2E of US-006/007/008 |
| 7 | `flights.spec.ts` | `/flights/search?dep_iata=` | E2E of US-001 |
| 8 | `airports.spec.ts` | `/airports?name=`, `?country=` | E2E of US-003/004/005 |
| 9 | `airlines.spec.ts` | `/airlines` | E2E of US-002 |

**STOP after each file.**

**Total: 9 files × STOP = 9 Human Review checkpoints**

---

## QG SCORING THRESHOLDS

```
Unit Test File (per file):
  QG-Code: 7/7 PASS → SUBMIT for Human Review
  QG-Code: 5-6/7   → SUBMIT with WARNING
  QG-Code: < 5/7   → REVISE, do not submit

Playwright File (per file):
  QG-Sel: 5/5 PASS → SUBMIT for Human Review
  QG-Sel: 4/5      → SUBMIT with WARNING
  QG-Sel: < 4/5    → REVISE, do not submit
```
