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
@Table(schema = "payment", name = "payment_attempts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentAttempt {

    public enum Status { PENDING, CAPTURED, FAILED }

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

    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    @Column(name = "provider", nullable = false)
    private String provider;

    @Column(name = "merchant_id", nullable = false)
    private String merchantId;

    @Column(name = "provider_reference")
    private String providerReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "captured_at")
    private LocalDateTime capturedAt;

    @Builder
    private PaymentAttempt(
            UUID gameId,
            UUID paymentId,
            String provider,
            String merchantId,
            String providerReference,
            Status status,
            LocalDateTime capturedAt) {
        this.gameId = gameId;
        this.paymentId = paymentId;
        this.provider = provider;
        this.merchantId = merchantId;
        this.providerReference = providerReference;
        this.status = status;
        this.capturedAt = capturedAt;
    }
}
