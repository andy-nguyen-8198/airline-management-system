# AGENT GUIDE — Hướng Dẫn Sử Dụng AI Agents
## Airline Management System
**Version**: 1.0 | **Updated**: 2026-05-07

---

## TỔNG QUAN PIPELINE

```
Bước 1        Bước 2        Bước 3        Bước 4        Bước 5
┌─────────┐   ┌─────────┐   ┌─────────┐   ┌─────────┐   ┌─────────┐
│ BA Agent│──▶│ SA Agent│──▶│Dev Agent│──▶│ Tester  │──▶│BA Verify│
│         │   │         │   │(A+B)    │   │ Agent   │   │  UAT    │
│ba-output│   │sa-output│   │dev-out  │   │tester-  │   │ Manual  │
└─────────┘   └─────────┘   │put      │   │output   │   │Sign-off │
    QG ✅          QG ✅     └─────────┘   └─────────┘   └─────────┘
                                QG ✅          QG ✅        Release ✅
                                  │
                                  ▼ (sau khi Tester APPROVED)
                            ┌─────────┐
                            │Dev Agent│
                            │(Mission │
                            │   C)    │
                            └─────────┘
                            9 STOP points
```

**Quy tắc cứng**: Không được bỏ qua thứ tự. Mỗi agent chỉ được chạy khi agent trước đó đã APPROVED.

---

## DANH SÁCH PROMPT FILES

| Prompt File | Dùng khi | Agent |
|-------------|---------|-------|
| `prompts/ba-prompt.md` | Bắt đầu pipeline, phân tích nghiệp vụ | BA Agent |
| `prompts/sa-prompt.md` | Sau BA APPROVED, phân tích kiến trúc | SA Agent |
| `prompts/dev-a-prompt.md` | Sau SA APPROVED, phân tích code nội bộ | Dev Agent — Mission A |
| `prompts/dev-b-prompt.md` | Khi cần implement tính năng mới | Dev Agent — Mission B |
| `prompts/dev-c-prompt.md` | Sau Tester APPROVED, implement test code | Dev Agent — Mission C |
| `prompts/tester-prompt.md` | Sau Dev APPROVED, lập kế hoạch test | Tester Agent |

---

## BƯỚC 1 — BA AGENT

### Khi nào dùng
- Lần đầu chạy pipeline
- Khi cần làm mới toàn bộ phân tích nghiệp vụ

### Cách invoke
```
Copy toàn bộ nội dung file: .claude/prompts/ba-prompt.md
Paste vào Claude → Enter
```

### BA Agent sẽ đọc
| Được đọc ✅ | Không được đọc ❌ |
|------------|-----------------|
| `controller/*.java` | `service/impl/` |
| `service/*.java` (interface only) | `model/dto/` |
| `model/*.java` (domain only) | `config/` |
| `templates/*.html` | `pom.xml` |
| `README.md` | `docker-compose.yml` |

### Output cần kiểm tra
File: `.claude/knowledge-base/ba-output.md`

Checklist review nhanh:
- [ ] Có ≥ 5 User Stories (1 per endpoint)
- [ ] Mỗi US có ≥ 3 ACs dạng Given/When/Then
- [ ] Có ít nhất 1 AC failure path per US
- [ ] Không có từ kỹ thuật trong US prose (WebClient, Mono, HTTP 200)
- [ ] Có ghi "Flight search: chỉ filter theo departureIata"
- [ ] QG Report cuối file có score ≥ 12/14

### Phản hồi sau khi đọc output
```
✅ Output đạt  → Gõ: APPROVED
❌ Cần sửa    → Gõ: REVISION: [mô tả cụ thể cần sửa gì]
```

### Lỗi thường gặp
| Lỗi | Cách xử lý |
|-----|-----------|
| BA đọc service/impl/ | Interrupt: `STOP — BA Agent không được đọc service/impl/` |
| US prose có chữ "HTTP 200" | `REVISION: Xóa technical terms khỏi User Story prose` |
| Thiếu failure path AC | `REVISION: Thêm AC failure path — khi AirLabs unavailable` |

