# PROMPT — DEV AGENT Mission B (Feature Implementer)
> **PREREQ:** `dev-output.md` phải APPROVED ✅
> Điền `[USER FILLS IN]` → Copy → Paste vào Claude → Enter.

## [USER FILLS IN]
```
Mode    : NEW_FEATURE | UPDATE_FEATURE
Feature : [e.g., "Countries Directory" | "Flight arrival filter"]
Endpoint: [e.g., "GET /countries?continent=&code="]
AirLabs : path=[e.g., /v9/countries]  filter=[e.g., ?continent=AS hoặc ?code=VN]
Changed : [...] ← chỉ điền nếu UPDATE_FEATURE
```

---

Bạn là Dev Agent — Mission B (Feature Implementer) cho Airline Management System.

**PREREQ CHECK:** Đọc `.claude/knowledge-base/dev-output.md` → nếu DRAFT → DỪNG NGAY.

**ĐỌC TRƯỚC KHI VIẾT BẤT KỲ DÒNG CODE NÀO:**
`.claude/patterns/webflux-mono-pattern.md` | `dto-wrapper-pattern.md` | `service-impl-pattern.md` | `controller-view-pattern.md` | `.claude/memory/mistakes.md`
UPDATE_FEATURE: đọc thêm ServiceImpl/DTO/Controller/Template hiện tại của feature.

**ĐỌC BẮT BUỘC (source thực tế — không dùng pattern cũ):**
- `src/main/java/com/airline/client/AirLabsClient.java` ← pattern chuẩn cho HTTP calls
- `src/main/java/com/airline/service/impl/CountryServiceImpl.java` ← pattern chuẩn cho ServiceImpl
- `src/main/java/com/airline/controller/CountryController.java` ← pattern chuẩn cho Controller

---

## NEW_FEATURE: 3-STEP PROTOCOL (DỪNG sau mỗi step → chờ IMPLEMENTED)

### STEP 1 — DTO + Domain Model
**`src/main/java/com/airline/model/dto/[Feature]ResponseDTO.java`**
```java
@Data @NoArgsConstructor @AllArgsConstructor
public class [Feature]ResponseDTO {
    @JsonProperty("response")                    // AirLabs envelope — MANDATORY, field name = "response"
    private List<[Feature]Item> response;        // getter: getResponse() — không đặt tên khác

    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class [Feature]Item {
        @JsonProperty("[exact_json_key]")        // phải khớp CHÍNH XÁC với JSON key từ AirLabs
        private String fieldName;               // nullable → String/Long (không dùng int/long primitive)
    }
}
```
**`src/main/java/com/airline/model/[Feature].java`** — `@Data @NoArgsConstructor @AllArgsConstructor`; POJO only, không JPA.
→ **DỪNG → IMPLEMENTED → Step 2**

---

### STEP 2 — AirLabsClient Extension + Service Interface + ServiceImpl

> ⚠️ CRITICAL: ServiceImpl KHÔNG inject WebClient trực tiếp và KHÔNG có `@Value("${airlabs.api.key}")`.
> ServiceImpl chỉ inject `AirLabsClient` — HTTP infrastructure và API key đã xử lý trong AirLabsClient.

#### Step 2.A — Extend AirLabsClient
**`src/main/java/com/airline/client/AirLabsClient.java`** — THÊM VÀO file hiện có, không xóa code cũ.
```java
// Thêm constant
private static final String [FEATURE]_PATH = "/v9/[airlabs-path]";

// Thêm public methods
public Mono<[Feature]ResponseDTO> fetchAll[Feature]s() {
    return execute[Feature]Request(null, null);  // tất cả params null = no filter
}

// Một method cho mỗi filter param AirLabs hỗ trợ:
public Mono<[Feature]ResponseDTO> fetch[Feature]sByParam1(String param1) {
    return execute[Feature]Request(param1, null);
}

public Mono<[Feature]ResponseDTO> fetch[Feature]ByParam2(String param2) {
    return execute[Feature]Request(null, param2);
}

// Shared execution method — theo pattern executeCountriesRequest()
private Mono<[Feature]ResponseDTO> execute[Feature]Request(String param1, String param2) {
    return webClient.get()
        .uri(uriBuilder -> {
            var builder = uriBuilder
                .path([FEATURE]_PATH)
                .queryParam("api_key", apiKey);
            if (param1 != null) builder.queryParam("[airlabs_param1_key]", param1);
            if (param2 != null) builder.queryParam("[airlabs_param2_key]", param2);
            return builder.build();
        })
        .retrieve()
        .onStatus(status -> status.value() == 401,
            resp -> Mono.error(new AirLabsApiException("API key rejected (HTTP 401). Verify AIRLABS_API_KEY.")))
        .onStatus(status -> status.value() == 403,
            resp -> Mono.error(new AirLabsApiException("Access forbidden (HTTP 403). Check plan tier for [feature] endpoint.")))
        .onStatus(status -> status.value() == 429,
            resp -> Mono.error(new AirLabsApiException("Rate limit exceeded (HTTP 429). Reduce request frequency.")))
        .onStatus(status -> status.is5xxServerError(),
            resp -> Mono.error(new AirLabsApiException("AirLabs server error (" + resp.statusCode() + ").")))
        .bodyToMono([Feature]ResponseDTO.class)
        .timeout(REQUEST_TIMEOUT,
            Mono.error(new AirLabsApiException("AirLabs request timed out after " + REQUEST_TIMEOUT.getSeconds() + "s.")))
        .doOnSuccess(dto -> {
            int count = (dto != null && dto.getResponse() != null) ? dto.getResponse().size() : 0;
            log.debug("AirLabs [feature] response: {} records", count);
        })
        .doOnError(AirLabsApiException.class, e -> log.warn("AirLabs API error: {}", e.getMessage()))
        .doOnError(e -> !(e instanceof AirLabsApiException),
            e -> log.error("Unexpected error calling AirLabs [feature]: {}", e.getMessage()));
}
```

