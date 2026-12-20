package ir.sashia.games.central;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"central.admin.enabled=true", "central.admin.username=operator"})
@ActiveProfiles("test")
class GameApiTests {
    private static final String AUTH = "/api/admin/v1/auth";
    private static final String GAMES = "/api/admin/v1/games";
    private static final String CHECK = "/api/v1/games/atlas/compatibility?platform=ANDROID&build=10";
    private static final String CREATE = "{\"code\":\"atlas\",\"name\":\"كيان\"}";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        String hash = new BCryptPasswordEncoder(4).encode("test-only");
        registry.add("central.admin.password-hash", () -> hash);
    }

    @Autowired ObjectMapper json;
    private MockMvc mvc;
    private final MockHttpSession session = new MockHttpSession();
    private String csrf;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context) throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        csrf = csrfToken();
        mvc.perform(post(AUTH + "/login").session(session).header("X-CSRF-TOKEN", csrf)
                        .param("username", "operator").param("password", "test-only"))
                .andExpect(status().isNoContent());
        csrf = csrfToken();
    }

    private String csrfToken() throws Exception {
        var response = mvc.perform(get(AUTH + "/csrf").session(session))
                .andExpect(status().isOk()).andReturn().getResponse();
        return json.readTree(response.getContentAsByteArray()).get("data").asString();
    }

    private ResultActions write(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.session(session).header("X-CSRF-TOKEN", csrf)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String register(String body) throws Exception {
        var response = write(post(GAMES), body).andExpect(status().isCreated()).andReturn().getResponse();
        return GAMES + "/" + json.readTree(response.getContentAsByteArray()).at("/data/id").asString();
    }

    @Test
    void requiresAuthenticationAndCsrf() throws Exception {
        mvc.perform(get(GAMES)).andExpect(status().isUnauthorized());
        mvc.perform(post(GAMES).session(session).contentType(MediaType.APPLICATION_JSON).content(CREATE))
                .andExpect(status().isForbidden());
        write(post(GAMES), "{\"code\":\"Bad code\",\"name\":\"\"}").andExpect(status().isBadRequest());
        mvc.perform(post(AUTH + "/logout").session(session).header("X-CSRF-TOKEN", csrf))
                .andExpect(status().isNoContent());
    }

    @Test
    void managesGameAndBuildLifecycle() throws Exception {
        String game = register(CREATE);
        write(post(GAMES), CREATE).andExpect(status().isConflict());
        mvc.perform(get(GAMES).session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[?(@.code == 'atlas')]").isNotEmpty());
        mvc.perform(get(game).session(session)).andExpect(jsonPath("$.data.game.name").value("کیان"))
                .andExpect(jsonPath("$.data.game.status").value("MAINTENANCE"));
        var platform = game + "/platforms/ANDROID";
        var build = platform + "/builds/10";
        String release = "{\"versionName\":\"1.0\",\"supported\":true}";
        write(put(build), release).andExpect(status().isNotFound());
        write(put(platform), "{\"enabled\":true}").andExpect(status().isOk());
        write(put(build), release).andExpect(status().isOk());
        mvc.perform(get(CHECK)).andExpect(status().isOk()).andExpect(jsonPath("$.data.playable").value(false));
        String active = "{\"name\":\"Atlas\",\"status\":\"ACTIVE\",\"version\":0}";
        write(put(game), active).andExpect(status().isOk()).andExpect(jsonPath("$.data.version").value(1));
        write(put(game), active).andExpect(status().isConflict());
        mvc.perform(get(CHECK)).andExpect(jsonPath("$.data.playable").value(true));
        write(put(build), release.replace("true", "false")).andExpect(status().isOk());
        mvc.perform(get(CHECK)).andExpect(jsonPath("$.data.playable").value(false));
        write(put(game), "{\"name\":\"Atlas\",\"status\":\"RETIRED\",\"version\":1}").andExpect(status().isOk());
        write(put(platform), "{\"enabled\":false}").andExpect(status().isConflict());
    }

    @Test
    void isolatesFlagsAndImmutableConfigurationRevisions() throws Exception {
        String game = register(CREATE.replace("atlas", "one"));
        String other = register(CREATE.replace("atlas", "two"));
        write(put(game + "/features/events"), "{\"enabled\":true}").andExpect(status().isOk());
        String configs = game + "/configurations";
        String first = "{\"expectedRevision\":0,\"configuration\":{\"limit\":5}}";
        write(post(configs), first).andExpect(status().isCreated());
        write(post(configs), first).andExpect(status().isConflict());
        write(post(configs), "{\"expectedRevision\":1,\"configuration\":{\"limit\":9}}")
                .andExpect(status().isCreated());
        mvc.perform(get(game).session(session)).andExpect(jsonPath("$.data.features[0].enabled").value(true))
                .andExpect(jsonPath("$.data.latestRevision.configuration.limit").value(9));
        mvc.perform(get(configs + "/1").session(session)).andExpect(jsonPath("$.data.configuration.limit").value(5));
        mvc.perform(get(other + "/configurations/1").session(session)).andExpect(status().isNotFound());
        mvc.perform(get(other).session(session)).andExpect(jsonPath("$.data.features").isEmpty());
        mvc.perform(get(CHECK.replace("atlas", "one"))).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("limit"))));
    }
}
