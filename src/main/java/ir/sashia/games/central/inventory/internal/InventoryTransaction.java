package ir.sashia.games.central.inventory.internal;

import ir.sashia.games.central.shared.text.PersianTextConverter;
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
@Table(schema = "inventory", name = "inventory_transactions")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "operation_id", nullable = false)
    private UUID operationId;

    @Column(name = "reason", nullable = false)
    @Convert(converter = PersianTextConverter.class)
    private String reason;

    @Builder
    private InventoryTransaction(
            UUID gameId,
            UUID operationId,
            String reason) {
        this.gameId = gameId;
        this.operationId = operationId;
        this.reason = reason;
    }
}
