package ir.sashia.games.central.game.internal;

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
@Table(schema = "game", name = "game_configs")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GameConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "revision", nullable = false)
    private long revision;

    @Column(name = "configuration", nullable = false, columnDefinition = "text")
    private String configuration;

    @Builder
    private GameConfig(
            UUID gameId,
            long revision,
            String configuration) {
        this.gameId = gameId;
        this.revision = revision;
        this.configuration = configuration;
    }
}
