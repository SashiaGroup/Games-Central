package ir.sashia.games.central.game;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "currencies")
public record Currency(
        @Id
        Long id,
        Long gameId,
        String name,
        String details
) {
}
