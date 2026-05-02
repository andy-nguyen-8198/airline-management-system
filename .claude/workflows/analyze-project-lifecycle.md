# WORKFLOW: Analyze Project Lifecycle
## Airline Management System — SDLC Knowledge Base Pipeline

---

## OVERVIEW

A 4-step process that converts raw source code into a structured Knowledge Base ready for SDLC automation. Each step has a strict Quality Gate — no step may be skipped.

```
SOURCE CODE
    │
    ▼
┌──────────────────────────────────────────────────────────────────┐
│  STEP 1 — BA AGENT                                               │
│  Input : controllers/, services/, templates/, README.md          │
│  Output: User Stories, Business Rules, Acceptance Criteria        │
│  Gate  : 14 criteria — BLOCK if score < 12/14                    │
└──────────────────┬───────────────────────────────────────────────┘
                   │ ⏸ Human APPROVED
                   ▼
┌──────────────────────────────────────────────────────────────────┐
│  STEP 2 — SA AGENT                                               │
│  Input : ba-output.md + config/, model/, dto/, pom.xml           │
│  Output: Architecture, Data Flow, API Contracts, ERD             │
│  Gate  : 14 criteria — BLOCK if score < 12/14                    │
└──────────────────┬───────────────────────────────────────────────┘
                   │ ⏸ Human APPROVED
                   ▼
┌──────────────────────────────────────────────────────────────────┐
│  STEP 3 — DEV AGENT                                              │
│  Input : ba+sa outputs + service/impl/, dto/, WebClientConfig    │
│  Output: Logic Breakdown, Data Transform Matrix, Issues Registry  │
│  Gate  : 14 criteria — BLOCK if score < 12/14                    │
└──────────────────┬───────────────────────────────────────────────┘
                   │ ⏸ Human APPROVED
                   ▼
┌──────────────────────────────────────────────────────────────────┐
│  STEP 4 — TESTER AGENT                                           │
│  Input : ba+sa+dev outputs + existing FlightServiceTest.java     │
│  Output: Test Plan, 20+ Test Scenarios, Code Templates           │
│  Gate  : 14 criteria — BLOCK if score < 12/14                    │
└──────────────────┬───────────────────────────────────────────────┘
                   │ ⏸ Human APPROVED
                   ▼
          KNOWLEDGE BASE COMPLETE
```

---

## STEP 1 — BA AGENT

### Trigger
```
Human types: RUN BA
```

### Pre-conditions
- None (first step)

### Mandatory Read List

| Priority | File | Purpose |
|---------|------|---------|
| MUST | `src/main/java/com/airline/controller/AirlineController.java` | Feature: Home + Airlines listing |
| MUST | `src/main/java/com/airline/controller/AirportController.java` | Feature: Airports + filtering |
| MUST | `src/main/java/com/airline/controller/FlightController.java` | Feature: Flight search |
| MUST | `src/main/java/com/airline/service/FlightService.java` | Business interface contract |
| MUST | `src/main/java/com/airline/service/AirportService.java` | Business interface contract |
| MUST | `src/main/resources/templates/` | UI flows, user interaction points |
| SHOULD | `README.md` | Project intent and description |
| SHOULD | `src/main/java/com/airline/model/Flight.java` | Domain entity shape |
| SHOULD | `src/main/java/com/airline/model/Airport.java` | Domain entity shape |

### Forbidden Reads (BA must NOT read to stay business-focused)
- `src/main/java/com/airline/service/impl/` — implementation details
- `src/main/java/com/airline/model/dto/` — technical DTOs
- `src/main/java/com/airline/config/` — infrastructure config

### Deliverables
1. **Actors table** — who uses the system
2. **Feature matrix** — feature ID, name, priority, description
3. **User Stories** — `US-001` to `US-00N` with Given/When/Then ACs
4. **Business Rules** — `BR-001` to `BR-00N` with enforcement column
5. **External Dependency spec** — AirLabs: URL, auth method, endpoints, constraints
6. **Known Limitations** — current system boundaries

### Quality Gate: 14/14 criteria → see `hooks/ba-checklist.md`

### On APPROVED
- Set `ba-output.md` status → `APPROVED`
- Unlock SA Agent

---

## STEP 2 — SA AGENT

### Trigger
```
Human types: APPROVED  (after BA QG review)
            or: RUN SA   (if BA already APPROVED)
```

### Pre-conditions
- `knowledge-base/ba-output.md` status = APPROVED ✅

### Mandatory Read List

