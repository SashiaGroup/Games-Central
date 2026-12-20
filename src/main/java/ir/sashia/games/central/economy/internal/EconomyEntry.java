package ir.sashia.games.central.economy.internal;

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
@Table(schema = "economy", name = "economy_entries")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EconomyEntry {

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

    @Column(name = "currency_id", nullable = false)
    private UUID currencyId;

    @Column(name = "ledger_account_id", nullable = false)
    private UUID ledgerAccountId;

    @Column(name = "delta", nullable = false)
    private long delta;

    @Builder
    private EconomyEntry(
            UUID gameId,
            UUID transactionId,
            int lineNumber,
            UUID currencyId,
            UUID ledgerAccountId,
            long delta) {
        this.gameId = gameId;
        this.transactionId = transactionId;
        this.lineNumber = lineNumber;
        this.currencyId = currencyId;
        this.ledgerAccountId = ledgerAccountId;
        this.delta = delta;
    }
}
