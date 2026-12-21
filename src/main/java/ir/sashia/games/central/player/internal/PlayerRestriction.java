package ir.sashia.games.central.player.internal;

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
@Table(schema = "player", name = "player_restrictions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlayerRestriction {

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

    @Column(name = "feature", nullable = false)
    private String feature;

    @Column(name = "reason", nullable = false)
    @Convert(converter = PersianTextConverter.class)
    private String reason;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    @Builder
    private PlayerRestriction(
            UUID gameId,
            UUID playerId,
            String feature,
            String reason,
            LocalDateTime startsAt,
            LocalDateTime endsAt) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.feature = feature;
        this.reason = reason;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }
}
