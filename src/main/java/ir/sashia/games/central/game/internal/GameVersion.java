package ir.sashia.games.central.game.internal;

import jakarta.persistence.Column;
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
@Table(schema = "game", name = "game_versions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GameVersion {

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

    @Column(name = "platform_id", nullable = false)
    private UUID platformId;

    @Column(name = "version_name", nullable = false)
    private String versionName;

    @Column(name = "build_number", nullable = false)
    private long buildNumber;

    @Column(name = "supported", nullable = false)
    private boolean supported;

    void setSupported(boolean supported) {
        this.supported = supported;
    }

    @Builder
    private GameVersion(
            UUID gameId,
            UUID platformId,
            String versionName,
            long buildNumber,
            boolean supported) {
        this.gameId = gameId;
        this.platformId = platformId;
        this.versionName = versionName;
        this.buildNumber = buildNumber;
        this.supported = supported;
    }
}
