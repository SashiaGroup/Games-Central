# Progression, Achievement and Mission

**Proposed design for Game Central** · [Current modules and schema](central-design.md)

A player clears stage 12 for the first time, earning two stars. Progression records the result. Achievement counts it toward **Clear 50 different stages**. Mission counts it toward **Complete three runs today**. Replaying stage 12 with three stars improves the best result and adds a daily run. The lifetime count stays at one.

A guest follows exactly the same path. Linking a sign-in method keeps the player ID, so no counters, checkpoints or grants need to move.

![Two clears of stage 12, one new stage](gameplay-flow.svg)

The [target module map](central-relationships.svg) shows 57 domain entities across 15 domain modules. The 16 entities below include the existing PlayerProgress. Shared provides text conversion today and will add objective rules. The two event receipt tables are implementation details excluded from the domain entity count.

## Boundaries

| Module | Owns | Public operations |
| --- | --- | --- |
| `progression` | XP, level thresholds, stage records and resume points | awardExperience, completeStage, saveCheckpoint, getProgress |
| `achievement` | Permanent milestones, points and earned badges | publishAchievement, listAchievements, getAchievement |
| `mission` | Scheduled challenges, per-period progress and claim deadlines | publishMission, listCurrentMissions, getMissionHistory |
| `reward` (existing) | Eligibility grants and actual delivery of currency, items and XP | createGrant, claim, getGrant |
| `shared :: objectives` (proposed) | Immutable rule types and pure counter calculations | matches, advance, isComplete |

A daily challenge is a scheduled mission. Each game can enable stages, XP, achievements and missions independently. Gameplay validation, puzzle boards and match simulation stay with the game. A checkpoint stores a resume marker, not a serialized game world.

```mermaid
flowchart BT
    Progression --> Player
    Reward --> Progression
    Reward --> Economy
    Reward --> Inventory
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
```

Arrows point from caller to provider. Dotted arrows point from event consumer to publisher. This is a partial view of the planned dependencies. Both objective modules can also consume Reward events. They never import one another. Progression never calls Reward. This keeps XP delivery through Reward → Progression acyclic. Use a first-clear achievement for a one-time stage prize.

Expose public commands, responses and events at each module root. Keep entities and repositories under `internal`. Share calculations only. Each module owns its own progress rows, event receipts and transactions.

## Persistence conventions

Follow the existing JPA conventions with UUID IDs, `gameId`, `createdAt`, local timestamps and optimistic versions on mutable records. Every unique key below includes gameId. Composite foreign keys include gameId, even for cross-module references. Resolve the player from the authenticated game and account. Use the same player ID for guests and registered accounts.

Definitions use stable codes. Publish immutable revisions with unique (code, revision) and non-overlapping effective intervals per code. Pin the applicable revision when creating a tracking record or mission window. Retain old revisions for active players and replay. Use the Persian text converter on editable titles, descriptions and category names. Leave codes, event IDs and checkpoint keys untouched.

## 1. Progression

| Entity | Important fields | Key and rules |
| --- | --- | --- |
| PlayerProgress | playerId, playerLevel, experience | One per player. Experience is cumulative, nonnegative and stored as a long. |
| LevelThreshold | level, minimumExperience | Unique level and unique XP threshold per game. Start at level 0 with 0 XP. Thresholds strictly increase. |
| StageDefinition | code, chapterCode?, sortOrder, maxStars?, active | Unique stable code. Optional stars. Retire a stage without losing results. |
| PlayerStageProgress | playerId, stageId, firstClearedAt, lastClearedAt, clearCount, bestScore?, bestStars? | Unique (playerId, stageId). Created on first successful clear. Higher scores win in this first version. |
| Checkpoint | playerId, stageId, marker, savedAt | One current marker per (playerId, stageId). Reject stale versions. Clear on successful completion. |
| ProgressionOperation | playerId, operationId, kind, inputFingerprint, resultEventId | Unique (playerId, operationId). Retain the accepted result or a reference to it for retries. |

```mermaid
erDiagram
    Player ||--o| PlayerProgress : advances
    Game ||--o{ LevelThreshold : configures
    Game ||--o{ StageDefinition : defines
    Player ||--o{ PlayerStageProgress : earns
    StageDefinition ||--o{ PlayerStageProgress : measures
    Player ||--o{ Checkpoint : saves
    StageDefinition ||--o{ Checkpoint : locates
    Player ||--o{ ProgressionOperation : records
```

**XP.** Accept positive server-approved amounts. Reject overflow. Find the highest threshold at or below the new total and emit one level change with both old and new levels, even if a single award crosses several thresholds. Keep earned XP above the last level. Make thresholds append-only after launch. A game without XP can omit thresholds and must reject XP reward definitions.

**Stage results.** A trusted game service submits a validated run ID, stage ID, score and stars. Enforce the configured bounds. Commit the operation receipt, record update, checkpoint removal and event publication together. A retried run returns the recorded outcome. A new successful run increments clearCount even if its score is lower. Concurrent first clears must produce exactly one first-clear flag.

