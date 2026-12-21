package ir.sashia.games.central.notification.internal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "notification", name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {

    public enum Channel { EMAIL, FIREBASE, SMS }
    public enum Status { QUEUED, SENT, DELIVERED, FAILED }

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

    @Column(name = "template_id", nullable = false)
    private UUID templateId;

    @Column(name = "device_id")
    private UUID deviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private Channel channel;

    @Column(name = "destination_key", nullable = false)
    private String destinationKey;

    @Column(name = "event_key", nullable = false)
    private String eventKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Builder
    private Notification(
            UUID gameId,
            UUID accountId,
            UUID templateId,
            UUID deviceId,
            Channel channel,
            String destinationKey,
            String eventKey,
            Status status,
            LocalDateTime scheduledAt,
            LocalDateTime sentAt,
            LocalDateTime deliveredAt) {
        this.gameId = gameId;
        this.accountId = accountId;
        this.templateId = templateId;
        this.deviceId = deviceId;
        this.channel = channel;
        this.destinationKey = destinationKey;
        this.eventKey = eventKey;
        this.status = status;
        this.scheduledAt = scheduledAt;
        this.sentAt = sentAt;
        this.deliveredAt = deliveredAt;
    }
}
