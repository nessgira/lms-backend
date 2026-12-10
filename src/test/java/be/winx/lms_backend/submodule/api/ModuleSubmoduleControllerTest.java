package be.winx.lms_backend.submodule.api;

import be.winx.lms_backend.common.config.SecurityConfig;
import be.winx.lms_backend.submodule.service.SubmoduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ModuleSubmoduleController.class)
@Import({SecurityConfig.class, SubmoduleMapper.class})
class ModuleSubmoduleControllerTest {

    private static final String LIST_PATH = "/api/modules/{moduleId}/submodules";
    private static final String LINK_PATH = "/api/modules/{moduleId}/submodules/{submoduleId}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmoduleService submoduleService;

    @Test
    void getSubmodulesForModule_withoutToken_returns401() throws Exception {
        mockMvc.perform(get(LIST_PATH, UUID.randomUUID()))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(submoduleService);
    }

    @Test
    void getSubmodulesForModule_asStudent_returns403() throws Exception {
        mockMvc.perform(get(LIST_PATH, UUID.randomUUID())
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(submoduleService);
    }

    @Test
    void linkSubmodule_asStudent_returns403() throws Exception {
        mockMvc.perform(put(LINK_PATH, UUID.randomUUID(), UUID.randomUUID())
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(submoduleService);
    }

    @Test
    void unlinkSubmodule_asStudent_returns403() throws Exception {
        mockMvc.perform(delete(LINK_PATH, UUID.randomUUID(), UUID.randomUUID())
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(submoduleService);
    }
}
