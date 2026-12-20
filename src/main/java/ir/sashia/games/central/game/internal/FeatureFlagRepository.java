package ir.sashia.games.central.game.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface FeatureFlagRepository extends JpaRepository<FeatureFlag, UUID> {
    List<FeatureFlag> findByGameIdOrderByCode(UUID gameId);
    Optional<FeatureFlag> findByGameIdAndCode(UUID gameId, String code);
}
