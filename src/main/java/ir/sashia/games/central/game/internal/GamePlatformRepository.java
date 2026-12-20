package ir.sashia.games.central.game.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface GamePlatformRepository extends JpaRepository<GamePlatform, UUID> {
    List<GamePlatform> findByGameIdOrderByPlatform(UUID gameId);
    Optional<GamePlatform> findByGameIdAndPlatform(UUID gameId, GamePlatform.Platform platform);
}
