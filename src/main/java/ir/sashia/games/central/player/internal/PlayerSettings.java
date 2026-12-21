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
@Table(schema = "player", name = "player_settings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlayerSettings {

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

    @Column(name = "locale", nullable = false)
    private String locale;

    @Column(name = "sound_enabled", nullable = false)
    private boolean soundEnabled;

    @Column(name = "music_enabled", nullable = false)
    private boolean musicEnabled;

    @Column(name = "notifications_enabled", nullable = false)
    private boolean notificationsEnabled;

    @Builder
    private PlayerSettings(
            UUID gameId,
            UUID playerId,
            String locale,
            boolean soundEnabled,
            boolean musicEnabled,
            boolean notificationsEnabled) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.locale = locale;
        this.soundEnabled = soundEnabled;
        this.musicEnabled = musicEnabled;
        this.notificationsEnabled = notificationsEnabled;
    }
}
