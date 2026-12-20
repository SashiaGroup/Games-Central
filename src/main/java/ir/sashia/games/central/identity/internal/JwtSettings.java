package ir.sashia.games.central.identity.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties("central.jwt")
record JwtSettings(@NotBlank String issuer,
                   @NotBlank String audience,
                   @NotNull Duration lifetime) {

    JwtSettings {
        if (lifetime == null || lifetime.compareTo(Duration.ofSeconds(1)) < 0) {
            throw new IllegalArgumentException("JWT lifetime must be at least one second");
        }
    }
}
