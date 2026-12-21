package ir.sashia.games.central.identity.internal;

import ir.sashia.games.central.shared.api.ApiResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
class CurrentAccountController {

    record CurrentAccount(UUID gameId, UUID accountId) {}

    @GetMapping("/api/v1/games/{gameId}/me")
    ApiResponse<CurrentAccount> currentAccount(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.of(
                new CurrentAccount(UUID.fromString(jwt.getClaimAsString("game_id")),
                UUID.fromString(jwt.getSubject()))
        );
    }
}
