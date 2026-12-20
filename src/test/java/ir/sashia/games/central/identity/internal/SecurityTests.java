package ir.sashia.games.central.identity.internal;

import ir.sashia.games.central.game.internal.Game;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "central.cors.allowed-origins=https://game.example")
@Transactional
@ActiveProfiles("test")
class SecurityTests {
    private static final String ME = "/api/v1/games/{gameId}/me";

    @Autowired EntityManager entities;
    @Autowired AccessTokens tokens;
    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void productionRequiresAnExplicitSigningKeyEvenWhenDevIsAlsoActive() {
        var env = new MockEnvironment();
        env.setActiveProfiles("prod", "dev");
        assertThatThrownBy(() -> new SecurityConfiguration().jwtKey("", env))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("CENTRAL_JWT_SECRET");
    }

    @Test
    void preflightAllowsOnlyConfiguredApiOrigins() throws Exception {
        mvc.perform(options(ME, "game").header("Origin", "https://game.example")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://game.example"));
        mvc.perform(options(ME, "game").header("Origin", "https://other.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        mvc.perform(get(ME, "game").header("Origin", "https://game.example"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requiresBearerAuthentication() throws Exception {
        mvc.perform(get(ME, "game").header("Accept-Language", "fa-IR"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.detail").value("توکن دسترسی معتبر لازم است."))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mvc.perform(get(ME, "game").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void guestIsBoundToOneGameAndRevocationTakesEffectImmediately() throws Exception {
        var session = session(Account.Type.GUEST);
        var bearer = "Bearer " + tokens.issue(session);
        mvc.perform(get("/api/admin/v1/games").header("Authorization", bearer))
                .andExpect(status().isForbidden());
        mvc.perform(get(ME, session.getGameId()).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accountId").value(session.getAccountId().toString()))
                .andExpect(jsonPath("$.data.gameId").value(session.getGameId().toString()));
        mvc.perform(get(ME, game("B").getId()).header("Authorization", bearer))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        entities.createQuery("update Session s set s.revokedAt = :now where s.id = :id")
                .setParameter("now", LocalDateTime.now()).setParameter("id", session.getId()).executeUpdate();
        mvc.perform(get(ME, session.getGameId()).header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void activeBanBlocksARegisteredAccount() throws Exception {
        var session = session(Account.Type.REGISTERED);
        var bearer = "Bearer " + tokens.issue(session);
        entities.persist(AccountBan.builder().gameId(session.getGameId()).accountId(session.getAccountId())
                .startsAt(LocalDateTime.now().minusMinutes(1)).reason("test").build());
        mvc.perform(get(ME, session.getGameId()).header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }

    private Game game(String code) {
        var game = Game.builder().name(code).code(code).status(Game.Status.ACTIVE).build();
        entities.persist(game);
        return game;
    }

    private Session session(Account.Type type) {
        var game = game("A");
        var account = Account.builder().gameId(game.getId()).type(type).status(Account.Status.ACTIVE)
                .onboardingKey("one").build();
        entities.persist(account);
        var session = Session.builder().gameId(game.getId()).accountId(account.getId())
                .refreshTokenHash("test").expiresAt(LocalDateTime.now().plusHours(1)).build();
        entities.persist(session);
        entities.flush();
        return session;
    }
}
