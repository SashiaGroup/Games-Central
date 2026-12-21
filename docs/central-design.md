# Game Central | Modules and entities

See the [backend engineering rules](../AGENTS.md) for service boundaries, DTOs, mapping and verification.

**Today** — 12 domain modules, Shared and 42 mapped entities.  
**Planned** — 15 domain modules, Shared and 57 domain entities.

One backend serves independent games. Every guest and registered account belongs to exactly one game. The same person can play two games on one device without sharing a profile, sign-in, ban, balance or purchase history.

![Module ownership and entity map](central-relationships.svg)

The map shows planned ownership. The [gameplay design](gameplay-design.md) adds 15 entities and moves the existing `PlayerProgress` from Player to Progression. Shared gains objective rules and continues to own no tables.

## Guest and registered player lifecycle

1. **First launch** — Resolve the game and create a guest Account, a guest Credential, a Player and a PlayerProfile in one transaction. Issue a game-scoped Session. Retry the same onboarding request without creating a second player.
2. **Return** — Resume the account through its credential or valid session. A device identifier alone does not establish ownership. Losing the only guest credential can make an unlinked account unrecoverable.
3. **Link** — Verify the new login, attach it to the existing Account and change its type from GUEST to REGISTERED in one transaction. Retire guest access and renew the session. Both IDs remain stable. No wallet, inventory, grants or purchases move.
4. **Conflict** — If the login already belongs to another account in this game, leave both accounts intact. Offer explicit sign-in to the existing account. Never silently merge progress. The same verified login in a different game causes no conflict.

Direct registration follows the same creation path with a registered credential. No global user or separate Guest entity is needed.

## Module contracts

Each package sits directly under `ir.sashia.games.central`. Expose operations and event types in its root. Keep persistence entities and repositories internal. Use one PostgreSQL schema per domain module within the shared database. The diagram shows planned business dependencies. Arrows point from caller to provider. Dotted arrows show event subscriptions from subscriber to publisher.

The `shared` module owns no tables and exposes `shared :: text`. Apply `@Convert(converter = PersianTextConverter.class)` to editable names, titles, reasons and notification template text. JPA writes Arabic ي and ك as Persian ی and ک. The converter preserves spacing, half-spaces, digits and other letters. It leaves existing rows and in-memory inputs unchanged. Keep codes, credential subjects, keys, external references, raw audit data and configuration outside this conversion.

```mermaid
flowchart BT
    Identity --> Game
    Player --> Identity
    Catalog --> Game
    Economy --> Player
    Economy --> Catalog
    Inventory --> Player
    Inventory --> Catalog
    Reward --> Economy
    Reward --> Inventory
    Reward --> Progression
    Progression --> Player
    Achievement --> Reward
    Mission --> Reward
    Achievement --> Rules[Shared objectives]
    Mission --> Rules
    Achievement -.-> Progression
    Mission -.-> Progression
    Achievement -.-> Economy
    Mission -.-> Economy
    Achievement -.-> Inventory
    Mission -.-> Inventory
    classDef planned fill:#fff0f5,stroke:#9d3959,color:#762341
    class Progression,Achievement,Mission,Rules planned
    Shop --> Catalog
    Shop --> Reward
    Commerce --> Shop
    Commerce --> Economy
    Commerce --> Reward
    Commerce --> Payment
    Commerce -.-> Payment
    Notification --> Identity
    Notification -.-> Commerce
    Notification -.-> Identity
    Audit -.-> Identity
    Audit -.-> Commerce
    Audit -.-> Payment
```

Player coordinates onboarding through Identity. The entry point validates game availability. Identity knows nothing about progression. Commerce starts external payment attempts and consumes their results. Payment treats purchase IDs as opaque references. Audit and Notification consume committed events.

## Ownership and invariants

### Game — Game availability, versions and configuration

`Game` · `GameVersion` · `GamePlatform` · `GameConfig` · `FeatureFlag`

Game code is unique. Scope versions to a game and platform. Keep published configuration revisions immutable. The [Game API](game-api.md) implements these rules, game management and a public compatibility check. New games start in maintenance and retirement is permanent.

### Identity — Guest access, sign-in and recovery

`Account` · `Credential` · `Session` · `Device` · `AccountBan`

An Account belongs to exactly one game. Credential represents a guest, password or provider login. Adding a credential handles linking. A Device registration belongs to one game account and can have many sessions. AccountBan records reasons and effective dates.

### Player — Profile, settings and play restrictions

`Player` · `PlayerProfile` · `PlayerSettings` · `PlayerRestriction`

One Player per Account, with a unique public code within the game. Create a profile at onboarding. Settings are optional. Player owns PlayerProgress until the planned migration. A restriction can disable a feature while preserving sign-in. Keep saves and game-specific statistics in the game domain.

### Catalog — Definitions shared within one game

`CurrencyDefinition` · `ItemDefinition` · `ItemCategory`

