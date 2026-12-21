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
@Table(schema = "economy", name = "ledger_accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LedgerAccount {

    public enum Kind { PLAYER, ISSUANCE, SINK }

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

    @Column(name = "player_id")
    private UUID playerId;

    @Column(name = "currency_id", nullable = false)
    private UUID currencyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    private Kind kind;

    @Column(name = "account_key", nullable = false)
    private String accountKey;

    @Builder
    private LedgerAccount(
            UUID gameId,
            UUID playerId,
            UUID currencyId,
            Kind kind,
            String accountKey) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.currencyId = currencyId;
        this.kind = kind;
        this.accountKey = accountKey;
    }
}
