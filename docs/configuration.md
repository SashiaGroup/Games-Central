# Running Central

Use JDK 25. [application.yaml](../src/main/resources/application.yaml) contains shared settings. Each profile overrides only the settings it needs.

| Profile | How to select it | Database | Maximum connections per instance |
| --- | --- | --- | --- |
| [dev](../src/main/resources/application-dev.yaml) | Run `./gradlew.bat bootRun` without an active profile | In-memory H2, cleared at shutdown | 5 |
| [test](../src/test/resources/application-test.yaml) | Run `./gradlew.bat test`. The integration tests select this profile. | A separate H2 database per Spring context | 3 |
| [prod](../src/main/resources/application-prod.yaml) | Set `SPRING_PROFILES_ACTIVE=prod` before starting the packaged JAR | PostgreSQL | 10 |

## Access tokens

For the optional session-based game operator, see [Game administration](game-api.md#administrator-session). Player tokens are separate.

Production requires `CENTRAL_JWT_SECRET`, a Base64-encoded random key of at least 32 bytes. Supply it through the deployment secret store and share it only across the backend instances for that environment. Keep it out of clients and source control. Dev and test generate a temporary key at startup when the setting is empty. Restarting with a different key invalidates outstanding tokens.

The `central.jwt` settings default to issuer `urn:sashia:central`, audience `central-api` and a 15-minute lifetime. The Identity module signs HS256 access tokens for existing active sessions. JWT time claims use protocol timestamps. The application's local date-times still govern database session and ban windows.

## PostgreSQL

Set these variables in the deployment environment. Keep the password out of version control.

| Variable | Value |
| --- | --- |
| `CENTRAL_DB_URL` | JDBC URL such as `jdbc:postgresql://localhost:5432/central` |
| `CENTRAL_DB_USERNAME` | Database role used by Central and Liquibase |
| `CENTRAL_DB_PASSWORD` | Password for the role |

Start with an empty database. Liquibase creates schemas, tables and indexes using the application connection. Grant the role permission to create schemas and write to the default schema. Hibernate validates the result at startup. The initial changelog does not migrate pre-existing tables.

Hikari waits up to 30 seconds for a connection. Override the pool limit with `SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE`. Budget for the combined connections across instances.

## Time, text and logging

`central.time.zone` defaults to `Asia/Tehran`. Override with `CENTRAL_TIME_ZONE` consistently across instances. Central sets the JVM default during context initialization for Hibernate's local creation timestamps. Inject the application `Clock` into services. For matching early startup logs, launch Java with `-Duser.timezone=Asia/Tehran`.

JSON local date-times use ISO strings such as `2026-12-20T23:45:12`. Changing the zone does not convert values already stored in the database. HTTP text and logging use UTF-8. Logging defaults to INFO, with DEBUG for Central code in dev and WARN in tests.

## Web clients

[WebConfig](../src/main/java/ir/sashia/games/central/shared/internal/config/WebConfig.java) resolves English and Persian from `Accept-Language`, falling back to English. Both MVC and the security filters use this resolver.

The browser origin list is empty by default. For browser games, set `CENTRAL_CORS_ALLOWEDORIGINS` to a comma-separated list of exact origins including scheme and port where needed. For example, use `https://play.example.com,http://localhost:5173` in a local environment. Wildcards are rejected. The policy covers `/api/**`, permits the Authorization header and does not enable cookie credentials. Successful preflight does not authenticate the request.

Spring Data MVC endpoints that accept `Pageable` use zero-based `page` and a default `size` of 20, capped at 100. Adjust these in `spring.data.web.pageable`.

## Auditing

[JpaConfig](../src/main/java/ir/sashia/games/central/shared/internal/config/JpaConfig.java) supplies the authenticated JWT account UUID to `@CreatedBy` when an AuditEntry is persisted. Without a JWT, an explicitly supplied actor is retained and an omitted actor stays null. Application services still decide which actions to record. Hibernate continues to supply creation timestamps using the JVM zone configured by [TimeConfig](../src/main/java/ir/sashia/games/central/shared/internal/config/TimeConfig.java).
