package ir.sashia.games.central.game.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "game", name = "game_platforms")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GamePlatform {

    public enum Platform { ANDROID, IOS, WINDOWS, MACOS, LINUX, WEB, OTHER }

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

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false)
    private Platform platform;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Builder
    private GamePlatform(
            UUID gameId,
            Platform platform,
            boolean enabled) {
        this.gameId = gameId;
        this.platform = platform;
        this.enabled = enabled;
    }
}
