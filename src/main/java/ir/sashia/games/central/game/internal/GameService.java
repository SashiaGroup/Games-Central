package ir.sashia.games.central.game.internal;

import ir.sashia.games.central.shared.api.ApiException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;
import java.util.stream.Collectors;

import static ir.sashia.games.central.game.internal.GameModels.*;
import static ir.sashia.games.central.shared.api.ApiException.Reason.CONFLICT;
import static ir.sashia.games.central.shared.api.ApiException.Reason.NOT_FOUND;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GameService {

    private final ObjectMapper json;
    private final GameRepository games;
    private final EntityManager entities;
    private final FeatureFlagRepository flags;
    private final GameVersionRepository builds;
    private final GameConfigRepository configs;
    private final GamePlatformRepository platforms;

    @Transactional
    public Summary register(Register request) {
        var game = Game.builder().code(request.code()).name(request.name().strip())
                .status(Game.Status.MAINTENANCE).build();
        try {
            games.saveAndFlush(game);
        } catch (DataIntegrityViolationException duplicate) {
            throw new ApiException(CONFLICT);
        }
        // Reload the stored name after Persian text conversion.
        entities.refresh(game);
        return Summary.from(game);
    }

    public Games list(Pageable page) {
        var result = games.findAll(PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by("code")));
        return new Games(result.map(Summary::from).getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements());
    }

    public Details details(UUID id) {
        var game = games.findById(id).orElseThrow(() -> new ApiException(NOT_FOUND));
        var entries = platforms.findByGameIdOrderByPlatform(id);
        var names = entries.stream().collect(Collectors.toMap(GamePlatform::getId, GamePlatform::getPlatform));
        return new Details(Summary.from(game),
                entries.stream().map(p -> new PlatformView(p.getPlatform(), p.isEnabled())).toList(),
                builds.findByGameIdOrderByBuildNumberDesc(id).stream()
                        .map(v -> view(names.get(v.getPlatformId()), v)).toList(),
                flags.findByGameIdOrderByCode(id).stream().map(f -> new Flag(f.getCode(), f.isEnabled())).toList(),
                configs.findFirstByGameIdOrderByRevisionDesc(id).map(this::revision).orElse(null));
    }

    @Transactional
    public Summary update(UUID id, Update request) {
        var game = writableGame(id);
        if (game.getVersion() != request.version()) {
            throw new ApiException(CONFLICT);
        }
        game.update(request.name().strip(), request.status());
        games.flush();
        entities.refresh(game);
        return Summary.from(game);
    }

    @Transactional
    public PlatformView setPlatform(UUID id, GamePlatform.Platform platform, boolean enabled) {
        writableGame(id);
        var entry = platforms.findByGameIdAndPlatform(id, platform)
                .orElseGet(() -> GamePlatform.builder().gameId(id).platform(platform).build());
        entry.setEnabled(enabled);
        platforms.save(entry);
        return new PlatformView(platform, enabled);
    }

    @Transactional
    public Build setBuild(UUID id, GamePlatform.Platform platform, long number, Release release) {
        writableGame(id);
        var entry = platforms.findByGameIdAndPlatform(id, platform)
                .orElseThrow(() -> new ApiException(NOT_FOUND));
        var build = builds.findByGameIdAndPlatformIdAndBuildNumber(id, entry.getId(), number)
                .orElseGet(() -> GameVersion.builder().gameId(id).platformId(entry.getId())
                        .buildNumber(number).versionName(release.versionName().strip()).build());
        if (!build.getVersionName().equals(release.versionName().strip())) {
            throw new ApiException(CONFLICT);
        }
        build.setSupported(release.supported());
        return view(platform, builds.save(build));
    }

    private Build view(GamePlatform.Platform platform, GameVersion build) {
        return new Build(platform, build.getBuildNumber(), build.getVersionName(), build.isSupported());
    }

    @Transactional
    public Flag setFlag(UUID id, String code, boolean enabled) {
        writableGame(id);
        var flag = flags.findByGameIdAndCode(id, code)
                .orElseGet(() -> FeatureFlag.builder().gameId(id).code(code).build());
        flag.setEnabled(enabled);
        flags.save(flag);
        return new Flag(code, enabled);
    }

    @Transactional
    public Revision publish(UUID id, Publish request) {
        writableGame(id);
        long current = configs.findFirstByGameIdOrderByRevisionDesc(id).map(GameConfig::getRevision).orElse(0L);
        if (current != request.expectedRevision()) {
            throw new ApiException(CONFLICT);
        }
        var config = GameConfig.builder().gameId(id).revision(current + 1)
                .configuration(json.writeValueAsString(request.configuration())).build();
        return revision(configs.saveAndFlush(config));
    }

    public Revision revision(UUID id, long number) {
        return configs.findByGameIdAndRevision(id, number).map(this::revision)
                .orElseThrow(() -> new ApiException(NOT_FOUND));
    }

    private Revision revision(GameConfig config) {
        return new Revision(config.getRevision(),
                json.readValue(config.getConfiguration(), tools.jackson.databind.node.ObjectNode.class),
                config.getCreatedAt());
    }

    public Compatibility compatibility(String code, GamePlatform.Platform platform, long number) {
        var game = games.findByCode(code).orElseThrow(() -> new ApiException(NOT_FOUND));
        var entry = platforms.findByGameIdAndPlatform(game.getId(), platform);
        boolean enabled = entry.map(GamePlatform::isEnabled).orElse(false);
        boolean supported = entry.flatMap(p -> builds.findByGameIdAndPlatformIdAndBuildNumber(
                game.getId(), p.getId(), number)).map(GameVersion::isSupported).orElse(false);
        return new Compatibility(game.getId(), game.getStatus(), enabled, supported,
                game.getStatus() == Game.Status.ACTIVE && enabled && supported);
    }

    // Serialize changes to child resources with retirement and revision allocation.
    private Game writableGame(UUID id) {
        var game = games.lockById(id).orElseThrow(() -> new ApiException(NOT_FOUND));
        if (game.getStatus() == Game.Status.RETIRED) {
            throw new ApiException(CONFLICT);
        }
        return game;
    }
}
