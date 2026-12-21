package ir.sashia.games.central.identity.internal;

import ir.sashia.games.central.shared.text.PersianTextConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "identity", name = "account_bans")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountBan {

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

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "reason", nullable = false)
    @Convert(converter = PersianTextConverter.class)
    private String reason;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Builder
    private AccountBan(
            UUID gameId,
            UUID accountId,
            String reason,
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            LocalDateTime revokedAt) {
        this.gameId = gameId;
        this.accountId = accountId;
        this.reason = reason;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.revokedAt = revokedAt;
    }
}
