package ir.sashia.games.central.identity.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class AccessTokens implements OAuth2TokenValidator<Jwt> {
    private final JwtSettings settings;
    private final JwtEncoder encoder;
    private final SessionAccess sessions;
    private final Clock clock;

    String issue(Session session) {
        if (!sessions.isActive(session.getGameId(), session.getAccountId(), session.getId())) {
            throw new IllegalStateException("An active session is required");
        }
        var now = clock.instant();
        var claims = JwtClaimsSet.builder()
                .issuer(settings.issuer()).audience(List.of(settings.audience()))
                .subject(session.getAccountId().toString())
                .claim("game_id", session.getGameId().toString())
                .claim("sid", session.getId().toString())
                .claim("token_use", "access")
                .issuedAt(now).expiresAt(now.plus(settings.lifetime()))
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        if ("access".equals(jwt.getClaim("token_use")) && jwt.getAudience() != null
                && jwt.getAudience().contains(settings.audience())
                && jwt.getExpiresAt() != null && jwt.getExpiresAt().isAfter(clock.instant())) {
            try {
                if (sessions.isActive(id(jwt, "game_id"), id(jwt, "sub"), id(jwt, "sid"))) {
                    return OAuth2TokenValidatorResult.success();
                }
            } catch (IllegalArgumentException ignored) {
                // Missing or malformed identifiers invalidate the token.
            }
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
    }

    private static UUID id(Jwt jwt, String claim) {
        if (!(jwt.getClaim(claim) instanceof String value)) {
            throw new IllegalArgumentException("Missing identifier");
        }
        UUID id = UUID.fromString(value);
        if (!id.toString().equals(value)) {
            throw new IllegalArgumentException("Invalid identifier");
        }
        return id;
    }
}