Codes are unique per game and definition type. ItemDefinition selects stackable or unique ownership. A category is optional. Retire definitions referenced by historical records.

### Economy — Currency balances and journal entries

`LedgerAccount` · `WalletBalance` · `EconomyTransaction` · `EconomyEntry`

A player has one ledger account per currency. The wallet is a view of those accounts. System accounts cover issuance and sinks. Entries are immutable and sum to zero per currency per transaction. Update the balance projection and entries atomically. Reject negative player balances and reconcile against entries.

### Inventory — Owned items and changes in ownership

`ItemStack` · `ItemInstance` · `InventoryTransaction` · `InventoryEntry`

A player's inventory consists of stacks and instances. Keep one stack per player and stackable definition, with a nonnegative quantity. Unique items each have an instance ID and one current owner. Record each change in the same transaction. Equipment rules stay game-specific.

### Reward — Bundles, eligibility and fulfillment

`RewardDefinition` · `RewardLine` · `RewardGrant` · `RewardClaim`

Each published definition revision contains positive lines for currency, items or XP. A grant assigns one immutable revision to a player with a source reference and optional expiry. A successful claim applies all lines once. Automatic grants use the same claim path. Add energy when a game defines its rules.

### Shop — Storefronts, schedules and prices

`Shop` · `Offer` · `OfferPrice`

An offer belongs to a shop and points to one published reward revision. Check the active window and selected price at checkout. Each price is free, virtual in a game currency, or real in minor units with a currency code.

### Commerce — Checkout and purchase fulfillment

`Purchase` · `PurchaseReward`

One purchase buys one offer. Preserve the selected price, reward revision and promised lines at checkout. PurchaseReward is a snapshot line. A fulfilled purchase has exactly one successful reward claim, keyed by purchase ID.

### Payment — External charges and refunds

`Payment` · `PaymentAttempt` · `Refund`

One payment per real-money purchase, with multiple attempts. Match the provider, merchant, amount and currency before accepting a result. Deduplicate provider transactions. Refunds reference a captured attempt and cannot exceed its remaining captured amount.

### Notification — Messages and delivery retries

`NotificationTemplate` · `Notification` · `DeliveryAttempt`

One notification per recipient, destination and source event. Track retries separately. Resolve current destinations through Identity. Delivery failures leave completed purchases untouched.

### Audit — History of sensitive actions

`AuditEntry`

Append a game-scoped record of the actor, action, target, time and correlation ID for sensitive changes. Exclude credentials and session secrets. Keep financial and inventory journals in their owning modules.

## Planned gameplay modules

### Progression — XP, stage records and checkpoints

`PlayerProgress` · `LevelThreshold` · `StageDefinition` · `PlayerStageProgress` · `Checkpoint` · `ProgressionOperation`

Progression owns cumulative XP and best results. Reward calls Progression for XP delivery. A new stage run can improve a record. Retrying the same operation returns its first result.

### Achievement — Permanent milestones

`AchievementCategory` · `Achievement` · `AchievementRequirement` · `PlayerAchievement` · `AchievementProgress`

An achievement unlocks once per player and stable achievement code. An optional grant uses the player achievement ID as its source.

### Mission — Scheduled objectives

`Mission` · `MissionRequirement` · `MissionWindow` · `PlayerMission` · `MissionProgress`

Each period has its own counters and claim deadline. Achievement and Mission use the same calculations in `shared :: objectives` and keep independent records.

![Stage replay, achievement and daily mission example](gameplay-flow.svg)

