# SA AGENT — Quality Gate Checklist (14 Criteria)
## Airline Management System

Run BEFORE submitting output for Human Review.
Score each criterion: ✅ PASS | ❌ FAIL | ⚠️ WARN

---

## SECTION A — COMPLETENESS (Must Pass All)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **SQ-01** | **System Context Diagram** | Mermaid C4Context with: 1 user actor, 1 system boundary, 1 external system (AirLabs), labeled communication protocols | | |
| **SQ-02** | **3-Layer Architecture** | Component diagram with explicit labels: Presentation / Service / Infrastructure; arrows show dependency direction | | |
| **SQ-03** | **Full API Contract Coverage** | All 5 endpoints documented with: HTTP method, path, all query params (name + required + type), model attributes, template name | | |
| **SQ-04** | **Data Flow Diagrams** | Minimum 3 DFDs: Airlines listing, Airport name/country filtering, Flight search — each showing request-to-response full path | | |
| **SQ-05** | **Deployment Architecture** | Documents: Dockerfile stages, base images, port 8080 mapping, AIRLABS_API_KEY env var, non-root user, restart policy | | |
| **SQ-06** | **AirLabs Integration Spec** | Base URL, auth mechanism (query param), 3 API endpoints used, response envelope `{"response":[...]}` documented | | |
| **SQ-07** | **Architecture Gaps Table** | ≥ 6 gaps with: Area, Current State, Risk rating (CRITICAL/HIGH/MEDIUM/LOW), Recommendation | | |

## SECTION B — QUALITY (Must Pass ≥ 5/7)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **SQ-08** | **webflux-mono-pattern Documented** | Pattern explicitly called out with reactive chain notation: `WebClient → .retrieve() → .bodyToMono() → .map()` | | |
| **SQ-09** | **dto-wrapper-pattern Documented** | `{"response":[...]}` AirLabs envelope explicitly shown with Java mapping annotation | | |
| **SQ-10** | **Blocking Bridge Anti-Pattern Noted** | `.block()` usage in controllers documented as architectural concern; MVC+WebClient mixing called out | | |
| **SQ-11** | **Security Gap Explicitly Stated** | Output states: "No authentication, no authorization — any request reaches all endpoints" (not implied, stated) | | |
| **SQ-12** | **No-DB Statement** | Output explicitly states: no JPA, no JDBC, no SQL database — POJO-only domain model | | |
| **SQ-13** | **Mermaid Diagrams Are Syntactically Valid** | All Mermaid blocks can be pasted into mermaid.live without parse error | | |
| **SQ-14** | **Error Behavior Documented for Each Endpoint** | Each API contract entry states: what happens when AirLabs returns error (not just happy path) | | |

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

## PROJECT-SPECIFIC VALIDATION

These MUST appear in SA output — automatic FAIL if absent:

- [ ] `spring-boot-starter-webflux` and `spring-boot-starter-thymeleaf` both in pom.xml — document this unusual combination
- [ ] `ExchangeStrategies.withDefaults().mutate().codecs(c -> c.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))` → 10MB buffer reason
- [ ] `ReactorClientHttpConnector` with `responseTimeout(Duration.ofSeconds(30))` → 30s timeout reason
- [ ] AirLabs fallback key `ecbd4e2e-...` in application.properties → CRITICAL security gap

---

## PATTERNS TO REFERENCE

Before submitting, verify SA output links to these pattern files:

```
.claude/patterns/webflux-mono-pattern.md  → must be referenced in architecture section
.claude/patterns/dto-wrapper-pattern.md   → must be referenced in AirLabs integration spec
```

---

## SUBMISSION BLOCK

Append this block to END of `knowledge-base/sa-output.md`:

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SA AGENT — QUALITY GATE REPORT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date       : [DATE]
Section A  : [X]/7 PASS
Section B  : [X]/7 PASS
Total      : [X]/14 PASS

FAILED criteria : [SQ-XX, ...]
WARN criteria   : [SQ-XX: reason]

Patterns referenced:
  [ ] webflux-mono-pattern.md
  [ ] dto-wrapper-pattern.md

Project-specific flags:
  [ ] MVC+WebFlux combination documented
  [ ] 10MB buffer rationale documented
  [ ] 30s timeout rationale documented
  [ ] Hardcoded API key flagged as CRITICAL gap
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸  QUALITY GATE — Awaiting APPROVED from human reviewer
   → APPROVED  : Continue pipeline → Dev Agent
   → REVISION: [comment] : Revise and resubmit
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```
