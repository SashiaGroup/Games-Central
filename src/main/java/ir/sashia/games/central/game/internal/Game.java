package ir.sashia.games.central.game.internal;

import ir.sashia.games.central.shared.text.PersianTextConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(schema = "game", name = "games")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Game {

    public enum Status { ACTIVE, MAINTENANCE, RETIRED }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Version
    private long version;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "name", nullable = false)
    @Convert(converter = PersianTextConverter.class)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    void update(String name, Status status) {
        this.name = name;
        this.status = status;
    }

    @Builder
    private Game(
            String code,
            String name,
            Status status) {
        this.code = code;
        this.name = name;
        this.status = status;
    }
}
