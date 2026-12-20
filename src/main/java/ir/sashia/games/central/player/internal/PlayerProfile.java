package ir.sashia.games.central.player.internal;

import ir.sashia.games.central.shared.text.PersianTextConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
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

@Entity
@Table(schema = "player", name = "player_profiles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlayerProfile {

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

    @Column(name = "display_name", nullable = false)
    @Convert(converter = PersianTextConverter.class)
    private String displayName;

    @Column(name = "avatar_key")
    private String avatarKey;

    @Column(name = "frame_key")
    private String frameKey;

    @Column(name = "title")
    @Convert(converter = PersianTextConverter.class)
    private String title;

    @Builder
    private PlayerProfile(
            UUID gameId,
            UUID playerId,
            String displayName,
            String avatarKey,
            String frameKey,
            String title) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.displayName = displayName;
        this.avatarKey = avatarKey;
        this.frameKey = frameKey;
        this.title = title;
    }
}
