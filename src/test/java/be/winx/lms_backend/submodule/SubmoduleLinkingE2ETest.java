package be.winx.lms_backend.submodule;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.module.domain.LearningModule;
import be.winx.lms_backend.module.repository.ModuleRepository;
import be.winx.lms_backend.submodule.domain.ModuleSubmodule;
import be.winx.lms_backend.submodule.domain.ModuleSubmoduleId;
import be.winx.lms_backend.submodule.domain.Submodule;
import be.winx.lms_backend.submodule.repository.ModuleSubmoduleRepository;
import be.winx.lms_backend.submodule.repository.SubmoduleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for shared submodules (docs/domain-rules.md §3): a coach links a submodule to a second
 * module and unlinks it from the first one; the submodule itself stays.
 */
class SubmoduleLinkingE2ETest extends E2ETestBase {

    private static final String LINK_PATH = "/api/modules/{moduleId}/submodules/{submoduleId}";

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private SubmoduleRepository submoduleRepository;

    @Autowired
    private ModuleSubmoduleRepository moduleSubmoduleRepository;

    @Test
    void coach_canLinkSubmoduleToAnotherModule_andUnlinkItFromTheFirst() throws Exception {
        LearningModule fundamentals = moduleRepository.save(new LearningModule("Java Fundamentals"));
        LearningModule advanced = moduleRepository.save(new LearningModule("Advanced Java"));
        Submodule generics = submoduleRepository.save(new Submodule("Generics"));
        Submodule oop = submoduleRepository.save(new Submodule("Object-Oriented Programming"));
        moduleSubmoduleRepository.save(new ModuleSubmodule(advanced, generics, 0));
        moduleSubmoduleRepository.save(new ModuleSubmodule(fundamentals, oop, 0));
        String coachToken = bearerTokenFor(UUID.randomUUID(), "coach");

        mockMvc.perform(put(LINK_PATH, advanced.getId(), oop.getId())
                        .header(HttpHeaders.AUTHORIZATION, coachToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete(LINK_PATH, fundamentals.getId(), oop.getId())
                        .header(HttpHeaders.AUTHORIZATION, coachToken))
                .andExpect(status().isNoContent());

        ModuleSubmodule newLink = moduleSubmoduleRepository
                .findById(new ModuleSubmoduleId(advanced.getId(), oop.getId())).orElseThrow();
        assertThat(newLink.getPosition()).isEqualTo(1);
        assertThat(moduleSubmoduleRepository.existsById(new ModuleSubmoduleId(fundamentals.getId(), oop.getId()))).isFalse();
        assertThat(submoduleRepository.existsById(oop.getId())).isTrue();
    }
}
