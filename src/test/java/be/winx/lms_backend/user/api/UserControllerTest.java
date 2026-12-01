package be.winx.lms_backend.user.api;

import be.winx.lms_backend.common.config.SecurityConfig;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.service.ProvisionResult;
import be.winx.lms_backend.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, UserMapper.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void provisionCurrentUser_whenUserAlreadyExists_returns200() throws Exception {
        UUID keycloakId = UUID.randomUUID();
        User existing = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userService.provisionUser(any(), any(), any())).thenReturn(new ProvisionResult(existing, false));

        mockMvc.perform(post("/users/me").with(jwt().jwt(token -> token.subject(keycloakId.toString()))))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Location"));
    }

    @Test
    void provisionCurrentUser_whenUserDoesNotExist_returns201() throws Exception {
        UUID keycloakId = UUID.randomUUID();
        User existing = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userService.provisionUser(any(), any(), any())).thenReturn(new ProvisionResult(existing, true));

        mockMvc.perform(post("/users/me").with(jwt().jwt(token -> token.subject(keycloakId.toString()))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    void provisionCurrentUser_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/users/me"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }
}
