package be.winx.lms_backend.codelab;

import be.winx.lms_backend.codelab.domain.Codelab;
import be.winx.lms_backend.codelab.repository.CodelabRepository;
import be.winx.lms_backend.common.E2ETestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for COD-2: a coach edits the details of a codelab,
 * and loading the codelab again shows the new details.
 */
class CodelabUpdateE2ETest extends E2ETestBase {

    @Autowired
    private CodelabRepository codelabRepository;

    @Test
    void coach_canUpdateCodelab() throws Exception {
        Codelab codelab = codelabRepository.save(
                new Codelab("Create a class", "Learn how to create a class.", "https://old.example.com"));
        String coach = bearerTokenFor(UUID.randomUUID(), "coach");

        mockMvc.perform(put("/api/codelabs/{id}", codelab.getId())
                        .header(HttpHeaders.AUTHORIZATION, coach)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Create a record",
                                 "description": "Learn how to create a record.",
                                 "url": "https://new.example.com"}
                                """))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.id").value(codelab.getId().toString()),
                        jsonPath("$.name").value("Create a record"));

        mockMvc.perform(get("/api/codelabs/{id}", codelab.getId())
                        .header(HttpHeaders.AUTHORIZATION, coach))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.name").value("Create a record"),
                        jsonPath("$.description").value("Learn how to create a record."),
                        jsonPath("$.url").value("https://new.example.com"));
    }
}