---

## BƯỚC 2 — SA AGENT

### Khi nào dùng
- Sau khi BA Agent output đã được APPROVED
- Cần phân tích kiến trúc hệ thống

### Điều kiện bắt buộc
```
.claude/knowledge-base/ba-output.md → Status: APPROVED ✅
```

### Cách invoke
```
Copy toàn bộ nội dung file: .claude/prompts/sa-prompt.md
Paste vào Claude → Enter
```

### SA Agent sẽ đọc
| Được đọc ✅ | Chỉ để verify kiến trúc ⚠️ | Không được đọc ❌ |
|------------|--------------------------|-----------------|
| `ba-output.md` | `service/impl/FlightServiceImpl.java` | `service/impl/` (các file khác) |
| `config/WebClientConfig.java` | `service/impl/AirportServiceImpl.java` | `templates/` |
| `application.properties` | `controller/AirportController.java` | `src/test/` |
| `pom.xml` | | `memory/mistakes.md` |
| `model/dto/*.java` | | |
| `Dockerfile`, `docker-compose.yml` | | |

### SA↔BA Q&A Loop
Nếu SA Agent gặp điểm mơ hồ trong ba-output.md:
```
SA sẽ log: SA-Q-001: [mô tả điểm mơ hồ]
SA sẽ pause và chờ

→ Bạn gõ: QUESTION TO BA: [câu hỏi]
→ BA Agent giải thích → cập nhật ba-output.md nếu cần
→ Bạn gõ: CLARIFIED
→ SA Agent tiếp tục
```

### Output cần kiểm tra
File: `.claude/knowledge-base/sa-output.md`

Checklist review nhanh:
- [ ] Có Mermaid C4Context diagram
- [ ] Có 3-layer component diagram
- [ ] Có ≥ 3 DFDs (Airlines / Airports / Flights)
- [ ] Có API contracts YAML cho 5 endpoints
- [ ] Có ghi `.block()` là anti-pattern
- [ ] Có flag hardcoded API key là CRITICAL
- [ ] Có ≥ 6 architecture gaps với risk rating
- [ ] QG Report cuối file có score ≥ 12/14

### Phản hồi sau khi đọc output
```
✅ Output đạt  → Gõ: APPROVED
❌ Cần sửa    → Gõ: REVISION: [mô tả cụ thể]
```

---

## BƯỚC 3A — DEV AGENT (Mission A — Analyzer)

### Khi nào dùng
- Sau SA APPROVED
- Mục tiêu: hiểu HOW code hoạt động nội bộ, tìm bugs ẩn

### Điều kiện bắt buộc
```
.claude/knowledge-base/ba-output.md → Status: APPROVED ✅
.claude/knowledge-base/sa-output.md → Status: APPROVED ✅
```

### Cách invoke
```
Copy toàn bộ nội dung file: .claude/prompts/dev-a-prompt.md
Paste vào Claude → Enter
```

### Dev Agent sẽ đọc (Mission A)
| Được đọc ✅ | Mục đích |
|------------|---------|
| `ba-output.md` + `sa-output.md` | Cross-reference |
| `service/impl/*.java` (3 files) | Core analysis target |
| `model/dto/*.java` (3 files) | Data transformation |
| `config/WebClientConfig.java` | Infrastructure |
| `application.properties` | Config analysis |
| `src/test/.../FlightServiceTest.java` | Coverage baseline |
| `.claude/patterns/*.md` | Pattern verification |
| `.claude/memory/mistakes.md` | Known issues |

### Output cần kiểm tra
File: `.claude/knowledge-base/dev-output.md`

Checklist review nhanh:
- [ ] Có reactive chain step-by-step cho 3 ServiceImpl classes
- [ ] Có Data Transformation Matrix cho Flight, Airport, Airline
- [ ] Có CI-001 (hardcoded key — CRITICAL)
- [ ] Có CI-003 (airlineName stores IATA — HIGH)
- [ ] Có CI-004 (silent null datetime — HIGH)
- [ ] Có CI-005 (NPE airport country — HIGH)
- [ ] Có CI-006 (.block() anti-pattern — MEDIUM)
- [ ] Tổng ≥ 8 issues với CI-XXX IDs
- [ ] QG Report score ≥ 12/14

