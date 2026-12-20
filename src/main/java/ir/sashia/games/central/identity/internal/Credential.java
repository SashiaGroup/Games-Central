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
    @JdbcTypeCode(SqlTypes.VARCHAR)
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
