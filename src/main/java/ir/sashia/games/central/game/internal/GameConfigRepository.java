package ir.sashia.games.central.game.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface GameConfigRepository extends JpaRepository<GameConfig, UUID> {
    Optional<GameConfig> findFirstByGameIdOrderByRevisionDesc(UUID gameId);
    Optional<GameConfig> findByGameIdAndRevision(UUID gameId, long revision);
}
