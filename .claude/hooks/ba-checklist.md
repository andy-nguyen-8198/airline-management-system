# BA AGENT — Quality Gate Checklist (14 Criteria)
## Airline Management System

Run BEFORE submitting output for Human Review.
Score each criterion: ✅ PASS | ❌ FAIL | ⚠️ WARN

---

## SECTION A — COMPLETENESS (Must Pass All)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **BQ-01** | **Actor Identification** | ≥ 2 actors identified (human user + external system) | | |
| **BQ-02** | **Feature Coverage** | 1 User Story per endpoint (5 endpoints = 5 US minimum) | | |
| **BQ-03** | **Acceptance Criteria Volume** | ≥ 3 ACs per User Story, including 1 failure-path AC | | |
| **BQ-04** | **Business Rules** | ≥ 6 rules; each has Source column indicating where enforced | | |
| **BQ-05** | **External Dependency Spec** | AirLabs documented: base URL, auth method, 3 endpoints used, rate limit caveat | | |
| **BQ-06** | **Known Limitations** | ≥ 5 limitations; each has Business Impact column | | |
| **BQ-07** | **UI Flow Documentation** | Search filter interactions documented for airports (name + country params) | | |

## SECTION B — QUALITY (Must Pass ≥ 5/7)

| ID | Criterion | Expected | Result | Comment |
|----|-----------|---------|--------|---------|
| **BQ-08** | **No Technical Jargon** | Zero occurrences of: WebClient, Mono, .block(), Spring, DTO, @Controller, HTTP 200 in User Story prose | | |
| **BQ-09** | **Given/When/Then Format** | All ACs use this exact format; no ACs written as plain bullets | | |
| **BQ-10** | **Failure Path Coverage** | Every User Story has ≥ 1 AC describing what happens when AirLabs API fails | | |
| **BQ-11** | **Business Rule Classification** | Each BR has Type column: Mandatory / Optional / Constraint | | |
| **BQ-12** | **Flight Search Limitation Documented** | Explicitly states: search limited to departure IATA only; no arrival, date, or airline filter | | |
| **BQ-13** | **No Database Assumption** | Output does NOT imply persistent storage exists; acknowledges stateless architecture | | |
| **BQ-14** | **Cross-Reference Accuracy** | Feature matrix endpoint paths match actual controller `@GetMapping` values exactly | | |

---

## SCORING RULES

```
Section A: 7 criteria — ALL must pass (minimum 7/7)
Section B: 7 criteria — minimum 5/7 must pass

TOTAL SCORE BANDS:
  12-14 PASS ✅  → SUBMIT for Human Review
  10-11 PASS ⚠️  → SUBMIT with WARNING block listing failed items
   < 10 PASS ❌  → REVISE OUTPUT — do not submit
```

---

## KNOWN ISSUES TO FLAG (project-specific)

The following items MUST appear in BA output — failure = automatic BQ-12/BQ-13 FAIL:

- [ ] Flight search: only `departureIata` supported — no arrival, date, airline filters
- [ ] No user authentication — any browser can access all pages
- [ ] No data persistence — all data fetched live from AirLabs on each page load
- [ ] Airport filtering is client-side (fetches all → filters locally) — performance implication

---

## SUBMISSION BLOCK

Append this block to the END of `knowledge-base/ba-output.md` before submitting:

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
BA AGENT — QUALITY GATE REPORT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date       : [DATE]
Section A  : [X]/7 PASS
Section B  : [X]/7 PASS
Total      : [X]/14 PASS

FAILED criteria : [BQ-XX, BQ-XX, ...]
WARN criteria   : [BQ-XX: reason]

Mandatory flags confirmed:
  [ ] Flight search limitation documented
  [ ] No-auth documented
  [ ] No-DB documented
  [ ] In-memory filtering documented
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸  QUALITY GATE — Awaiting APPROVED from human reviewer
   → APPROVED  : Continue pipeline → SA Agent
   → REVISION: [comment] : Revise and resubmit
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```