### Phản hồi
```
✅ → Gõ: APPROVED
❌ → Gõ: REVISION: [cụ thể]
```

---

## BƯỚC 3B — DEV AGENT (Mission B — Feature Implementer)

### Khi nào dùng
- Khi cần implement tính năng mới vào source code
- Chỉ dùng sau khi Mission A đã có dev-output.md APPROVED

### Cách invoke
```
Copy toàn bộ nội dung file: .claude/prompts/dev-b-prompt.md
Paste vào Claude → Enter
Sau đó mô tả tính năng cần implement: "Implement Countries feature"
```

### Dev Agent sẽ làm (Mission B)
3 bước theo đúng thứ tự:

```
STEP 1: Tạo DTO class (XxxDto.java)
         → Đọc API docs → map @JsonProperty → null guard
STEP 2: Tạo Service interface + ServiceImpl
         → Reactive chain → @RequiredArgsConstructor → @Slf4j
STEP 3: Tạo Controller + Thymeleaf template
         → Validate input → model.addAttribute → thenReturn("view")
         → Update NavBar trong TẤT CẢ existing templates
```

### Review mỗi bước
```
Dev Agent sẽ dừng sau mỗi file để bạn review.
Gõ: IMPLEMENTED → tiếp tục file tiếp theo
Gõ: REVISION: [comment] → sửa file hiện tại trước
```

---

## BƯỚC 4 — TESTER AGENT

### Khi nào dùng
- Sau Dev Agent output đã APPROVED
- Mục tiêu: tạo Test Plan đầy đủ với code templates

### Điều kiện bắt buộc
```
.claude/knowledge-base/ba-output.md  → APPROVED ✅
.claude/knowledge-base/sa-output.md  → APPROVED ✅
.claude/knowledge-base/dev-output.md → APPROVED ✅
```

### Cách invoke
```
Copy toàn bộ nội dung file: .claude/prompts/tester-prompt.md
Paste vào Claude → Enter
```

### Tester Agent sẽ đọc
| File | Mục đích |
|------|---------|
| `ba-output.md` | US-XXX → test scenarios |
| `sa-output.md` | API contracts → contract tests |
| `dev-output.md` | CI-XXX → regression tests |
| `FlightServiceTest.java` | Pattern chuẩn để copy |
| `pom.xml` | Verify test dependencies |
| `service/impl/*.java` (3 files) | Constructor params |
| `.claude/memory/mistakes.md` | Bugs cần có regression test |

### Output cần kiểm tra
File: `.claude/knowledge-base/tester-output.md`

Checklist review nhanh:
- [ ] ≥ 15 TCs (3 per US × 5 US minimum)
- [ ] Mỗi TC có code template compilable
- [ ] CI-003, CI-004, CI-004b, CI-005 đều có regression TC
- [ ] Templates dùng MockWebServer + StepVerifier (không dùng .block())
- [ ] Có Coverage table: current % → target 80%
- [ ] Có Template A, B, C, D
- [ ] QG Report score ≥ 12/14

### Phản hồi
```
✅ → Gõ: APPROVED
❌ → Gõ: REVISION: [cụ thể]
```

---

## BƯỚC 5 — DEV AGENT (Mission C — Test Implementer)

### Khi nào dùng
- Sau Tester Agent output đã APPROVED
- Mục tiêu: viết code test thực tế vào source files

### Điều kiện bắt buộc
```
.claude/knowledge-base/tester-output.md → APPROVED ✅
```

### Cách invoke
```
Copy toàn bộ nội dung file: .claude/prompts/dev-c-prompt.md
Paste vào Claude → Enter
```

### Quy trình STOP Protocol
```
Dev Agent implement 1 file → DỪNG → Hiển thị QG-Code kết quả
Bạn gõ: IMPLEMENTED → tiếp tục file tiếp theo
Bạn gõ: REVISION: [comment] → sửa file hiện tại

9 files × STOP = 9 lần bạn cần confirm
```

