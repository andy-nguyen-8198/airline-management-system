# MISTAKES & LESSONS LEARNED LOG
## Project: Airline Management System

---

## FORMAT

```
[DATE] [SEVERITY: CRITICAL/HIGH/MEDIUM/LOW] [LOCATION]: Description → Impact → Prevention
```

---

## KNOWN ISSUES DISCOVERED (Initial Analysis — 2026-04-29)

---

### SECURITY

**[2026-04-29] [CRITICAL] [application.properties:L3]**
Hardcoded fallback API key: `airlabs.api.key=${AIRLABS_API_KEY:ecbd4e2e-f7e2-4e5a-b150-a79b2bc65d70}`
→ **Impact**: API key committed to source control. If repo is public, key is exposed.
→ **Prevention**: Remove fallback value. Use `${AIRLABS_API_KEY}` only. Add startup validation.
→ **Fix**: `airlabs.api.key=${AIRLABS_API_KEY}` + add `@PostConstruct` check in service

---

### CODE QUALITY

**[2026-04-29] [HIGH] [AirlineServiceImpl.java]**
Debug/development log left in production code: `log.info("===== AIRPORT API RESPONSE JSON =====", responseJson)`
→ **Impact**: Dumps raw API response (potentially large) to production logs. Misleading label says "AIRPORT" but is in AirlineService. Performance issue.
→ **Prevention**: Remove before deploy. Use `log.debug()` if needed for dev only.
→ **Fix**: Delete the log statement entirely.

**[2026-04-29] [HIGH] [FlightServiceImpl.java — convertToFlight()]**
Silent datetime parse failure: `LocalDateTime.parse()` failure is caught, logged as WARN, and `null` is stored in model field.
→ **Impact**: Flight cards may show null departure/arrival times. No user-facing error.
→ **Prevention**: Either propagate the error or use a safe default value. Document timezone assumption.
→ **Fix**: Return `Optional<LocalDateTime>` or use `DateTimeFormatter` with `Optional.ofNullable()`

**[2026-04-29] [MEDIUM] [AirportServiceImpl.java — getAirportsByName/Country()]**
In-memory filtering: Fetches ALL airports from AirLabs, then filters client-side.
→ **Impact**: Wasteful network transfer. AirLabs airport list can be 10,000+ entries. The 10MB buffer in WebClientConfig was added specifically for this.
→ **Prevention**: Check if AirLabs API supports server-side `name` or `country_code` query param.
→ **Fix**: Pass filter params to AirLabs API directly if supported, reducing payload size.

---

### ARCHITECTURE

**[2026-04-29] [MEDIUM] [All controllers — .block() usage]**
Mixing reactive WebClient with blocking MVC via `.block()`.
→ **Impact**: Works but is an anti-pattern. Blocks thread pool. Not scalable under load.
→ **Prevention**: Either go fully reactive (return `Mono<String>` from controller) or switch WebClient to `RestClient` (non-reactive, Spring Boot 3.2+).
→ **Note**: Low priority for current scale but document for future refactor.

**[2026-04-29] [LOW] [FlightController.java — showFlightsPage()]**
GET `/flights` returns empty model — no initial data load. User must manually trigger search.
→ **Impact**: Minor UX issue. First visit to `/flights` shows empty page with no guidance.
→ **Prevention**: Consider showing a default search or recent flights on first load.

---

### CONFIGURATION

**[2026-04-29] [LOW] [application.properties]**
`spring.thymeleaf.cache=false` — Thymeleaf cache disabled. Development setting left in production config.
→ **Impact**: Template re-parsed on every request. Performance degradation in production.
→ **Prevention**: Use Spring profiles: `application-dev.properties` vs `application-prod.properties`.
→ **Fix**: Remove from main `application.properties`, add to `application-dev.properties`.

**[2026-04-29] [LOW] [application.properties + WebClientConfig]**
`spring.web.resources.chain.strategy.content.enabled=true` and logging.level.org.springframework.web=DEBUG
→ **Impact**: DEBUG logging for all Spring Web — verbose in production.
→ **Prevention**: Separate per-profile logging config.

---

## PATTERN TO AVOID

When adding new service methods:
- DO NOT log raw API responses at INFO level
- DO NOT use hardcoded fallback values for secrets
- DO NOT silently swallow parse errors
- DO handle AirLabs API errors (401, 429, 5xx) explicitly

---

## LESSONS FOR AI AGENTS

**BA Agent**: Business logic for "flight search" is limited — only supports departure airport filter, NOT arrival airport, date range, or airline filter. User Stories should reflect this limitation.

**SA Agent**: No database exists despite `database/schema.sql` file being present — it contains a directory tree, not SQL DDL. Do not document any DB layer.

**Dev Agent**: `data.sql` in resources is also NOT SQL — it's a project structure diagram. Ignore these files in analysis.

**Tester Agent**: The only test file is `FlightServiceTest.java` — AirlineService and AirportService have ZERO tests.