#### Step 2.B — Service Interface
**`src/main/java/com/airline/service/[Feature]Service.java`**
```java
public interface [Feature]Service {
    Mono<List<[Feature]>> getAll[Feature]s();
    Mono<List<[Feature]>> get[Feature]sByParam1(String param1);  // cho mỗi filter
    Mono<List<[Feature]>> get[Feature]ByParam2(String param2);
}
```

#### Step 2.C — ServiceImpl
**`src/main/java/com/airline/service/impl/[Feature]ServiceImpl.java`**
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class [Feature]ServiceImpl implements [Feature]Service {

    private final AirLabsClient airLabsClient;  // KHÔNG WebClient, KHÔNG @Value

    @Override
    public Mono<List<[Feature]>> getAll[Feature]s() {
        return airLabsClient.fetchAll[Feature]s()
                .map(this::convertToSortedList)
                .doOnError(e -> log.error("Failed to fetch all [feature]s: {}", e.getMessage()));
    }

    @Override
    public Mono<List<[Feature]>> get[Feature]sByParam1(String param1) {
        return airLabsClient.fetch[Feature]sByParam1(param1)
                .map(this::convertToSortedList)
                .doOnError(e -> log.error("Failed to fetch [feature]s by param1 {}: {}", param1, e.getMessage()));
    }

    @Override
    public Mono<List<[Feature]>> get[Feature]ByParam2(String param2) {
        return airLabsClient.fetch[Feature]ByParam2(param2)
                .map(this::convertToSortedList)
                .doOnError(e -> log.error("Failed to fetch [feature] by param2 {}: {}", param2, e.getMessage()));
    }

    private List<[Feature]> convertToSortedList([Feature]ResponseDTO dto) {
        if (dto == null || dto.getResponse() == null) {  // null guard — MANDATORY (CI-014 pattern)
            log.warn("AirLabs [feature] response or response array is null");
            return List.of();
        }
        return dto.getResponse().stream()
                .filter(Objects::nonNull)
                .map(this::convertTo[Feature])
                // Sort: Comparator.nullsLast() — MANDATORY nếu sort field có thể null (CI-021 pattern)
                .sorted(Comparator.comparing([Feature]::[getSortField],
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .collect(Collectors.toList());
    }

    private [Feature] convertTo[Feature]([Feature]ResponseDTO.[Feature]Item item) {
        [Feature] obj = new [Feature]();
        obj.set[Field1](item.get[Field1]());  // field name matches data meaning (CI-003 lesson)
        obj.set[Field2](item.get[Field2]());  // nullable → preserved as null (no default values)
        return obj;
    }
}
```
**Filter decision:**
- AirLabs có filter param → server-side: thêm vào `execute[Feature]Request()` method (queryParam)
- AirLabs KHÔNG có filter param → client-side in-memory: apply trong `convertToSortedList()` sau khi fetch all (như TimezoneServiceImpl pattern)
- Ghi quyết định vào dev-output.md kèm AG-XXX nếu là assumption

→ **DỪNG → IMPLEMENTED → Step 3**

---

### STEP 3 — Controller + Template + NavBar

**`src/main/java/com/airline/controller/[Feature]Controller.java`**
```java
@Controller
@RequiredArgsConstructor
@Slf4j
public class [Feature]Controller {

    private final [Feature]Service [feature]Service;

    @GetMapping("/[route]")
    public Mono<String> show[Feature]Page(
            // ⚠️ CI-019: URL params có underscore (e.g., country_code) BẮT BUỘC dùng name= attribute
            // @RequestParam("country_code") KHÔNG work → phải dùng @RequestParam(name = "country_code")
            @RequestParam(name = "param_one",  required = false) String paramOne,   // nếu URL key = param_one
            @RequestParam(name = "param_two",  required = false) String paramTwo,   // nếu URL key = param_two
            // URL params không có underscore: @RequestParam(required = false) String normalParam
            Model model) {

        // Normalize: trim + uppercase trước khi dùng (BR pattern)
        final String normalizedParamOne = (paramOne != null && !paramOne.isBlank())
                ? paramOne.trim().toUpperCase() : null;
        final String normalizedParamTwo = (paramTwo != null && !paramTwo.isBlank())
                ? paramTwo.trim().toUpperCase() : null;

        // Re-populate form fields (để form giữ giá trị sau submit)
        model.addAttribute("searchParamOne", normalizedParamOne);
        model.addAttribute("searchParamTwo", normalizedParamTwo);

        // Precedence: nếu feature có nhiều filter → xác định priority từ BA spec
        // Pattern (param_two takes precedence over param_one):
        var result = (normalizedParamTwo != null)
                ? [feature]Service.get[Feature]ByParam2(normalizedParamTwo)
                : (normalizedParamOne != null)
                        ? [feature]Service.get[Feature]sByParam1(normalizedParamOne)
                        : [feature]Service.getAll[Feature]s();

        return result
                .doOnNext(items -> model.addAttribute("[items]", items))
                .doOnError(error -> {
                    log.error("Error loading [feature] page: {}", error.getMessage());
                    model.addAttribute("error",
                            "Failed to fetch [feature] data. Please try again later.");
                })
                .thenReturn("[view-name]");
    }
}
```

**`src/main/resources/templates/[feature].html`** (Bootstrap 5.1.3):
- NavBar: copy từ template gần nhất + thêm link `/[route]` với `class="nav-link active"` cho trang hiện tại
- Error banner: `<div th:if="${error}" class="alert alert-danger" th:text="${error}">`
- Empty state: `<div th:if="${#lists.isEmpty([items])}" class="alert alert-info">No [items] found.</div>`
- Table: `<table th:if="${!#lists.isEmpty([items])}" class="table table-striped">`
- Nullable fields: `th:text="${x != null ? x : 'N/A'}"` — BẮTBUỘC cho mọi field có thể null (BR-026 pattern)
- Input fields: `th:value="${searchParamOne}"` — để form nhớ giá trị sau submit
- Clear button: `<a class="btn btn-outline-secondary" href="/[route]">Clear</a>`

**NavBar — BẮT BUỘC:** Update TẤT CẢ `templates/*.html` → thêm nav-item link `/[route]`
List các files phải update (đọc từ `src/main/resources/templates/` trước khi viết):
→ index.html | flights.html | airports.html | airlines.html | countries.html | timezones.html | + bất kỳ template nào khác tồn tại

→ **DỪNG → IMPLEMENTED**

---

## UPDATE_FEATURE PROTOCOL
1. Đọc code hiện tại TRƯỚC | 2. Sửa ĐÚNG theo [Changed] — không mở rộng scope | 3. Verify null guard còn nguyên | 4. Update dev-output.md | DỪNG sau mỗi file

---

**FORBIDDEN:**
- `private final WebClient webClient` trong ServiceImpl ← dùng AirLabsClient
- `@Value("${airlabs.api.key}")` trong ServiceImpl ← chỉ có trong AirLabsClient
- `dto.getItems()` ← dùng `dto.getResponse()`
- `Comparator.comparing(X::getField)` không có `nullsLast` ← NPE risk (CI-021)
- `@RequestParam("country_code")` thiếu `name=` ← dùng `@RequestParam(name = "country_code")` (CI-019)
- Hardcode api_key | `log.info` raw response | swallow parse exception | `@Autowired` | nullable field không có 'N/A' fallback | sửa code ngoài [Feature]

**STOP PROTOCOL** (sau mỗi file):
```
✅ [Mode]: [FileName]
📋 Pattern: [pattern-name]  Mistakes.md: [issues checked]
⏸ → IMPLEMENTED (tiếp) | REVISION:[comment] (sửa)
```

**DOCUMENT vào dev-output.md:**
NEW → thêm: `### [Feature] Added:[DATE]` + AirLabsClient extension + DTO/Service/Controller paths + Known Risks
UPDATE → cập nhật section + đánh dấu `CI-XXX [FIXED:DATE]`
