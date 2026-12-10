package be.winx.lms_backend.codelab;

import be.winx.lms_backend.codelab.domain.Codelab;
import be.winx.lms_backend.codelab.domain.SubmoduleCodelab;
import be.winx.lms_backend.codelab.domain.SubmoduleCodelabId;
import be.winx.lms_backend.codelab.repository.CodelabRepository;
import be.winx.lms_backend.codelab.repository.SubmoduleCodelabRepository;
import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.submodule.domain.Submodule;
import be.winx.lms_backend.submodule.repository.SubmoduleRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CodelabCreationE2ETest extends E2ETestBase {

    @Autowired
    private CodelabRepository codelabRepository;

    @Autowired
    private SubmoduleRepository submoduleRepository;

    @Autowired
    private SubmoduleCodelabRepository submoduleCodelabRepository;

    @Test
    void coach_canCreateCodelabLinkedToSubmodule() throws Exception {
        Submodule submodule = submoduleRepository.save(new Submodule("Object-Oriented Programming"));

        MvcResult result = mockMvc.perform(post("/api/codelabs")
                .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Create a class", "description": "In this exercise you learn how to create a class in the following way...",
                        "url": "", "submoduleId": "%s"}
                        """.formatted(submodule.getId())))
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.id").isNotEmpty(),
                        jsonPath("$.name").value("Create a class"),
                        jsonPath("$.description").value("In this exercise you learn how to create a class in the following way..."))
                .andReturn();

        UUID codelabId = UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        Codelab saved = codelabRepository.findById(codelabId).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Create a class");

        SubmoduleCodelab link = submoduleCodelabRepository
                .findById(new SubmoduleCodelabId(submodule.getId(), codelabId)).orElseThrow();
        assertThat(link.getPosition()).isZero();

    }

}
