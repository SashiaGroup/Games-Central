package ir.sashia.games.central.notification;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "notifications")
public record Notification(
        @Id
        Long id,
        NotificationType type,
        LocalDateTime sendAt,
        LocalDateTime receivedAt
) {
}
