package ir.sashia.games.central.catalog.internal;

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
@Table(schema = "catalog", name = "currency_definitions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CurrencyDefinition {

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

    @Column(name = "name", nullable = false)
    @Convert(converter = PersianTextConverter.class)
    private String name;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Builder
    private CurrencyDefinition(
            UUID gameId,
            String code,
            String name,
            boolean active) {
        this.gameId = gameId;
        this.code = code;
        this.name = name;
        this.active = active;
    }
}
