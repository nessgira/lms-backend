package be.winx.lms_backend.submodule;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.module.domain.LearningModule;
import be.winx.lms_backend.module.repository.ModuleRepository;
import be.winx.lms_backend.submodule.domain.ModuleSubmodule;
import be.winx.lms_backend.submodule.domain.ModuleSubmoduleId;
import be.winx.lms_backend.submodule.domain.Submodule;
import be.winx.lms_backend.submodule.repository.ModuleSubmoduleRepository;
import be.winx.lms_backend.submodule.repository.SubmoduleRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SubmoduleCreationE2ETest extends E2ETestBase {

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private SubmoduleRepository submoduleRepository;

    @Autowired
    private ModuleSubmoduleRepository moduleSubmoduleRepository;

    @Test
    void coach_canCreateSubmoduleLinkedToModule() throws Exception {
        LearningModule module = moduleRepository.save(new LearningModule("Java Fundamentals"));

        MvcResult result = mockMvc.perform(post("/api/submodules")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Object-Oriented Programming", "moduleId": "%s"}
                                """.formatted(module.getId())))
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.id").isNotEmpty(),
                        jsonPath("$.name").value("Object-Oriented Programming"))
                .andReturn();

        UUID submoduleId = UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        Submodule saved = submoduleRepository.findById(submoduleId).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Object-Oriented Programming");

        ModuleSubmodule link = moduleSubmoduleRepository
                .findById(new ModuleSubmoduleId(module.getId(), submoduleId)).orElseThrow();
        assertThat(link.getPosition()).isZero();
    }
}
