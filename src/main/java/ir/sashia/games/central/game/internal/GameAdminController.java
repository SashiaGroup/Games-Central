package ir.sashia.games.central.game.internal;

import ir.sashia.games.central.shared.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static ir.sashia.games.central.game.internal.GameModels.*;

@RestController
@RequestMapping("/api/admin/v1/games")
@RequiredArgsConstructor
class GameAdminController {
    private final GameService games;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<Summary> register(@Valid @RequestBody Register request) {
        return ApiResponse.of(games.register(request));
    }

    @GetMapping
    ApiResponse<Games> list(Pageable page) {
        return ApiResponse.of(games.list(page));
    }

    @GetMapping("/{id}")
    ApiResponse<Details> details(@PathVariable UUID id) {
        return ApiResponse.of(games.details(id));
    }

    @PutMapping("/{id}")
    ApiResponse<Summary> update(@PathVariable UUID id, @Valid @RequestBody Update request) {
        return ApiResponse.of(games.update(id, request));
    }

    @PutMapping("/{id}/platforms/{platform}")
    ApiResponse<PlatformView> platform(@PathVariable UUID id, @PathVariable GamePlatform.Platform platform,
                                       @Valid @RequestBody Toggle request) {
        return ApiResponse.of(games.setPlatform(id, platform, request.enabled()));
    }

    @PutMapping("/{id}/platforms/{platform}/builds/{number}")
    ApiResponse<Build> build(@PathVariable UUID id, @PathVariable GamePlatform.Platform platform,
                             @PathVariable @PositiveOrZero long number, @Valid @RequestBody Release request) {
        return ApiResponse.of(games.setBuild(id, platform, number, request));
    }

    @PutMapping("/{id}/features/{code}")
    ApiResponse<Flag> feature(@PathVariable UUID id, @PathVariable @Pattern(regexp = CODE) String code,
                              @Valid @RequestBody Toggle request) {
        return ApiResponse.of(games.setFlag(id, code, request.enabled()));
    }

    @PostMapping("/{id}/configurations")
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<Revision> publish(@PathVariable UUID id, @Valid @RequestBody Publish request) {
        return ApiResponse.of(games.publish(id, request));
    }

    @GetMapping("/{id}/configurations/{number}")
    ApiResponse<Revision> revision(@PathVariable UUID id, @PathVariable @Positive long number) {
        return ApiResponse.of(games.revision(id, number));
    }
}
