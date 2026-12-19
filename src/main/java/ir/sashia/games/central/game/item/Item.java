package ir.sashia.games.central.game.item;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "items")
public record Item(
        @Id
        Long id,
        String name,
        String title,
        Long shopId,
        @CreatedDate
        LocalDateTime createdAt
) {
}