See the detailed entity diagrams for [Progression](gameplay-design.md#1-progression), [Achievement](gameplay-design.md#2-achievement) and [Mission](gameplay-design.md#3-mission).

## Entity relationships

Each diagram shows the main ownership links. A repeated name denotes the same entity. Game scope is implicit throughout. Optional relationships account for system balances, unclaimed grants and purchases without an external payment.

### Access and profiles

```mermaid
erDiagram
    Game ||--o{ GamePlatform : supports
    GamePlatform ||--o{ GameVersion : releases
    Game ||--o{ GameConfig : configures
    Game ||--o{ FeatureFlag : controls
    Game ||--o{ Account : scopes
    Account ||--|{ Credential : authenticates
    Account ||--o{ Session : opens
    Account ||--o{ Device : registers
    Account ||--o{ AccountBan : incurs
    Account ||--|| Player : owns
    Player ||--|| PlayerProfile : displays
    Player ||--o| PlayerSettings : customizes
    Player ||--o| PlayerProgress : advances
    Player ||--o{ PlayerRestriction : receives
```

### Assets and journals

```mermaid
erDiagram
    Game ||--o{ CurrencyDefinition : defines
    Game ||--o{ ItemDefinition : defines
    ItemCategory o|--o{ ItemDefinition : groups
    Player o|--o{ LedgerAccount : owns
    CurrencyDefinition ||--o{ LedgerAccount : denominates
    LedgerAccount ||--|| WalletBalance : projects
    LedgerAccount ||--o{ EconomyEntry : records
    EconomyTransaction ||--|{ EconomyEntry : posts
    Player ||--o{ ItemStack : holds
    Player ||--o{ ItemInstance : owns
    ItemDefinition ||--o{ ItemStack : defines
    ItemDefinition ||--o{ ItemInstance : defines
    InventoryTransaction ||--|{ InventoryEntry : records
    Player ||--o{ InventoryEntry : affects
    ItemDefinition ||--o{ InventoryEntry : identifies
```

### Rewards, checkout and payment

```mermaid
erDiagram
    RewardDefinition ||--|{ RewardLine : contains
    RewardDefinition ||--o{ RewardGrant : specifies
    Player ||--o{ RewardGrant : receives
    RewardGrant ||--o| RewardClaim : fulfills
    Shop ||--o{ Offer : lists
    RewardDefinition ||--o{ Offer : supplies
    Offer ||--|{ OfferPrice : prices
    Offer ||--o{ Purchase : generates
    Player ||--o{ Purchase : places
    Purchase ||--|{ PurchaseReward : snapshots
    Purchase o|--o| RewardGrant : funds
    Purchase ||--o| Payment : requires
    Payment ||--o{ PaymentAttempt : tracks
    PaymentAttempt ||--o{ Refund : supports
```

### Delivery and audit

```mermaid
erDiagram
    Account ||--o{ Notification : receives
    NotificationTemplate ||--o{ Notification : formats
    Notification ||--o{ DeliveryAttempt : tracks
    Game ||--o{ AuditEntry : scopes
```

## Database and transaction rules

- Use UUIDs for entity IDs. Carry gameId on all game-owned rows. Use unique (gameId, id) parent keys and composite references for stored relationships, including player and asset definition references. Enforce one player per (gameId, accountId) and unique (gameId, playerCode).
- Enforce unique (gameId, provider, subject) on active login identities. Use a normalized email or verified provider subject. Scope lookups, sessions, events, jobs and cache keys to the game.
- Store amounts in integer units. Use version checks or conditional writes to prevent concurrent overspending. For a virtual purchase, commit debits, reward lines applied through their owning modules, claim and purchase fulfillment together.
- Deduplicate checkout by (gameId, playerId, requestKey), grants by (gameId, playerId, sourceType, sourceId), claims by (gameId, grantId) and journal operations by (gameId, operationId) within each journal. Reject retries with conflicting inputs.
- For external payments, persist the pending purchase first. Confirm the matched payment before fulfillment. Retry fulfillment using the original purchase ID and snapshot. A second successful charge requires review and cannot grant another bundle.

## Acceptance examples

| Scenario | Expected result |
| --- | --- |
| Start two games as a guest on one device | Two accounts and two players, each scoped to its own game |
| Link both guests to the same email in their respective games | Both links succeed, with all four original IDs preserved |
| Attempt to link an email already used in this game | No changes to either account |
| Spend 40 of 100 coins on three potions and retry | 60 coins and three additional potions, with one claim |
| Give a Game A player a Game B item | Reject the operation without changing either inventory |
| One line in a multi-asset claim fails | Roll back every line and leave the grant unclaimed |

## Implementation order

Build the Game, Identity and Player services first. Prove guest recovery, linking and isolation across two games. Add Catalog, Economy, Inventory and Reward. Move PlayerProgress into Progression before adding XP delivery. Implement shared objective rules, Achievement and Mission next. Build Shop and Commerce around a virtual purchase before introducing external Payment. Add Audit alongside sensitive operations and Notification when a delivery channel is needed.

## Persistence implementation

Domain timestamps use `LocalDateTime` and SQL `timestamp without time zone`. The [runtime configuration](configuration.md) sets the application's clock and JVM default zone to Asia/Tehran. Spring Modulith manages its own time-zone-aware publication timestamps.

The 12 current domain packages now contain 42 JPA entities under `internal`. Lombok builders expose creation fields. Hibernate supplies UUIDs and creation timestamps. Mutable entities use optimistic locking. References are UUIDs, with game-scoped foreign keys enforced by the [initial Liquibase schema](../src/main/resources/db/changelog/001-central-domain.sql). The schema targets an empty database. It includes a separate event publication table for Spring Modulith.

The entity layer replaces Games with Game, User with Account and PlayerProfile, Currency with CurrencyDefinition, and Item with ItemDefinition. Shop and Item no longer reference each other directly. A successful claim uses its creation time as the claim timestamp.

The [API contract](api-contract.md) lists implemented endpoints. Player onboarding, credential verification, journal balancing, granular administrator assignments and gameplay orchestration remain future work. Run `gradlew.bat test` with JDK 25 to validate mappings, module boundaries and isolation using H2.
