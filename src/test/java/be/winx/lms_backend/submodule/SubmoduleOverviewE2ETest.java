package be.winx.lms_backend.submodule;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.module.domain.LearningModule;
import be.winx.lms_backend.module.repository.ModuleRepository;
import be.winx.lms_backend.submodule.domain.ModuleSubmodule;
import be.winx.lms_backend.submodule.domain.Submodule;
import be.winx.lms_backend.submodule.repository.ModuleSubmoduleRepository;
import be.winx.lms_backend.submodule.repository.SubmoduleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy paths for listing submodules: the submodules of a module and the coach's submodule library.
 */
class SubmoduleOverviewE2ETest extends E2ETestBase {

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private SubmoduleRepository submoduleRepository;

    @Autowired
    private ModuleSubmoduleRepository moduleSubmoduleRepository;

    @Test
    void coach_canGetSubmodulesOfModule_inModuleOrder() throws Exception {
        LearningModule module = moduleRepository.save(new LearningModule("Java Fundamentals"));
        Submodule streams = submoduleRepository.save(new Submodule("Streams"));
        Submodule generics = submoduleRepository.save(new Submodule("Generics"));
        moduleSubmoduleRepository.save(new ModuleSubmodule(module, streams, 0));
        moduleSubmoduleRepository.save(new ModuleSubmodule(module, generics, 1));

        mockMvc.perform(get("/api/modules/{moduleId}/submodules", module.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach")))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.length()").value(2),
                        jsonPath("$[0].id").value(streams.getId().toString()),
                        jsonPath("$[0].name").value("Streams"),
                        jsonPath("$[1].id").value(generics.getId().toString()),
                        jsonPath("$[1].name").value("Generics"));
    }

    @Test
    void coach_canGetAllSubmodules_includingUnlinkedOnes() throws Exception {
        Submodule unlinked = submoduleRepository.save(new Submodule("Lambdas"));

        mockMvc.perform(get("/api/submodules")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach")))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.length()").value(1),
                        jsonPath("$[0].id").value(unlinked.getId().toString()));
    }
}
