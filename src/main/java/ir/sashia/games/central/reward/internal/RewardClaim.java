package ir.sashia.games.central.reward.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "reward", name = "reward_claims")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RewardClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "grant_id", nullable = false)
    private UUID grantId;

    @Builder
    private RewardClaim(
            UUID gameId,
            UUID grantId) {
        this.gameId = gameId;
        this.grantId = grantId;
    }
}