**Migration.** The current `player.player_progress` already holds level and XP. When implementing this module, move that table and its mapped class in a new Liquibase change and release the code together. Preserve IDs, versions, timestamps, constraints and values. Check existing levels against thresholds first. Resolve discrepancies explicitly. Replace the old Player XP write path and route Reward XP lines to Progression. Leave ownership with Player until that release.

## 2. Achievement

| Entity | Important fields | Key and rules |
| --- | --- | --- |
| AchievementCategory | code, name, sortOrder | Unique code per game. Optional grouping. |
| Achievement | code, revision, categoryId?, title, description, iconKey?, points, hidden, rewardDefinitionId?, effectiveFrom, effectiveUntil? | Stable identity by code. Nonnegative points. Hidden achievements reveal details on unlock. |
| AchievementRequirement | achievementId, lineNumber, objective | Unique (achievementId, lineNumber). At least one line when published. |
| PlayerAchievement | playerId, achievementCode, achievementId, unlockedAt?, grantId? | Unique (playerId, achievementCode) across revisions. The ID pins the definition revision. |
| AchievementProgress | playerAchievementId, requirementId, currentValue | Unique (playerAchievementId, requirementId). Both must refer to the same revision. |

```mermaid
erDiagram
    AchievementCategory o|--o{ Achievement : groups
    Achievement ||--|{ AchievementRequirement : requires
    Achievement ||--o{ PlayerAchievement : tracks
    Player ||--o{ PlayerAchievement : earns
    PlayerAchievement ||--o{ AchievementProgress : contains
    AchievementRequirement ||--o{ AchievementProgress : measures
    RewardDefinition o|--o{ Achievement : rewards
    PlayerAchievement o|--o| RewardGrant : creates
```

No row means no recorded progress. Create the player record lazily on the first qualifying fact. Once all targets are met, set unlockedAt once and award the promised grant if configured. Unlocks are permanent. Points are the sum of unlocked revision values. A later revision cannot unlock a second copy. Use a new code for a deliberately separate milestone.

For a new **Reach level 10** achievement, seed the counter from the authoritative current level. For cumulative goals count activity from activation onward unless an explicit backfill is planned. Do not silently infer lifetime earnings from a current wallet balance.

## 3. Mission

| Entity | Important fields | Key and rules |
| --- | --- | --- |
| Mission | code, revision, title, description, cadence, resetTime, weekStartsOn?, effectiveFrom, effectiveUntil?, claimGraceMinutes, rewardDefinitionId | Cadence is ONCE, DAILY or WEEKLY. Require a finite end for ONCE. A seasonal challenge can use ONCE with season dates. |
| MissionRequirement | missionId, lineNumber, objective | Unique (missionId, lineNumber). At least one line when published. |
| MissionWindow | missionId, missionCode, startsAt, endsAt, claimUntil | Unique (missionCode, startsAt). Windows for a code cannot overlap. Store the chosen revision and exact boundaries once. |
| PlayerMission | playerId, windowId, completedAt?, grantId? | Unique (playerId, windowId). A new period creates a new row lazily. |
| MissionProgress | playerMissionId, requirementId, currentValue | Unique (playerMissionId, requirementId). Requirement and window belong to the same revision. |

```mermaid
erDiagram
    Mission ||--|{ MissionRequirement : requires
    Mission ||--o{ MissionWindow : schedules
    MissionWindow ||--o{ PlayerMission : scopes
    Player ||--o{ PlayerMission : attempts
    PlayerMission ||--o{ MissionProgress : contains
    MissionRequirement ||--o{ MissionProgress : measures
    RewardDefinition ||--o{ Mission : rewards
    PlayerMission o|--o| RewardGrant : creates
```

**Proposed schedule defaults.** Use the project's local time convention with Asia/Tehran, midnight daily resets, Saturday weekly resets and 24 hours of claim grace. Make these game settings explicit. Use a server clock. Changes apply at the next boundary. Create windows on demand with a unique key so a scheduled reset job is unnecessary.

**Example.** A daily mission runs from May 1 at 00:00 inclusive to May 2 at 00:00 exclusive. A run at exactly midnight on May 2 belongs to the new mission. A May 1 run delivered five minutes late still belongs to May 1. Its grant can be claimed before May 3 at 00:00. Events arriving after the grace period go to reconciliation for review. Never add them to the new period.

**State.** Derive AVAILABLE or IN_PROGRESS from the open window and counters. Mark completion once and create the grant with expiresAt equal to claimUntil. A completed mission is CLAIMABLE until claimed or expired. A successful claim takes precedence over expiration. An incomplete window is closed to new play at endsAt, but eligible delayed events can still complete it during grace. RewardClaim is the authority for CLAIMED. Keep historical rows.

## Shared objective evaluation

