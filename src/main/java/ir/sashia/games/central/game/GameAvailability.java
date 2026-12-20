package ir.sashia.games.central.game;

import ir.sashia.games.central.game.internal.Game;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GameAvailability {
    private final EntityManager entities;

    public boolean isActive(UUID gameId) {
        Game game = entities.find(Game.class, gameId);
        return game != null && game.getStatus() == Game.Status.ACTIVE;
    }
}
