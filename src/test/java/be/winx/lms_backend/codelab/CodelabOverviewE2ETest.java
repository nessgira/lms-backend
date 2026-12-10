package be.winx.lms_backend.codelab;

import be.winx.lms_backend.codelab.domain.Codelab;
import be.winx.lms_backend.codelab.domain.SubmoduleCodelab;
import be.winx.lms_backend.codelab.repository.CodelabRepository;
import be.winx.lms_backend.codelab.repository.SubmoduleCodelabRepository;
import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.submodule.domain.Submodule;
import be.winx.lms_backend.submodule.repository.SubmoduleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy paths for listing codelabs: the codelabs of a submodule and the coach's codelab library.
 */
class CodelabOverviewE2ETest extends E2ETestBase {

    @Autowired
    private SubmoduleRepository submoduleRepository;

    @Autowired
    private CodelabRepository codelabRepository;

    @Autowired
    private SubmoduleCodelabRepository submoduleCodelabRepository;

    @Test
    void coach_canGetCodelabsOfSubmodule_inSubmoduleOrder() throws Exception {
        Submodule submodule = submoduleRepository.save(new Submodule("Object-Oriented Programming"));
        Codelab writeTest = codelabRepository.save(new Codelab("Write a test", "Test your class.", null));
        Codelab createClass = codelabRepository.save(new Codelab("Create a class", "Learn how to create a class.", null));
        submoduleCodelabRepository.save(new SubmoduleCodelab(submodule, writeTest, 0));
        submoduleCodelabRepository.save(new SubmoduleCodelab(submodule, createClass, 1));

        mockMvc.perform(get("/api/submodules/{submoduleId}/codelabs", submodule.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach")))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.length()").value(2),
                        jsonPath("$[0].id").value(writeTest.getId().toString()),
                        jsonPath("$[0].name").value("Write a test"),
                        jsonPath("$[1].id").value(createClass.getId().toString()),
                        jsonPath("$[1].name").value("Create a class"));
    }

    @Test
    void coach_canGetAllCodelabs_includingUnlinkedOnes() throws Exception {
        Codelab unlinked = codelabRepository.save(new Codelab("Use an interface", "Learn how to use an interface.", null));

        mockMvc.perform(get("/api/codelabs")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach")))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$[*].id", hasItem(unlinked.getId().toString())));
    }
}