An objective is a typed value embedded in its owning requirement. Store metric, target, optional stageId, currencyId or itemId, and any permitted source filter. Check target > 0 and validate the filter against the metric and game. Avoid free-form scripts and arbitrary field paths. All lines must pass. Cap displayed progress at the target. Reuse a pure function taking a rule, current value and an accepted fact. It never writes to the database.

| Metric | Accepted event | Update |
| --- | --- | --- |
| LEVEL_REACHED | PlayerLevelChanged | Maximum of current value and new level. Achievement only in the first version. |
| STAGE_CLEARS | StageCompleted | Add one per successful run. |
| DISTINCT_STAGES | StageCompleted | Add one only for a lifetime first clear. Achievement only, count from activation. |
| BEST_STAGE_STARS | StageCompleted | Maximum stars for the selected stage. |
| CURRENCY_EARNED or CURRENCY_SPENT | CurrencyEarned or CurrencySpent | Add the positive amount for the selected currency and allowed origin. |
| ITEMS_ACQUIRED or ITEMS_CONSUMED | ItemAcquired or ItemConsumed | Add quantity for the selected item. |
| MATCH_WINS | MatchWon | Add one per verified win if the game supplies match results. |

For a future **three different stages today** rule, store unique (playerMissionId, requirementId, stageId) observations. A lifetime first-clear flag cannot answer that question. Defer streaks until events can be reliably ordered.

## Event contracts and transactions

All public events carry eventId, schemaVersion, gameId, playerId, occurredAt, operationId and origin. Publishers assign a stable event ID per fact and reuse it on retry. One operation can produce multiple facts. Preserve the authoritative occurrence time. Accept only server-validated gameplay results.

| Publisher | Events and payload beyond the common fields |
| --- | --- |
| Progression | ExperienceAwarded (amount, total), PlayerLevelChanged (oldLevel, newLevel), StageCompleted (stageId, runId, score, stars, firstClear) |
| Economy | CurrencyEarned and CurrencySpent (currencyId, amount, transactionId) |
| Inventory | ItemAcquired and ItemConsumed (itemId, quantity, transactionId) |
| Game-specific match service | MatchWon (matchId, mode) |
| Achievement | AchievementUnlocked (playerAchievementId, achievementCode, points, grantId?) |
| Mission | MissionCompleted (playerMissionId, windowId, grantId) |
| Reward | RewardClaimed (grantId, sourceType, sourceId) |

Publish immutable facts in the producer's transaction using Spring Modulith's persistent event publication mechanism. Consumers process after commit. Default earning rules exclude rewards, administration and reversals so a prize cannot repeatedly satisfy its own earning objective. New levels from XP rewards still count toward permanent level achievements.

1. Achievement and Mission each maintain their own receipt table with unique (gameId, eventId). Each subscriber processes **all** relevant requirements for the fact in one transaction. Duplicate delivery becomes a no-op. A rollback must also remove the receipt.
2. Select rules by game, metric and applicable revision or window. Reuse pinned achievement revisions for existing trackers. Enforce revision consistency with composite keys. Lock or version the player tracking root, including when only a child counter changes. Retry a concurrent insert or version conflict in a fresh transaction.
3. On the first completion, update the tracking root, call Reward.createGrant synchronously if applicable, and publish the completion event in the same transaction. Use sourceType ACHIEVEMENT with sourceId = PlayerAchievement.id or MISSION with sourceId = PlayerMission.id, serialized as UUID strings. These fit the existing unique reward source key. Validate that the grant belongs to the same game and player.
4. Claim through Reward using the stored grant ID. In one transaction check ownership, previous claim and expiry, apply all lines through Economy, Inventory or Progression, and record RewardClaim. A retry returns the prior claim. No second fulfillment path exists in Mission or Achievement.

Index requirements by game and metric, windows by game and start time, and tracking records by game and player. For lists, merge published definitions with the player's rows to display zero progress without preallocating every possible combination.

## Implementation and acceptance

| Milestone | Acceptance checks |
| --- | --- |
| 1. Progression and event contracts | Preserve existing XP and levels. A multi-level jump emits one change. Replaying a run ID cannot duplicate XP or stage clears. A stale checkpoint write fails. |
| 2. Shared rules and Achievement | Level and stage rules pass the opening example. Two concurrent final facts create one unlock and one grant. Editing a definition preserves old points. |
| 3. Mission | Test daily and weekly boundaries with a controlled clock, delayed delivery, independent successive windows and claims after expiry. |
| 4. Reward integration | One fact can advance both modules. A failed XP line rolls back every grant line. Retrying a claim cannot pay twice. A guest upgrade preserves progress. Cross-game references fail. |

Keep today's 42 mapped entities and 13-module verification unchanged until implementation. Add each package, schema, permitted dependencies and tests together. Proposed defaults to review before implementation are automatic mission enrollment, all-requirement completion, manual reward collection and the reset schedule above.

