# SYSTEM OPERATING MANUAL
## CLAUDE-CODE-SYSTEM — Airline Management System Knowledge Base
### Version 2.0 | Updated 2026-04-29

---

## TABLE OF CONTENTS

1. [What Is This System](#1-what-is-this-system)
2. [Quick Start](#2-quick-start)
3. [Agent Pipeline Overview](#3-agent-pipeline-overview)
4. [Command Reference](#4-command-reference)
5. [Quality Gate Protocol](#5-quality-gate-protocol)
6. [File System Map](#6-file-system-map)
7. [Agent Definitions](#7-agent-definitions)
8. [Patterns Library](#8-patterns-library)
9. [Memory System](#9-memory-system)
10. [Troubleshooting](#10-troubleshooting)

---

## 1. What Is This System

This is an **AI Multi-Agent SDLC Automation** system running on Claude Code. It analyzes the Airline Management System codebase (Spring Boot 3.2 / Java 21) and automatically builds a 4-layer Knowledge Base:

```
SOURCE CODE  →  BA Analysis  →  SA Architecture  →  Dev Logic  →  Test Plan
```

### Goals

| Goal | Description |
|------|-------------|
| **Knowledge Extraction** | Automatically extract business logic, architecture, and code patterns from the codebase |
| **Quality Assurance** | Ensure each analysis layer is complete and accurate through Quality Gates |
| **SDLC Automation** | Output ready as input for sprint planning, code review, and test automation |
| **Pattern Library** | Build a reusable pattern library from the actual codebase |

### Analyzed Codebase

```yaml
Project  : Airline Management System
Stack    : Spring Boot 3.2, Java 21, Spring WebFlux (WebClient), Thymeleaf
API      : AirLabs Aviation Data API (v9)
Location : src/main/java/com/airline/
Patterns : webflux-mono-pattern, dto-wrapper-pattern (see .claude/patterns/)
```

---

## 2. Quick Start

### First-Time Setup

```
Step 1: Read this file (SYSTEM_MANUAL.md)
Step 2: Read the workflow: .claude/workflows/analyze-project-lifecycle.md
Step 3: Type: RUN BA
Step 4: Wait for BA Agent to analyze and submit the Quality Gate Report
Step 5: Review output at: .claude/knowledge-base/ba-output.md
Step 6: Type: APPROVED (or REVISION: [comment])
Step 7: Type: RUN SA
        → If SA has ambiguities: SA logs SA-Q-xxx → type QUESTION TO BA: [question]
        → BA clarifies → type CLARIFIED → SA continues
Step 8: Continue with RUN DEV → APPROVED → RUN TESTER → APPROVED
Step 9: Type: RUN BA-UAT
        → BA manually reviews all 4 output files
        → Type: BA-UAT APPROVED → RELEASE ✅
           or: BA-UAT REVISION: [agent needing revision] → revise → repeat
```

### Resuming Mid-Pipeline

```
Step 1: Type: STATUS
Step 2: Check PIPELINE_STATUS.md to see which agent is pending
Step 3: Type RUN [AGENT_NAME] to continue from the correct agent
```

---

## 3. Agent Pipeline Overview

### Pipeline Flow

```
┌────────────────────────────────────────────────────────────────────┐
│                       KNOWLEDGE BASE PIPELINE                      │
│                                                                    │
│  ┌──────────┐   QG   ┌──────────┐   QG   ┌──────────┐   QG       │
│  │ BA Agent │──────▶│ SA Agent │──────▶│ Dev Agent│──────▶ ...  │
│  │ Step 1   │ APRVD  │ Step 2   │ APRVD  │ Step 3   │ APRVD       │
│  └──────────┘        └──────────┘        └──────────┘            │
│       ▲                    │                           ▼           │
│       └─── Q&A loop ───────┘                ┌─────────────────┐   │
│        SA clarifies ambiguities             │ Tester Agent    │   │
│        with BA before                       │ Step 4          │──┤ QG
│        finalizing SA output                 └─────────────────┘   │
│                                                        ▼ APRVD    │
│                                          ┌─────────────────────┐  │
│                                          │  BA Verify UAT      │  │
│                                          │  Step 5 (Manual)    │  │
│                                          └─────────────────────┘  │
│                                                        ▼ APRVD    │
│                                                    RELEASE ✅      │
└────────────────────────────────────────────────────────────────────┘
```

### Agent Summary

| Step | Agent | Role | Reads | Writes | Gate |
|------|-------|------|-------|--------|------|
| 1 | **BA Agent** | Business Analyst | Controllers, Service interfaces, Templates | `ba-output.md` | 14 criteria (AI) |
| 2 | **SA Agent** | Solution Architect | DTOs, Config, pom.xml, Docker files, BA output | `sa-output.md` | 14 criteria (AI) |
| 3 | **Dev Agent** | Developer Analyst | Service impl/, DTOs, Tests, BA+SA outputs | `dev-output.md` | 14 criteria (AI) |
| 4 | **Tester Agent** | QA Engineer | All 3 outputs + existing tests | `tester-output.md` | 14 criteria (AI) |
| 5 | **BA Verify UAT** | Business Analyst (manual) | All 4 outputs | Sign-off | Manual review |

### Pipeline Dependencies

```
BA         → no prerequisites
SA         → requires BA APPROVED
             SA may Q&A with BA when ambiguities arise (see SA↔BA Q&A Loop below)
Dev        → requires SA APPROVED
Tester     → requires Dev APPROVED
BA UAT     → requires Tester APPROVED  (manual step — BA reviews all outputs)
Release    → requires BA UAT APPROVED
```

### SA↔BA Q&A Loop

During SA Agent's architecture analysis, when ambiguities arise from BA output:

```
1. SA Agent stops and logs the question: "SA-Q-001: [ambiguity description]"
2. Human forwards the question to BA Agent: QUESTION TO BA: [question]
3. BA Agent clarifies and updates ba-output.md if needed
4. BA Agent resubmits QG Report (or replies inline only)
5. Human confirms: CLARIFIED — SA Agent continues
```

**Q&A Loop Stop Condition**: All SA-Q-xxx items have been answered and acknowledged by BA.
**BA Output Update**: If clarification leads to changes in ba-output.md, BA must re-run the QG checklist.

> **RULE**: An agent that reads files outside its designated list is violating pipeline integrity.
> BA Agent must NOT read service/impl/. Dev Agent gets the full picture.

---

## 4. Command Reference

### Pipeline Commands

| Command | Description | Pre-condition |
|---------|-------------|--------------|
| `RUN BA` | Activate BA Agent — start business analysis | None |
| `RUN SA` | Activate SA Agent — start architecture analysis | BA APPROVED |
| `RUN DEV` | Activate Dev Agent — start code logic analysis | SA APPROVED |
| `RUN TESTER` | Activate Tester Agent — start test plan creation | Dev APPROVED |
| `RUN BA-UAT` | Activate BA Verify UAT — manual sign-off review | Tester APPROVED |

### Q&A Commands (SA↔BA Loop)

| Command | Description | Effect |
|---------|-------------|--------|
| `QUESTION TO BA: [question]` | Forward SA's question to BA Agent | BA clarifies and updates output if needed |
| `CLARIFIED` | Confirm BA has finished clarifying | SA Agent continues analysis |

### Review Commands

| Command | Description | Effect |
|---------|-------------|--------|
| `APPROVED` | Pass current Quality Gate | Unlocks next agent in pipeline |
| `REVISION: [comment]` | Request changes | Agent revises and resubmits QG |
| `BA-UAT APPROVED` | BA confirms all outputs are correct | Pipeline complete — ready for Release |
| `BA-UAT REVISION: [comment]` | BA discovers issues during UAT | Redirects to the agent needing revision |
| `STATUS` | Show pipeline status | Displays current state of all agents |

### Utility Commands

| Command | Description |
|---------|-------------|
| `SHOW PATTERNS` | List all patterns in `.claude/patterns/` |
| `SHOW ISSUES` | List all issues in `.claude/memory/mistakes.md` |
| `SHOW BA` | Display BA output summary |
| `SHOW SA` | Display SA output summary |
| `SHOW DEV` | Display Dev output summary |
| `SHOW TESTER` | Display Tester output summary |

### Example Session

```
User: RUN BA

Claude: [BA Agent activates]
        [Reads: controllers/, service interfaces, templates/]
        [Produces: ba-output.md with US-001 to US-005, Business Rules, etc.]
        [Self-checks: hooks/ba-checklist.md → 13/14 PASS]
        ⏸ QUALITY GATE — Awaiting APPROVED from human reviewer

User: APPROVED

Claude: BA Agent output APPROVED ✅
        [SA Agent unlocked]
        [Initiating SA Agent...]
        ⚠ SA-Q-001: ba-output.md US-003 unclear — when filtering by both name and
          country simultaneously, which filter takes precedence?
        ⏸ SA Agent paused — Awaiting CLARIFIED from human reviewer

User: QUESTION TO BA: US-003 — filter precedence when both name and country are provided?

Claude: [BA Agent clarifies]
        US-003: name filter has higher precedence than country filter.
        When both are provided, name is applied; country is ignored.
        → ba-output.md updated (BR-007 added)
        ⏸ QUALITY GATE — Awaiting CLARIFIED from human reviewer

User: CLARIFIED

Claude: SA-Q-001 resolved ✅ SA Agent continues analysis...
        [SA Agent produces sa-output.md]
        ⏸ QUALITY GATE — Awaiting APPROVED from human reviewer

User: APPROVED → RUN DEV → APPROVED → RUN TESTER → APPROVED

User: RUN BA-UAT

Claude: [BA Verify UAT — Manual Review Checklist]
        → ba-output.md   ✅ US & ACs complete
        → sa-output.md   ✅ Architecture diagrams accurate
        → dev-output.md  ⚠ CI-003 (airlineName = IATA) lacks a clear fix plan
        → tester-output.md ✅ TCs cover all ACs
        ⏸ BA-UAT Awaiting sign-off

User: BA-UAT REVISION: dev-output.md — add clear fix recommendation for CI-003

Claude: [Dev Agent revises dev-output.md — CI-003 fix plan]
        ⏸ BA-UAT — Please re-review dev-output.md

User: BA-UAT APPROVED

Claude: ✅ RELEASE — Knowledge Base complete; all outputs verified by BA.
```

---

## 5. Quality Gate Protocol

### Two-Layer Control

```
Layer 1 — Internal (Agent Self-Check)
  ├─ Agent runs its checklist (hooks/[agent]-checklist.md)
  ├─ Score: N/14 criteria PASS
  ├─ Score ≥ 12/14 → proceed to Layer 2
  └─ Score < 12/14 → REVISE before proceeding

Layer 2 — Human Review
  ├─ Agent appends QG Report to output file
  ├─ Agent outputs ⏸ QUALITY GATE message
  ├─ Human reviews output file
  ├─ Human types APPROVED → pipeline continues
  └─ Human types REVISION: [comment] → agent revises
```

### Quality Gate Report Format

Every agent output MUST end with this block:

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[AGENT] — QUALITY GATE REPORT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Date   : [DATE]
Score  : [N]/14 PASS
Failed : [list of failed criteria]
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⏸  QUALITY GATE — Awaiting APPROVED from human reviewer
   → APPROVED  : Continue pipeline
   → REVISION: [comment] : Request changes
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### Scoring Thresholds

| Score | Status | Action |
|-------|--------|--------|
| 14/14 | ✅ FULL PASS | Submit immediately |
| 12-13/14 | ⚠️ PASS WITH WARNING | Submit with failed items listed |
| < 12/14 | ❌ FAIL | Revise — do not submit |

### Revision Protocol

```
Human: REVISION: [specific comment about what to change]

Agent:
  1. Acknowledge: "Revision received: [paraphrase comment]"
  2. Re-read relevant source files
  3. Update affected output sections
  4. Re-run checklist from hooks/
  5. Append new QG Report (overwrite old one)
  6. Resubmit with ⏸ QUALITY GATE message
```

---

## 6. File System Map

```
airline-management-system/
└── .claude/
    ├── SYSTEM_MANUAL.md              ← This file. Operational guide.
    ├── PIPELINE_STATUS.md            ← Current state of all agents
    │
    ├── workflows/
    │   └── analyze-project-lifecycle.md  ← 4-step pipeline with gates
    │
    ├── agents/                       ← Agent definitions & instructions
    │   ├── ba-agent.md               ← BA: read list, analysis framework, output format
    │   ├── sa-agent.md               ← SA: read list, patterns to document, output format
    │   ├── dev-agent.md              ← Dev: read list, reactive chain format, issue registry
    │   └── tester-agent.md           ← Tester: read list, TC format, code templates
    │
    ├── hooks/                        ← Quality Gate checklists (14 criteria each)
    │   ├── ba-checklist.md           ← 7 completeness + 7 quality criteria
    │   ├── sa-checklist.md           ← 7 completeness + 7 quality criteria
    │   ├── dev-checklist.md          ← 7 completeness + 7 quality criteria
    │   └── tester-checklist.md       ← 7 completeness + 7 quality criteria
    │
    ├── patterns/                     ← Reusable code patterns extracted from codebase
    │   ├── webflux-mono-pattern.md   ← WebClient → Mono<List<T>> service chain
    │   ├── dto-wrapper-pattern.md    ← AirLabs {"response":[...]} envelope + @JsonProperty mapping
    │   ├── service-impl-pattern.md   ← Interface + Impl structure with Lombok
    │   └── controller-view-pattern.md ← Thymeleaf @Controller + .block() bridge
    │
    ├── memory/
    │   └── mistakes.md               ← Bug log: issues discovered during analysis
    │
    └── knowledge-base/               ← Final outputs (APPROVED only)
        ├── ba-output.md              ← User Stories, Business Rules, Acceptance Criteria
        ├── sa-output.md              ← Architecture diagrams, API contracts, deployment spec
        ├── dev-output.md             ← Reactive chains, transformation matrix, issues registry
        └── tester-output.md          ← Test plan, 20+ TCs, Java code templates
```

---

## 7. Agent Definitions

### BA Agent — Business Analyst

**Mission**: Extract WHAT the system does from the user perspective.

**Reads**: Controllers, Service interfaces, Domain models, UI templates, README

**Must NOT read**: service/impl/, dto/, config/, pom.xml

**Key Deliverables**:
- User Stories (US-001 to US-N) with Given/When/Then ACs
- Business Rules table with enforcement column
- Known Limitations table

**Gate**: 14 criteria in `hooks/ba-checklist.md`

Full definition: `.claude/agents/ba-agent.md`

---

### SA Agent — Solution Architect

**Mission**: Map HOW components are structured and connected.

**Reads**: DTOs, Config, pom.xml, Docker files, application.properties, BA output

**Key Patterns to Document**:
- `webflux-mono-pattern` — `WebClient → .retrieve() → .bodyToMono(DTO) → .map()` chain
- `dto-wrapper-pattern` — `{"response":[...]}` AirLabs envelope with `@JsonProperty`
- Blocking bridge — `.block()` in MVC controllers converting Mono to synchronous

**Key Deliverables**:
- Mermaid C4Context + Component diagram
- 3 Data Flow Diagrams
- 5 API Contracts (YAML format)
- 8+ Architecture Gaps with risk ratings

**Q&A Protocol with BA Agent**:
- When BA output is ambiguous, SA Agent logs: `SA-Q-NNN: [ambiguity description]`
- SA Agent pauses and waits for Human to forward the question to BA Agent
- BA Agent clarifies → Human types `CLARIFIED` → SA Agent continues
- All questions must be recorded in sa-output.md under the "Clarifications" section

**Gate**: 14 criteria in `hooks/sa-checklist.md`

Full definition: `.claude/agents/sa-agent.md`

---

### Dev Agent — Developer Analyst

**Mission**: Decode exactly HOW code executes: reactive chains, data mappings, hidden bugs.

**Reads**: service/impl/, dto/, config/, all 3 model files, existing tests, BA+SA outputs

**Reactive Chain Documentation Standard**:
```
Step N: [operator]  → What it does  → Input type → Output type  ⚠️ caveat
```

**Key Deliverables**:
- Step-by-step reactive chain for each of 3 service impl files
- Data Transformation Matrix: JSON → DTO → Model for all 3 entities
- Code Issues Registry: ID, Severity (CRITICAL/HIGH/MEDIUM/LOW), Location, Fix
- Test Coverage gap analysis

**Known Issues to Flag** (project-specific):
- `CRITICAL`: Hardcoded API key fallback in application.properties
- `HIGH`: Debug log in AirlineServiceImpl (wrong label, INFO level)
- `HIGH`: `flight.airlineName = dto.airlineIata` — misnamed field assignment
- `HIGH`: Silent null on LocalDateTime parse failure
- `HIGH`: NPE risk in `getAirportsByCountry()` — no null check on country field

**Gate**: 14 criteria in `hooks/dev-checklist.md`

Full definition: `.claude/agents/dev-agent.md`

---

### Tester Agent — QA Engineer

**Mission**: Create executable test plan based on all previous outputs.

**Reads**: All 3 outputs + FlightServiceTest.java + memory/mistakes.md + pom.xml

**Test Standard**: All templates must use `MockWebServer + StepVerifier` pattern from `FlightServiceTest.java`.

**Key Deliverables**:
- 20+ Test Scenarios (TC-001 to TC-0NN) with P1/P2/P3 priority
- 3 compilable Java test templates
- Coverage gap analysis (current ~8% → target 80%)
- Priority implementation queue

**Gate**: 14 criteria in `hooks/tester-checklist.md`

Full definition: `.claude/agents/tester-agent.md`

---

### BA Verify UAT — Business Analyst (Manual)

**Mission**: Sign-off the entire Knowledge Base before Release. This is a **manual** step — BA is a human, not an AI agent.

**Pre-condition**: Tester Agent APPROVED.

**Scope Review**: BA reads and verifies all 4 output files:

| File | Review Checklist |
|------|-----------------|
| `ba-output.md` | User Stories match actual business rules; ACs cover all edge cases |
| `sa-output.md` | Architecture diagrams accurately reflect the codebase; API contracts are correct |
| `dev-output.md` | Issues registry is complete; fix recommendations are actionable |
| `tester-output.md` | TCs cover all ACs; test templates follow the correct pattern; priorities are reasonable |

**Output**: No new output file — BA types `BA-UAT APPROVED` or `BA-UAT REVISION: [agent] — [comment]` directly.

**When Issues Are Found**:
```
BA-UAT REVISION: dev-output.md — CI-003 missing specific fix plan
→ Dev Agent revises dev-output.md
→ BA re-reviews that section
→ BA-UAT APPROVED when satisfied
```

**Release condition**: `BA-UAT APPROVED` → Knowledge Base complete, ready as input for Sprint Planning or team handoff.

---

## 8. Patterns Library

Located at: `.claude/patterns/`

### webflux-mono-pattern.md

The standard reactive service chain used across all 3 ServiceImpl classes:

```java
webClient.get()
  .uri(b -> b.path("/v9/endpoint").queryParam("api_key", key).queryParam("filter", val).build())
  .retrieve()
  .bodyToMono(EntityDto.class)          // deserialize via dto-wrapper-pattern
  .map(dto -> dto.getResponse().stream()
              .map(this::convertToModel)
              .collect(Collectors.toList()))
// [in controller] .block()             // blocking bridge — anti-pattern
```

**Caveat**: No `.onErrorResume()` anywhere — exceptions propagate unhandled.

### dto-wrapper-pattern.md

AirLabs API returns all responses wrapped in `{"response":[...]}` envelope:

```java
@Data
public class EntityDto {
    @JsonProperty("response")
    private List<EntityResponse> response;   // matches "response" key in JSON

    @Data
    public static class EntityResponse {
        @JsonProperty("field_name")          // underscore naming in JSON
        private String fieldName;            // camelCase in Java
    }
}
```

### service-impl-pattern.md

Spring service structure: interface in `service/`, implementation in `service/impl/`:

```java
@Service
@RequiredArgsConstructor    // Lombok: constructor injection (not @Autowired)
@Slf4j                      // Lombok: provides log field
public class EntityServiceImpl implements EntityService {
    private final WebClient webClient;
    @Value("${airlabs.api.key}") private String apiKey;
}
```

### controller-view-pattern.md

Thymeleaf MVC controller with blocking reactive call:

```java
@Controller
@RequiredArgsConstructor
public class EntityController {
    @GetMapping("/entities")
    public String showPage(@RequestParam(required=false) String filter, Model model) {
        model.addAttribute("entities",
            (filter != null) ? service.getByFilter(filter).block()
                             : service.getAll().block());
        return "entities";   // → templates/entities.html
    }
}
```

---

## 9. Memory System

### `.claude/memory/mistakes.md`

Persistent log of bugs, ambiguities, and architectural issues discovered during analysis.

**Write trigger**: Any agent that discovers a bug, misnamed field, silent failure, or ambiguous business logic.

**Format**:
```
[DATE] [SEVERITY] [File:method/line]: Description
→ Actual behavior vs Expected behavior
→ User-facing impact
→ Fix recommendation
```

**Read trigger**: Tester Agent reads this file to ensure every issue has a regression test.

### `.claude/patterns/`

Code patterns worth reusing. Dev Agent owns this directory — adds/updates patterns after analysis.

**Adding a pattern**:
1. Create file: `.claude/patterns/[descriptive-name].md`
2. Include: Context, Code template, When to use, Caveats

**Updating a pattern**:
- Add `Confirmed in: [file]:[line]` section
- Add new caveats if discovered

---

## 10. Troubleshooting

### Agent produces output that seems incomplete

**Symptom**: BA output missing failure path ACs
**Fix**: `REVISION: Add failure path ACs to each User Story — what happens when AirLabs is unavailable`

### Quality Gate score is low (< 12/14)

**Symptom**: Dev Agent self-reports 9/14
**Fix**: Agent must revise before submitting. User should NOT type APPROVED for < 12/14 score.

### Agent reads files outside its designated list

**Symptom**: BA Agent starts analyzing service/impl/ code
**Fix**: Interrupt: `STOP — BA Agent must NOT read service/impl/. Focus only on controller and service interface layers.`

### Output references wrong entity

**Symptom**: AirlineServiceImpl log says "AIRPORT API RESPONSE" — agent may parrot this mistake
**Fix**: Dev Agent should FLAG this in the issues registry as a mislabeled log, not accept it as correct.

### Pipeline stuck after APPROVED

**Symptom**: Typed APPROVED but no SA Agent activity
**Fix**: Explicitly type: `RUN SA`

### Tester writes test that uses `.block()` instead of StepVerifier

**Symptom**: Test template uses `List<X> result = service.getX().block()`
**Fix**: `REVISION: Test code must use StepVerifier.create().assertNext().verifyComplete() — do not use .block() in tests`

### SA Agent fails to raise Q&A when ambiguity exists

**Symptom**: SA output contains assumptions not grounded in BA output
**Fix**: `REVISION: SA output section [X] based on unverified assumption — raise SA-Q-NNN and wait for BA clarification before finalizing`

### SA Agent raises excessive unnecessary questions

**Symptom**: SA raises 10+ questions about points already clear in BA output
**Fix**: SA Agent should only raise Q&A when ambiguity **directly impacts an architecture decision**. Minor unclear points that don't affect design should be self-assumed with a note.

### BA-UAT discovers critical issues in the final stage

**Symptom**: BA-UAT REVISION correctly identifies the agent but the agent lacks context
**Fix**: `BA-UAT REVISION: [agent] — [detailed comment including section/TC number to fix]`
  After the agent revises, human types `RUN BA-UAT` again for BA to re-review (only the revised section).

---

## QUICK REFERENCE CARD

```
PIPELINE      RUN BA → APPROVED
                ↓
              RUN SA → (if ambiguous: QUESTION TO BA → CLARIFIED) → APPROVED
                ↓
              RUN DEV → APPROVED
                ↓
              RUN TESTER → APPROVED
                ↓
              RUN BA-UAT → BA-UAT APPROVED
                ↓
              RELEASE ✅

SA↔BA Q&A     SA encounters ambiguity → log SA-Q-NNN
              → QUESTION TO BA: [question]
              → BA clarifies (+ update ba-output.md if needed)
              → CLARIFIED → SA continues

BA-UAT        Manual step — BA reviews 4 files: ba/sa/dev/tester-output.md
              BA-UAT APPROVED  → Release
              BA-UAT REVISION: [agent] — [comment] → agent revises → BA re-reviews

GATE PASS     12-14/14 criteria → submit | < 12 → revise first

FORBIDDEN     BA: no service/impl, no dto, no config
              SA: no service/impl
              Dev: can read everything

KEY PATTERNS  webflux-mono-pattern.md    → service layer reactive chain
              dto-wrapper-pattern.md     → AirLabs JSON {"response":[...]} mapping

KEY ISSUES    CI-001: hardcoded API key (CRITICAL)
              CI-003: airlineName stores IATA code (HIGH)
              CI-004: silent null on datetime parse (HIGH)
              CI-005: NPE risk in airport country filter (HIGH)

TEST PATTERN  MockWebServer + StepVerifier (from FlightServiceTest.java)
COVERAGE      Current: ~8% | Target: 80% | Gap: ~16 new tests
```
