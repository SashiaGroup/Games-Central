package ir.sashia.games.central.game;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "games")
public record Games(
        @Id
        Long id,
        String name,
        @CreatedDate
        LocalDateTime createdAt
) {
}