| Priority | File | Purpose |
|---------|------|---------|
| MUST | `.claude/knowledge-base/ba-output.md` | Business context (prerequisite) |
| MUST | `src/main/java/com/airline/config/WebClientConfig.java` | Infrastructure: HTTP client, buffer, timeout |
| MUST | `src/main/java/com/airline/model/dto/FlightDto.java` | DTO shape → infer AirLabs API response structure |
| MUST | `src/main/java/com/airline/model/dto/AirportDto.java` | DTO shape |
| MUST | `src/main/java/com/airline/model/dto/AirlineDto.java` | DTO shape |
| MUST | `pom.xml` | Tech stack, Spring Boot version, all dependencies |
| MUST | `docker-compose.yml` | Deployment topology |
| MUST | `Dockerfile` | Build + runtime stages |
| MUST | `src/main/resources/application.properties` | Runtime config, env vars |
| SHOULD | `src/main/java/com/airline/service/impl/` | Confirm actual API call paths |
| SHOULD | `vercel.json` | Alternate deployment config |

### Deliverables
1. **System Context diagram** (Mermaid C4Context)
2. **Component architecture** (Mermaid graph with 3-layer annotation)
3. **Data Flow diagrams** — at minimum: Airlines listing, Airport filtering, Flight search
4. **API Contracts** — all 5 endpoints: method, path, params, model, error
5. **Deployment topology** — Docker stages, ports, env vars, restart policy
6. **Domain Model** (Mermaid classDiagram — no DB, POJO-only)
7. **Architecture Gaps** — table with risk rating and recommendation

### Key Architecture Patterns to Document
- **webflux-mono-pattern**: `WebClient → Mono<List<T>>` chain (see `.claude/patterns/webflux-mono-pattern.md`)
- **dto-wrapper-pattern**: `{"response":[...]}` AirLabs envelope (see `.claude/patterns/dto-wrapper-pattern.md`)
- **Blocking bridge**: `.block()` in MVC controllers converting Mono → synchronous

### Quality Gate: 14/14 criteria → see `hooks/sa-checklist.md`

### On APPROVED
- Set `sa-output.md` status → `APPROVED`
- Save any new architectural patterns to `.claude/patterns/`
- Unlock Dev Agent

---

## STEP 3 — DEV AGENT

### Trigger
```
Human types: APPROVED  (after SA QG review)
            or: RUN DEV  (if SA already APPROVED)
```

### Pre-conditions
- `knowledge-base/ba-output.md` status = APPROVED ✅
- `knowledge-base/sa-output.md` status = APPROVED ✅

### Mandatory Read List

| Priority | File | Purpose |
|---------|------|---------|
| MUST | `.claude/knowledge-base/ba-output.md` | Business rules to validate against |
| MUST | `.claude/knowledge-base/sa-output.md` | Architecture context |
| MUST | `src/main/java/com/airline/service/impl/FlightServiceImpl.java` | Core logic: reactive chain, conversion, datetime parse |
| MUST | `src/main/java/com/airline/service/impl/AirlineServiceImpl.java` | Core logic: debug log issue |
| MUST | `src/main/java/com/airline/service/impl/AirportServiceImpl.java` | Core logic: in-memory filter, NPE risk |
| MUST | `src/main/java/com/airline/model/dto/FlightDto.java` | JSON→DTO mapping (webflux-mono chain input) |
| MUST | `src/main/java/com/airline/model/dto/AirportDto.java` | JSON→DTO mapping |
| MUST | `src/main/java/com/airline/model/dto/AirlineDto.java` | JSON→DTO mapping |
| MUST | `src/main/java/com/airline/config/WebClientConfig.java` | Buffer size rationale, timeout config |
| MUST | `src/main/resources/application.properties` | Hardcoded key check, dev settings |
| MUST | `src/test/java/com/airline/service/FlightServiceTest.java` | Existing test coverage baseline |
| SHOULD | `src/main/java/com/airline/controller/` | `.block()` usage, null handling |

### Deliverables
1. **Service Logic Analysis** — step-by-step reactive chain for each service (follow webflux-mono-pattern format)
2. **Data Transformation Matrix** — JSON field → DTO field → Model field for all 3 entities
3. **Configuration Analysis** — each property with rationale
4. **Code Issues Registry** — table: ID, Severity, Location, Description, Recommendation
5. **Test Coverage Analysis** — existing tests vs required, gap estimate
6. **Patterns Extracted** — reference to `.claude/patterns/` files

### Reactive Chain Documentation Standard

```
Step N: [operator]([args])
        → [what it does]
        → [input type] → [output type]
        ⚠️ [caveat if any]
```

### Quality Gate: 14/14 criteria → see `hooks/dev-checklist.md`

### On APPROVED
- Set `dev-output.md` status → `APPROVED`
- Write all issues to `.claude/memory/mistakes.md`
- Save confirmed patterns to `.claude/patterns/`
- Unlock Tester Agent

---

## STEP 4 — TESTER AGENT

