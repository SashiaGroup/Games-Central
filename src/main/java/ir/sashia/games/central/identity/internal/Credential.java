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
@Table(schema = "identity", name = "credentials")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Credential {

    public enum Provider { GUEST, EMAIL, GOOGLE, APPLE }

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

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    private Provider provider;

    @Column(name = "subject", nullable = false)
    private String subject;

    @Column(name = "secret_hash")
    private String secretHash;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Builder
    private Credential(
            UUID gameId,
            UUID accountId,
            Provider provider,
            String subject,
            String secretHash,
            LocalDateTime verifiedAt) {
        this.gameId = gameId;
        this.accountId = accountId;
        this.provider = provider;
        this.subject = subject;
        this.secretHash = secretHash;
        this.verifiedAt = verifiedAt;
    }
}
