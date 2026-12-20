package ir.sashia.games.central.inventory.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

@Entity
@Table(schema = "inventory", name = "inventory_entries")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "transaction_id", nullable = false)
    private UUID transactionId;

    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "item_id", nullable = false)
    private UUID itemId;

    @Column(name = "instance_id")
    private UUID instanceId;

    @Column(name = "delta", nullable = false)
    private long delta;

    @Builder
    private InventoryEntry(
            UUID gameId,
            UUID transactionId,
            int lineNumber,
            UUID playerId,
            UUID itemId,
            UUID instanceId,
            long delta) {
        this.gameId = gameId;
        this.transactionId = transactionId;
        this.lineNumber = lineNumber;
        this.playerId = playerId;
        this.itemId = itemId;
        this.instanceId = instanceId;
        this.delta = delta;
    }
}
