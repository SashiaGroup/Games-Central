package ir.sashia.games.central.identity.internal;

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
@Table(schema = "identity", name = "devices")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Device {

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

    @Column(name = "installation_id", nullable = false)
    private String installationId;

    @Column(name = "push_token", columnDefinition = "text")
    private String pushToken;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Builder
    private Device(
            UUID gameId,
            UUID accountId,
            String installationId,
            String pushToken,
            boolean enabled) {
        this.gameId = gameId;
        this.accountId = accountId;
        this.installationId = installationId;
        this.pushToken = pushToken;
        this.enabled = enabled;
    }
}
