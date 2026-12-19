package ir.sashia.games.central.game;

import org.springframework.data.annotation.Id;

public record Currency(
        @Id
        Long id,
        Long gameId,
        String name,
        String details
) {
}
