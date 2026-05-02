# Pattern: Service Interface + Impl

## Context
Project: Airline Management System
Discovered in: All 3 service pairs

---

## Pattern Description

Separates interface from implementation following Spring convention. Interface in `service/`, implementation in `service/impl/`.

## Structure

```
service/
├── EntityService.java          ← interface only
└── impl/
    └── EntityServiceImpl.java  ← implementation with @Service
```

## Interface Template

```java
public interface EntityService {
    Mono<List<Entity>> getAllEntities();
    Mono<List<Entity>> getEntitiesByFilter(String filter);
}
```

## Implementation Template

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class EntityServiceImpl implements EntityService {

    private final WebClient webClient;

    @Value("${airlabs.api.key}")
    private String apiKey;

    @Override
    public Mono<List<Entity>> getAllEntities() {
        return webClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/v9/entities")
                .queryParam("api_key", apiKey)
                .build())
            .retrieve()
            .bodyToMono(EntityDto.class)
            .map(dto -> dto.getResponse().stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList()));
    }

    private Entity convertToEntity(EntityDto.EntityResponse dto) {
        Entity entity = new Entity();
        entity.setName(dto.getName());
        return entity;
    }
}
```

## Key Annotations

| Annotation | Purpose |
|-----------|---------|
| `@Service` | Spring component scan |
| `@RequiredArgsConstructor` | Lombok: inject via constructor (preferred over `@Autowired`) |
| `@Slf4j` | Lombok: inject `log` field |
| `@Value` | Inject property value |

## When to Use

Always follow this pattern for new service additions.
