package ir.sashia.games.central.reward.internal;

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
@Table(schema = "reward", name = "reward_definitions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RewardDefinition {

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

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "revision", nullable = false)
    private long revision;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Builder
    private RewardDefinition(
            UUID gameId,
            String code,
            long revision,
            LocalDateTime publishedAt) {
        this.gameId = gameId;
        this.code = code;
        this.revision = revision;
        this.publishedAt = publishedAt;
    }
}
