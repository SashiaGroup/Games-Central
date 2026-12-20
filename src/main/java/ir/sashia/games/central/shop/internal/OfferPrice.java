package ir.sashia.games.central.shop.internal;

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
@Table(schema = "shop", name = "offer_prices")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OfferPrice {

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

    @Column(name = "offer_id", nullable = false)
    private UUID offerId;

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

    @Builder
    private OfferPrice(
            UUID gameId,
            UUID offerId,
            PriceType priceType,
            UUID currencyId,
            String currencyCode,
            long amount) {
        this.gameId = gameId;
        this.offerId = offerId;
        this.priceType = priceType;
        this.currencyId = currencyId;
        this.currencyCode = currencyCode;
        this.amount = amount;
    }
}
