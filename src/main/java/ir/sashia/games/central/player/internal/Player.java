package ir.sashia.games.central.player.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "player", name = "players")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Player {

    public enum Status { ACTIVE, ARCHIVED }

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

    @Column(name = "player_code", nullable = false)
    private String playerCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "last_played_at")
    private LocalDateTime lastPlayedAt;

    @Builder
    private Player(
            UUID gameId,
            UUID accountId,
            String playerCode,
            Status status,
            LocalDateTime lastPlayedAt) {
        this.gameId = gameId;
        this.accountId = accountId;
        this.playerCode = playerCode;
        this.status = status;
        this.lastPlayedAt = lastPlayedAt;
    }
}
