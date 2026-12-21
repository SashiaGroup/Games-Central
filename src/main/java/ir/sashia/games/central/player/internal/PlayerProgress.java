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
@Table(schema = "player", name = "player_progress")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlayerProgress {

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

    @Column(name = "player_level", nullable = false)
    private int playerLevel;

    @Column(name = "experience", nullable = false)
    private long experience;

    @Builder
    private PlayerProgress(
            UUID gameId,
            UUID playerId,
            int playerLevel,
            long experience) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.playerLevel = playerLevel;
        this.experience = experience;
    }
}