### Trigger
```
Human types: APPROVED  (after Dev QG review)
            or: RUN TESTER  (if Dev already APPROVED)
```

### Pre-conditions
- `knowledge-base/ba-output.md` status = APPROVED ✅
- `knowledge-base/sa-output.md` status = APPROVED ✅
- `knowledge-base/dev-output.md` status = APPROVED ✅

### Mandatory Read List

| Priority | File | Purpose |
|---------|------|---------|
| MUST | `.claude/knowledge-base/ba-output.md` | User Stories → derive test scenarios |
| MUST | `.claude/knowledge-base/sa-output.md` | API Contracts → derive contract tests |
| MUST | `.claude/knowledge-base/dev-output.md` | Issues Registry → derive regression tests |
| MUST | `src/test/java/com/airline/service/FlightServiceTest.java` | Existing pattern to follow |
| MUST | `.claude/memory/mistakes.md` | Known bugs to cover with tests |
| SHOULD | `src/main/java/com/airline/service/impl/` | Understand code under test |
| SHOULD | `pom.xml` | Verify test dependencies: JUnit5, MockWebServer, StepVerifier |

### Deliverables
1. **Test Strategy** — pyramid, scope, entry/exit criteria, environment
2. **Test Scenarios** — `TC-001` to `TC-0NN`, each with: Type, Priority, Given/When/Then, Test Data
3. **Test Code Templates** — actual compilable Java using `MockWebServer + StepVerifier` pattern
4. **Coverage Analysis** — table: service/class, current %, target %, new tests needed
5. **Test Data Catalog** — sample data for Airlines, Airports, Flights
6. **Automation Recommendations** — priority queue for test implementation

### Test Code Standard
All test templates MUST follow this pattern from `FlightServiceTest.java`:
```java
@BeforeEach → start MockWebServer, build WebClient with mock URL
@AfterEach  → shutdown MockWebServer
@Test       → enqueue MockResponse → call service → StepVerifier.create().assertNext().verifyComplete()
```

### Quality Gate: 14/14 criteria → see `hooks/tester-checklist.md`

### On APPROVED
- Set `tester-output.md` status → `APPROVED`
- Update `PIPELINE_STATUS.md` → all agents APPROVED
- Knowledge Base is COMPLETE

---

## QUALITY GATE PROTOCOL (All Steps)

### Layer 1 — Agent Self-Assessment

```
BEFORE SUBMITTING OUTPUT, agent MUST:

1. Open its checklist file from hooks/
2. Evaluate each criterion: PASS ✅ or FAIL ❌
3. Compute score: X/14
4. If score < 12/14 → REVISE OUTPUT (do not submit)
5. If score ≥ 12/14 → append QG report to output file
```

### Layer 2 — Human Review Gate

Agent output MUST end with:
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
QUALITY GATE REPORT
Agent  : [BA/SA/Dev/Tester]
Score  : [X]/14 PASS
Issues : [list of FAILed criteria]
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸  Awaiting APPROVED from human reviewer
    → Type APPROVED to continue pipeline
    → Type REVISION: [comment] to request changes
```

### Revision Protocol

```
Human: REVISION: Flight search result should also show airline full name

Agent response:
  1. Acknowledge the revision
  2. Re-read relevant source files
  3. Update output section(s)
  4. Re-run QG checklist
  5. Resubmit with updated QG report
```

---

## PIPELINE INTEGRITY RULES

1. **No skipping**: SA cannot run before BA is APPROVED
2. **No partial APPROVED**: Entire agent output must be reviewed — not section-by-section
3. **No retroactive edits**: Once APPROVED, an output file is frozen. Changes require explicit `REVISION` command
4. **Patterns must be saved**: Any new code pattern discovered = new file in `.claude/patterns/`
5. **Mistakes must be logged**: Any bug/ambiguity discovered = entry in `.claude/memory/mistakes.md`

---

## PIPELINE STATE MACHINE

```
IDLE
  │ RUN BA
  ▼
BA_IN_PROGRESS
  │ Agent submits → QG self-check
  ▼
BA_QG_REVIEW  ←──── REVISION ──── [retry]
  │ APPROVED
  ▼
SA_IN_PROGRESS
  │ Agent submits → QG self-check
  ▼
SA_QG_REVIEW  ←──── REVISION ──── [retry]
  │ APPROVED
  ▼
DEV_IN_PROGRESS
  │ Agent submits → QG self-check
  ▼
DEV_QG_REVIEW  ←──── REVISION ──── [retry]
  │ APPROVED
  ▼
TESTER_IN_PROGRESS
  │ Agent submits → QG self-check
  ▼
TESTER_QG_REVIEW  ←──── REVISION ──── [retry]
  │ APPROVED
  ▼
COMPLETE  →  Knowledge Base ready for SDLC use
```
