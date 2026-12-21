package ir.sashia.games.central.shop.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "shop", name = "offers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Offer {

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

    @Column(name = "shop_id", nullable = false)
    private UUID shopId;

    @Column(name = "reward_definition_id", nullable = false)
    private UUID rewardDefinitionId;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "starts_at")
    private LocalDateTime startsAt;

    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    @Builder
    private Offer(
            UUID gameId,
            UUID shopId,
            UUID rewardDefinitionId,
            String code,
            boolean enabled,
            LocalDateTime startsAt,
            LocalDateTime endsAt) {
        this.gameId = gameId;
        this.shopId = shopId;
        this.rewardDefinitionId = rewardDefinitionId;
        this.code = code;
        this.enabled = enabled;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }
}
