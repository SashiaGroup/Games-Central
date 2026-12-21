package ir.sashia.games.central.game.internal;

import ir.sashia.games.central.shared.api.ApiResponse;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class GameClientController {
    private final GameService games;

    @GetMapping("/api/v1/games/{code}/compatibility")
    ApiResponse<GameModels.Compatibility> compatibility(@PathVariable String code,
            @RequestParam GamePlatform.Platform platform, @RequestParam @PositiveOrZero long build) {
        return ApiResponse.of(games.compatibility(code, platform, build));
    }
}
