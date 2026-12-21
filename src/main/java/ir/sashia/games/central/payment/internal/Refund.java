package ir.sashia.games.central.payment.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "payment", name = "refunds")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Refund {

    public enum Status { PENDING, SUCCEEDED, FAILED }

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

    @Column(name = "attempt_id", nullable = false)
    private UUID attemptId;

    @Column(name = "request_key", nullable = false)
    private String requestKey;

    @Column(name = "amount_minor", nullable = false)
    private long amountMinor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Builder
    private Refund(
            UUID gameId,
            UUID attemptId,
            String requestKey,
            long amountMinor,
            Status status) {
        this.gameId = gameId;
        this.attemptId = attemptId;
        this.requestKey = requestKey;
        this.amountMinor = amountMinor;
        this.status = status;
    }
}
