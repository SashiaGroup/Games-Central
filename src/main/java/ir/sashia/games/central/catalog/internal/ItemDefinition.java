package ir.sashia.games.central.catalog.internal;

import ir.sashia.games.central.shared.text.PersianTextConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
@Table(schema = "catalog", name = "item_definitions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemDefinition {

    public enum Ownership { STACKABLE, UNIQUE }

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

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "title", nullable = false)
    @Convert(converter = PersianTextConverter.class)
    private String title;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "ownership", nullable = false)
    private Ownership ownership;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Builder
    private ItemDefinition(
            UUID gameId,
            UUID categoryId,
            String code,
            String title,
            Ownership ownership,
            boolean active) {
        this.gameId = gameId;
        this.categoryId = categoryId;
        this.code = code;
        this.title = title;
        this.ownership = ownership;
        this.active = active;
    }
}
