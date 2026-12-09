package be.winx.lms_backend.common.api;

import be.winx.lms_backend.common.E2ETestBase;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The API contract is public, so the frontend and Swagger UI can load it without a token.
 */
class ApiContractE2ETest extends E2ETestBase {

    @Test
    void anyone_canDownloadTheApiContract() throws Exception {
        mockMvc.perform(get("/openapi/lms-api.yml"))
                .andExpectAll(
                        status().isOk(),
                        content().string(containsString("title: Winx LMS API")));
    }
}
