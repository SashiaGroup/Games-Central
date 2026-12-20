package ir.sashia.games.central.game.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface GameVersionRepository extends JpaRepository<GameVersion, UUID> {
    List<GameVersion> findByGameIdOrderByBuildNumberDesc(UUID gameId);
    Optional<GameVersion> findByGameIdAndPlatformIdAndBuildNumber(UUID gameId, UUID platformId, long buildNumber);
}
