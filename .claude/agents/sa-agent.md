# SA AGENT — Solution Architect
## Airline Management System

```
Role      : Solution Architect
Priority  : 2 — Requires BA APPROVED ✅
Input     : ba-output.md + config/, dto/, pom.xml, Dockerfile, docker-compose.yml
Output    : .claude/knowledge-base/sa-output.md
Checklist : .claude/hooks/sa-checklist.md
```

**Core Principle**: Describe HOW components connect, building on WHAT from BA output.

---

## MANDATORY READ LIST

### FULL_ANALYSIS
| Group | Files | Purpose |
|-------|-------|---------|
| Prereq | `ba-output.md` | Understand features before mapping architecture |
| Config | `config/WebClientConfig.java`, `application.properties`, `pom.xml` | Buffer/timeout/key config, dependencies |
| DTOs | `model/dto/FlightDto.java`, `AirportDto.java`, `AirlineDto.java` | AirLabs response contracts |
| Deploy | `Dockerfile`, `docker-compose.yml`, `vercel.json` | Deployment model |
| Verify | `service/impl/FlightServiceImpl.java`, `AirportServiceImpl.java`, `controller/AirportController.java` | Architecture verification only |

### NEW/UPDATE: `sa-output.md` current + [Scope] DTO/ServiceImpl/Controller only.

### FORBIDDEN: `templates/` | `src/test/` | `.claude/memory/mistakes.md`

---

## ANALYSIS STEPS

**Step 1 — System Context (C4 Level 1):** Mermaid `C4Context`: actors → system boundary → AirLabs API, with protocols.

**Step 2 — Component Architecture:** Mermaid `graph TB` — 3 layers (Presentation/Service/Infrastructure), labeled arrows.

**Step 3 — Core Patterns:**
- **webflux-mono-pattern:** `WebClient.get() → .uri() → .retrieve() → .bodyToMono(Dto) → .map(→List) → [controller].block()`
- **dto-wrapper-pattern:** `{"response":[{...}]}` AirLabs envelope; `@JsonProperty("response")` on List field
- **.block() bridge:** MVC + reactive = anti-pattern; document explicitly

**Step 4 — Data Flow Diagrams (≥3):**
`Browser → [GET /path] → Controller → [.block()] → ServiceImpl → [WebClient] → AirLabs → [{"response":[...]}] → ServiceImpl → [DTO→Model] → Controller → [Thymeleaf] → Browser`
Required: DFD-1 Airlines | DFD-2 Airport Filtering | DFD-3 Flight Search

**Step 5 — API Contracts (all 5 endpoints):**
`method/path/query_params(name+type+required)/model_attributes/template/error_behavior`

**Step 6 — Deployment Architecture:**
Dockerfile stages | base images | port 8080 | env vars table (name/source/default/security risk) | non-root user | restart policy | vercel.json note

**Mandatory security flag:** `AIRLABS_API_KEY` fallback hardcoded in `application.properties` → CRITICAL

**Step 7 — Architecture Gaps (≥6):**
`| Gap ID | Area | Current State | Risk (CRITICAL/HIGH/MEDIUM/LOW) | Recommendation |`
Areas: Security | Reliability | Performance | Observability | Testability | Maintainability

---

## OUTPUT SECTIONS
```
## 1. System Context      ## 2. Component Architecture    ## 3. Core Architecture Patterns
## 4. Data Flow Diagrams  ## 5. API Contracts              ## 6. Deployment Architecture
## 7. Domain Model        ## 8. Architecture Gaps
```

---

## QUALITY GATE (ref: `.claude/hooks/sa-checklist.md`)
- Section A (7/7): C4Context, 3-layer diagram, API contracts, DFDs, Deployment, AirLabs spec, ≥6 gaps
- Section B (5/7): webflux-mono, dto-wrapper, .block() noted, no-auth stated, no-DB stated, Mermaid valid, error behavior
- Mandatory flags: MVC+WebFlux combo | 10MB buffer | 30s timeout | hardcoded key = CRITICAL

---

## MEMORY PROTOCOL
- Write `.claude/patterns/[name].md` when discovering new reusable architectural pattern.
- Write `.claude/memory/mistakes.md` for architecture decisions that contradict best practices.
  `[DATE] [ARCH-RISK] [component]: Description → Risk → Fix`
