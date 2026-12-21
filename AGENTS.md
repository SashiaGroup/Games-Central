# Games Central backend engineering rules

Apply these rules to the Spring Boot backend, its migrations and tests. Follow them for new code and changes to existing behavior. Keep unrelated refactors out of feature work.

Read the [module design](docs/central-design.md) for ownership, the [MVC contract](docs/api-contract.md) for wire formats and the [Game API](docs/game-api.md) for existing routes and authentication. Treat planned modules in the design as proposals. Check the current code and tests before adding dependencies.

## Module boundaries

- Organize code by business capability under `ir.sashia.games.central`. Put a use case in the module that owns its business decision. Admin and player endpoints may call the same use case when their permissions and behavior agree.
- Expose only operations, events and value types needed by other modules from the module root or a named interface. Keep controllers, repositories, JPA entities, mappers and implementations under `internal`. Prefer package-private visibility where possible.
- Declare allowed dependencies in the consuming module's `package-info.java`. Reference another module's data by ID and call its published operations. Keep queries, writes and JPA associations within the owning module. Resolve cycles by revisiting ownership or using events for independent reactions.
- Keep `shared` free of tables and business policy. Reuse its named interfaces such as `shared :: api` and `shared :: text`. Keep feature-specific helpers local.

## Services and interfaces

Controllers handle transport. Application services coordinate use cases and own transaction boundaries. Entities and domain policies enforce business invariants. Repositories handle persistence. Inject collaborators through constructors.

| Situation | Preferred design |
| --- | --- |
| One implementation used inside a module | Package-private concrete service, as in `game.internal.GameService` |
| Another module needs one stable operation | Small public facade, as in `GameAvailability.isActive` |
| A caller needs a replaceable policy, provider or independently evolving contract | A focused interface named for the capability, with implementations named for their strategy or provider |
| A Spring Data repository already provides the required operations | Inject the repository directly into the internal service |

- Define an outbound interface in the module that needs the capability. For example, Commerce can require a payment authorization operation using its own value types. Keep provider SDK types in the adapter. Use the Payment module's public contract when it already supplies that operation.
- Name methods after business actions such as `publishConfiguration` or `claimReward`. Avoid universal CRUD services, generic base controllers and automatic `FooService`/`FooServiceImpl` pairs.
- Split a service when groups of methods enforce different policies or depend on unrelated collaborators. Keep one atomic operation under one coordinator. Give alternative implementations the same success, failure and retry semantics.

## DTOs and mappers

- Use immutable Java records for requests and responses. Keep small related records together as in `GameModels`. Use separate types for create, update, list and detail when their fields or validation differ. Copy mutable collections and JSON values when crossing ownership boundaries.
- Validate request shape with Jakarta constraints and `@Valid`. Enforce permissions, ownership and state transitions inside the use case even when another entry point can invoke it.
- Reuse a request record for a simple internal operation when the meanings match. Introduce a command or query when the operation serves multiple transports, derives trusted fields or needs a different input shape. Keep HTTP, Jackson and Spring MVC types out of domain decisions.
- Return explicit response DTOs. Map only allowed fields. Keep entities, lazy proxies, secrets and provider payloads out of responses. Public module signatures must use types accessible to their consumers.
- For a simple projection use a factory such as `Summary.from(game)`. Extract a module-local mapper when mapping repeats or combines several sources. Pass it already-loaded data. Keep database calls, authorization and business decisions out of mappers.
- For updates, load the scoped entity, check the expected version and invoke a domain method with allowed fields. Never bulk-copy a request onto a managed entity. Document omitted versus explicit null values for partial updates.

## Data integrity and isolation

- Derive account and game scope from verified credentials for player operations and check the route against it. For admin operations check the required authority and target game. Scope reads, writes, counts, uniqueness constraints and cache keys to the owning game where applicable.
- Use `@Transactional(readOnly = true)` for service reads and an explicit write transaction for each mutation. Load and map required data within the transaction. Avoid lazy loads per row. Use projections, fetch plans or batched lookups for lists.
- Protect concurrent writes with a version check, atomic database operation or deliberate lock. Back uniqueness with a database constraint. Translate only recognized constraint failures into business conflicts.
- For purchases, grants and other retryable mutations, persist a scoped operation key and outcome atomically with the change. Return the original outcome on a matching retry and reject reuse with different input. Keep remote calls outside database locks. Use durable delivery and idempotent consumers for required asynchronous effects.
- Add versioned Liquibase changes in the owning schema. Preserve applied migrations and plan how existing rows acquire new required values. Apply `PersianTextConverter` to editable human text per the module design. Preserve identifiers, credentials and raw configuration exactly.

## HTTP and verification

- Wrap JSON successes with `ApiResponse.of(dto)` and leave 204 responses empty. Translate expected failures to the shared problem format at the HTTP boundary. Preserve stable codes and supply English and Persian messages. Keep domain errors independent of HTTP status codes.
- For paged endpoints, bound page size, allowlist searchable and sortable fields, and use a deterministic tie-breaker. Apply scope and filters before counting and paging. Follow the existing `items`, `page`, `size`, `total` response shape.
- Use Gregorian ISO `LocalDate` values for date-only fields. Keep Shamsi presentation in the UI. Use the configured clock for time-dependent decisions and preserve existing timestamp contracts.
- Test changed behavior at the narrowest useful level. Cover domain transitions with unit tests, persistence constraints with integration tests and HTTP contracts with MVC tests. Include wrong-game access, stale versions and duplicate submissions where applicable.
- Run `./gradlew test` from the repository root (`.\gradlew.bat test` on Windows). `DomainPersistenceTests` runs Spring Modulith verification. Keep it passing when introducing dependencies. Update the relevant API guide when changing a public contract.
