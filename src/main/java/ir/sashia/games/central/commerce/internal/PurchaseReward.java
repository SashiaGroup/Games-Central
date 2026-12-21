package ir.sashia.games.central.commerce.internal;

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
@Table(schema = "commerce", name = "purchase_rewards")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseReward {

    public enum Kind { CURRENCY, ITEM, XP }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "purchase_id", nullable = false)
    private UUID purchaseId;

    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    private Kind kind;

    @Column(name = "currency_id")
    private UUID currencyId;

    @Column(name = "item_id")
    private UUID itemId;

    @Column(name = "quantity", nullable = false)
    private long quantity;

    @Builder
    private PurchaseReward(
            UUID gameId,
            UUID purchaseId,
            int lineNumber,
            Kind kind,
            UUID currencyId,
            UUID itemId,
            long quantity) {
        this.gameId = gameId;
        this.purchaseId = purchaseId;
        this.lineNumber = lineNumber;
        this.kind = kind;
        this.currencyId = currencyId;
        this.itemId = itemId;
        this.quantity = quantity;
    }
}
