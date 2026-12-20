package ir.sashia.games.central.commerce.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(schema = "commerce", name = "purchases")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Purchase {

    public enum Status { PENDING, PAID, FULFILLED, CANCELLED, REFUNDED }
    public enum PriceType { FREE, VIRTUAL, REAL }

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

    @Column(name = "offer_id", nullable = false)
    private UUID offerId;

    @Column(name = "price_id", nullable = false)
    private UUID priceId;

    @Column(name = "reward_definition_id", nullable = false)
    private UUID rewardDefinitionId;

    @Column(name = "grant_id")
    private UUID grantId;

    @Column(name = "request_key", nullable = false)
    private String requestKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "price_type", nullable = false)
    private PriceType priceType;

    @Column(name = "currency_id")
    private UUID currencyId;

    @Column(name = "currency_code")
    private String currencyCode;

    @Column(name = "amount", nullable = false)
    private long amount;

    @Column(name = "fulfilled_at")
    private LocalDateTime fulfilledAt;

    @Builder
    private Purchase(
            UUID gameId,
            UUID playerId,
            UUID offerId,
            UUID priceId,
            UUID rewardDefinitionId,
            UUID grantId,
            String requestKey,
            Status status,
            PriceType priceType,
            UUID currencyId,
            String currencyCode,
            long amount,
            LocalDateTime fulfilledAt) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.offerId = offerId;
        this.priceId = priceId;
        this.rewardDefinitionId = rewardDefinitionId;
        this.grantId = grantId;
        this.requestKey = requestKey;
        this.status = status;
        this.priceType = priceType;
        this.currencyId = currencyId;
        this.currencyCode = currencyCode;
        this.amount = amount;
        this.fulfilledAt = fulfilledAt;
    }
}
