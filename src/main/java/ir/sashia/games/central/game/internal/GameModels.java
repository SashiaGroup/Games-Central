package ir.sashia.games.central.game.internal;

import jakarta.validation.constraints.*;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

final class GameModels {
    private GameModels() {}

    static final String CODE = "[a-z][a-z0-9_-]{0,63}";

    record Register(@NotBlank @Pattern(regexp = CODE) String code, @NotBlank @Size(max = 255) String name) {}
    record Update(@NotBlank @Size(max = 255) String name, @NotNull Game.Status status,
                  @NotNull @PositiveOrZero Long version) {}
    record Toggle(@NotNull Boolean enabled) {}
    record Release(@NotBlank @Size(max = 255) String versionName, @NotNull Boolean supported) {}
    record Publish(@NotNull @PositiveOrZero Long expectedRevision, @NotNull ObjectNode configuration) {}

    record Summary(UUID id, String code, String name, Game.Status status, long version, LocalDateTime createdAt) {
        static Summary from(Game game) {
            return new Summary(game.getId(), game.getCode(), game.getName(), game.getStatus(),
                    game.getVersion(), game.getCreatedAt());
        }
    }

    record Games(List<Summary> items, int page, int size, long total) {}
    record PlatformView(GamePlatform.Platform platform, boolean enabled) {}
    record Build(GamePlatform.Platform platform, long buildNumber, String versionName, boolean supported) {}
    record Flag(String code, boolean enabled) {}
    record Revision(long revision, ObjectNode configuration, LocalDateTime createdAt) {}
    record Details(Summary game, List<PlatformView> platforms, List<Build> builds, List<Flag> features,
                   Revision latestRevision) {}
    record Compatibility(UUID gameId, Game.Status status, boolean platformEnabled, boolean buildSupported,
                         boolean playable) {}
}
