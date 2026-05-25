# Pattern: Thymeleaf Controller (Blocking Reactive)

## Context
Project: Airline Management System
Discovered in: All 3 controllers

---

## Pattern Description

Controllers use `@Controller` (not `@RestController`) and block reactive Mono via `.block()` to render Thymeleaf templates.

## Code Template

```java
@Controller
@RequiredArgsConstructor
@Slf4j
public class EntityController {

    private final EntityService entityService;

    @GetMapping("/entities")
    public String showEntitiesPage(
            @RequestParam(required = false) String filterParam,
            Model model) {
        
        List<Entity> entities;
        
        if (filterParam != null && !filterParam.isEmpty()) {
            entities = entityService.getEntitiesByFilter(filterParam).block();
        } else {
            entities = entityService.getAllEntities().block();
        }
        
        model.addAttribute("entities", entities);
        model.addAttribute("filterParam", filterParam);
        
        return "entities";  // → templates/entities.html
    }
}
```

## Key Points

1. **`.block()`** converts Mono to synchronous call — acceptable in MVC, not in reactive web
2. **`Model model`** passed as parameter by Spring MVC automatically
3. **Return string** is the Thymeleaf template name (without `.html`)
4. **Optional query params** use `@RequestParam(required = false)`
5. **Null check** before calling filter vs get-all variant

## Template Binding

In `templates/entities.html`:
```html
<div th:each="entity : ${entities}">
    <span th:text="${entity.name}">Entity Name</span>
</div>
```

## Warning

Using `.block()` in a Spring MVC context is fine, but mixing WebFlux `WebClient` (reactive) with Spring MVC (blocking) is a known anti-pattern. This works but should be noted for future migration to full reactive stack or switch to `RestTemplate`/`RestClient`.
