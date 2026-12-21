package ir.sashia.games.central.identity.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "identity", name = "accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {

    public enum Type {GUEST, REGISTERED}

    public enum Status {ACTIVE, SUSPENDED, BANNED, CLOSED}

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
    @Column(name = "type", nullable = false)
    private Type type;

    @Enumerated(EnumType.STRING)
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
