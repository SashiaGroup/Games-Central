package ir.sashia.games.central.identity.internal;

import ir.sashia.games.central.shared.api.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "central.admin.enabled", havingValue = "true")
class GameAdminSecurity {
    private static final String AUTH = "/api/admin/v1/auth";

    @Bean
    @Order(1)
    SecurityFilterChain adminChain(HttpSecurity http, SecurityErrors errors,
            @Value("${central.admin.username}") String username,
            @Value("${central.admin.password-hash}") String hash) throws Exception {
        if (username.isBlank() || !hash.matches("[$]2[aby][$][0-9]{2}[$][./A-Za-z0-9]{53}")) {
            throw new IllegalStateException("Configure an administrator username and BCrypt password hash");
        }
        var admin = User.withUsername(username).password(hash).authorities("GAME_ADMIN").build();
        var provider = new DaoAuthenticationProvider(new InMemoryUserDetailsManager(admin));
        provider.setPasswordEncoder(new BCryptPasswordEncoder());

        return http.securityMatcher("/api/admin/**")
                .authenticationManager(new ProviderManager(provider))
                .requestCache(cache -> cache.disable())
                .authorizeHttpRequests(routes -> routes
                        .requestMatchers(HttpMethod.GET, AUTH + "/csrf").permitAll()
                        .requestMatchers("/api/admin/v1/games", "/api/admin/v1/games/**").hasAuthority("GAME_ADMIN")
                        .anyRequest().denyAll())
                .exceptionHandling(handler -> handler
                        .authenticationEntryPoint(errors::adminUnauthorized).accessDeniedHandler(errors))
                .formLogin(login -> login.loginPage(AUTH + "/login").loginProcessingUrl(AUTH + "/login")
                        .successHandler((req, res, auth) -> res.setStatus(HttpServletResponse.SC_NO_CONTENT))
                        .failureHandler(errors::adminUnauthorized))
                .logout(logout -> logout.logoutUrl(AUTH + "/logout")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(HttpServletResponse.SC_NO_CONTENT)))
                .build();
    }

    @RestController
    static class CsrfController {
        @GetMapping(AUTH + "/csrf")
        ApiResponse<String> token(CsrfToken token) {
            return ApiResponse.of(token.getToken());
        }
    }
}
