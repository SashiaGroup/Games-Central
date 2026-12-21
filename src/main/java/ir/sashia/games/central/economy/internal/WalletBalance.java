package ir.sashia.games.central.economy.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "economy", name = "wallet_balances")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalletBalance {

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

    @Column(name = "ledger_account_id", nullable = false)
    private UUID ledgerAccountId;

    @Column(name = "balance", nullable = false)
    private long balance;

    @Builder
    private WalletBalance(
            UUID gameId,
            UUID ledgerAccountId,
            long balance) {
        this.gameId = gameId;
        this.ledgerAccountId = ledgerAccountId;
        this.balance = balance;
    }
}
