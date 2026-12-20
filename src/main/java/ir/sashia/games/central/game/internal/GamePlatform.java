package ir.sashia.games.central.game.internal;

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
    @JdbcTypeCode(SqlTypes.VARCHAR)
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
