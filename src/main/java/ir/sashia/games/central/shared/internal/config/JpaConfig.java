package ir.sashia.games.central.shared.internal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;
import java.util.UUID;

@Configuration(proxyBeanMethods = false)
@EnableJpaAuditing(auditorAwareRef = "accountAuditor", setDates = false)
class JpaConfig {

    @Bean
    AuditorAware<UUID> accountAuditor() {
        return () -> {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication instanceof JwtAuthenticationToken jwt && jwt.isAuthenticated()) {
                return Optional.of(UUID.fromString(jwt.getToken().getSubject()));
            }
            return Optional.empty();
        };
    }
}