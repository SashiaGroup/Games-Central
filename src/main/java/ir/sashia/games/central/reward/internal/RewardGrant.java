package ir.sashia.games.central.reward.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "reward", name = "reward_grants")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RewardGrant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Version
    private long version;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "definition_id", nullable = false)
    private UUID definitionId;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "source_type", nullable = false)
    private String sourceType;

    @Column(name = "source_id", nullable = false)
    private String sourceId;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Builder
    private RewardGrant(
            UUID gameId,
            UUID definitionId,
            UUID playerId,
            String sourceType,
            String sourceId,
            LocalDateTime expiresAt) {
        this.gameId = gameId;
        this.definitionId = definitionId;
        this.playerId = playerId;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.expiresAt = expiresAt;
    }
}
