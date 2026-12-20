package ir.sashia.games.central.notification.internal;

import ir.sashia.games.central.shared.text.PersianTextConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
@Table(schema = "notification", name = "notification_templates")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationTemplate {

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

    @Column(name = "locale", nullable = false)
    private String locale;

    @Column(name = "body", nullable = false, columnDefinition = "text")
    @Convert(converter = PersianTextConverter.class)
    private String body;

    @Builder
    private NotificationTemplate(
            UUID gameId,
            String code,
            String locale,
            String body) {
        this.gameId = gameId;
        this.code = code;
        this.locale = locale;
        this.body = body;
    }
}