### Thứ tự 9 files

**Phase 1 — Unit Tests (Java)**:
1. `AirlineServiceImplTest.java` → Template A
2. `AirportServiceImplTest.java` → Template B
3. `FlightServiceTest.java` (extend) → existing pattern
4. `CountryServiceImplTest.java` → Template D
5. `SecurityIntegrationTest.java` → MockMvc

**Phase 2 — E2E Tests (Playwright)**:
6. `e2e/countries.spec.ts`
7. `e2e/flights.spec.ts`
8. `e2e/airports.spec.ts`
9. `e2e/airlines.spec.ts`

---

## BƯỚC 6 — BA VERIFY UAT (Manual)

### Khi nào dùng
- Sau tất cả 4 agents đã APPROVED
- Đây là **bước thủ công** — BA là người, không phải AI

### Cách làm
```
1. Mở và đọc: .claude/knowledge-base/ba-output.md
2. Mở và đọc: .claude/knowledge-base/sa-output.md
3. Mở và đọc: .claude/knowledge-base/dev-output.md
4. Mở và đọc: .claude/knowledge-base/tester-output.md
```

### Kiểm tra cross-file
| Kiểm tra | Mô tả |
|---------|-------|
| BA ↔ Tester | Mỗi AC trong ba-output có ít nhất 1 TC trong tester-output |
| BA ↔ Dev | Issues trong dev-output không mâu thuẫn với Business Rules trong ba-output |
| SA ↔ Dev | Architecture patterns trong sa-output khớp với patterns Dev Agent xác nhận |
| Dev ↔ Tester | Mỗi CI-XXX trong dev-output có regression test trong tester-output |

### Phản hồi
```
✅ Tất cả OK  → Gõ: BA-UAT APPROVED → RELEASE ✅
❌ Phát hiện vấn đề → Gõ: BA-UAT REVISION: [agent-name] — [mô tả chi tiết, section/TC number]
   → Agent đó sửa → Bạn gõ: RUN BA-UAT lại (chỉ review section đã sửa)
```

---

## QUICK REFERENCE

### Commands

| Lệnh | Kết quả |
|------|--------|
| `APPROVED` | Mở khóa agent tiếp theo trong pipeline |
| `REVISION: [comment]` | Agent tự sửa và resubmit QG |
| `IMPLEMENTED` | (Mission C only) Xác nhận file đã được viết, tiếp tục file kế |
| `QUESTION TO BA: [q]` | Chuyển câu hỏi từ SA sang BA |
| `CLARIFIED` | SA tiếp tục sau khi BA đã trả lời |
| `STATUS` | Hiển thị trạng thái pipeline hiện tại |
| `BA-UAT APPROVED` | Kết thúc pipeline — RELEASE |

### Quality Gate Scoring

```
12–14 / 14 → PASS ✅  (submit được)
10–11 / 14 → WARN ⚠️  (submit với WARNING block)
< 10  / 14 → FAIL ❌  (phải revise trước)
```

### Forbidden Reads Quick Reference

```
BA Agent     : ❌ service/impl/  ❌ dto/  ❌ config/  ❌ pom.xml  ❌ docker*
SA Agent     : ❌ service/impl/ (trừ 2 file verify)  ❌ templates/  ❌ src/test/
Dev Agent    : ✅ đọc được tất cả (có phạm vi rộng nhất)
Tester Agent : ❌ config/  ❌ application.properties  ❌ docker*  ❌ templates/
```

### File Locations

```
Prompts      : .claude/prompts/[agent]-prompt.md
Agent defs   : .claude/agents/[agent]-agent.md
Checklists   : .claude/hooks/[agent]-checklist.md
Outputs      : .claude/knowledge-base/[agent]-output.md
Patterns     : .claude/patterns/*.md
Bug log      : .claude/memory/mistakes.md
Status       : .claude/PIPELINE_STATUS.md
```
