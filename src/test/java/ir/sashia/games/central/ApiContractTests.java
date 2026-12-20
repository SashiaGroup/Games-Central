package ir.sashia.games.central;

import ir.sashia.games.central.shared.api.ApiException;
import ir.sashia.games.central.shared.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(ApiContractTests.SampleController.class)
class ApiContractTests {

    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void appliesPaginationLimitsAndLocalePreference() throws Exception {
        mvc.perform(get("/sample/pages")).andExpect(jsonPath("$.data").value(20));
        mvc.perform(get("/sample/pages").param("size", "500")).andExpect(jsonPath("$.data").value(100));
        mvc.perform(get("/sample/conflict").header("Accept-Language", "fr, fa;q=0.8"))
                .andExpect(jsonPath("$.detail").value("درخواست با وضعیت فعلی سازگار نیست."));
    }

    @Test
    void wrapsSuccess() throws Exception {
        mvc.perform(post("/sample").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Ali\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Ali"));
    }

    @Test
    void localizesBodyValidationWithoutEchoingInput() throws Exception {
        mvc.perform(post("/sample").header("Accept-Language", "fa-IR")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].code").value("REQUIRED"))
                .andExpect(jsonPath("$.errors[0].message").value("این فیلد الزامی است."));
    }

    @Test
    void validatesQueryParameters() throws Exception {
        mvc.perform(get("/sample").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("page"))
                .andExpect(jsonPath("$.errors[0].code").value("OUT_OF_RANGE"));
    }

    @Test
    void handlesMalformedJsonAndUnsupportedMethods() throws Exception {
        mvc.perform(post("/sample").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("UNREADABLE_BODY"));
        mvc.perform(delete("/sample")).andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("POST")))
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void separatesExpectedAndUnexpectedErrors() throws Exception {
        mvc.perform(get("/sample/conflict")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
        mvc.perform(get("/sample/failure")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(content().string(not(containsString("internal details"))));
    }

    @TestComponent
    @RestController
    @RequestMapping("/sample")
    static class SampleController {
        record Input(@NotBlank String name) {}

        @GetMapping("/pages")
        ApiResponse<Integer> pageSize(Pageable page) {
            return ApiResponse.of(page.getPageSize());
        }

        @PostMapping
        ApiResponse<Input> create(@Valid @RequestBody Input input) {
            return ApiResponse.of(input);
        }

        @GetMapping
        ApiResponse<Integer> list(@RequestParam @Min(1) int page) {
            return ApiResponse.of(page);
        }

        @GetMapping("/conflict")
        void conflict() {
            throw new ApiException(ApiException.Reason.CONFLICT);
        }

        @GetMapping("/failure")
        void failure() {
            throw new IllegalStateException("internal details");
        }
    }

}
