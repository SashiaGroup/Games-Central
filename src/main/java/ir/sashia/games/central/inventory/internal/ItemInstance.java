package ir.sashia.games.central.inventory.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "inventory", name = "item_instances")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemInstance {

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

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "item_id", nullable = false)
    private UUID itemId;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    @Builder
    private ItemInstance(
            UUID gameId,
            UUID playerId,
            UUID itemId,
            LocalDateTime consumedAt) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.itemId = itemId;
        this.consumedAt = consumedAt;
    }
}
