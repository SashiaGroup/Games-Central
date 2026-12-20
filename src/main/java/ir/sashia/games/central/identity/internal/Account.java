package ir.sashia.games.central.identity.internal;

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
@Table(schema = "identity", name = "accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {

    public enum Type { GUEST, REGISTERED }
    public enum Status { ACTIVE, SUSPENDED, BANNED, CLOSED }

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
    @Column(name = "type", nullable = false)
    private Type type;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "onboarding_key", nullable = false)
    private String onboardingKey;

    @Builder
    private Account(
            UUID gameId,
            Type type,
            Status status,
            LocalDateTime lastLoginAt,
            String onboardingKey) {
        this.gameId = gameId;
        this.type = type;
        this.status = status;
        this.lastLoginAt = lastLoginAt;
        this.onboardingKey = onboardingKey;
    }

    public void upgradeGuest() {
        if (type != Type.GUEST || status != Status.ACTIVE) {
            throw new IllegalStateException("Only an active guest can be upgraded");
        }
        type = Type.REGISTERED;
    }
}
