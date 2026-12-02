package be.winx.lms_backend.user;


import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import be.winx.lms_backend.user.service.KeycloakUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for ACC-1: a user who just registered in Keycloak calls POST /users/me
 * and gets a local profile. Runs the whole application against an in-memory database;
 * only Keycloak is replaced by a fake token.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "keycloak.roles-client-id=" + UserProvisioningE2ETest.CLIENT_ID)
class UserProvisioningE2ETest {

    static final String CLIENT_ID = "test-client";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private KeycloakUserService keycloakUserService;

    @Test
    void newlyRegisteredUser_getsLocalStudentProfile() throws Exception {
        UUID keycloakId = UUID.randomUUID();

        mockMvc.perform(post("/users/me")
                        .with(jwt().jwt(token -> token
                                .subject(keycloakId.toString())
                                .claim("display_name", "Ada")
                                .claim("resource_access",
                                        Map.of(CLIENT_ID, Map.of("roles", List.of("student"))))
                                .claim("email", "ada@example.com"))))
                .andExpectAll(
                        status().isCreated(),
                        header().string("Location", "/users/me"),
                        jsonPath("$.id").isNotEmpty(),
                        jsonPath("$.displayName").value("Ada"),
                        jsonPath("$.email").value("ada@example.com"),
                        jsonPath("$.role").value("STUDENT")
                );

        User saved = userRepository.findByKeycloakId(keycloakId).orElseThrow();
        assertThat(saved.getDisplayName()).isEqualTo("Ada");
        assertThat(saved.getEmail()).isEqualTo("ada@example.com");
        assertThat(saved.getRole()).isEqualTo(Role.STUDENT);
    }

    @Test
    void loggedInUser_getsLocalStudentProfile() throws Exception {
        UUID keycloakId = UUID.randomUUID();
        User saved = userRepository.save(new User(keycloakId, "existing", "existing@example.com", Role.STUDENT));

        mockMvc.perform(get("/users/me")
                        .with(jwt().jwt(token -> token
                                .subject(keycloakId.toString())
                                .claim("display_name", "existing")
                                .claim("email", "existing@example.com"))))
                .andExpectAll(status().isOk(),
                        jsonPath("$.id").value(saved.getId().toString()),
                        jsonPath("$.displayName").value("existing"),
                        jsonPath("$.email").value("existing@example.com"),
                        jsonPath("$.role").value("STUDENT")
                );
    }

    @Test
    void loggedInUser_updatesProfile_andSeesItOnTheProfile() throws Exception {
        UUID keycloakId = UUID.randomUUID();
        userRepository.save(new User(keycloakId, "Bloom", "bloom@example.com", Role.STUDENT));

        mockMvc.perform(put("/users/me")
                        .with(jwt().jwt(token -> token.subject(keycloakId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName": "Bloom of Domino", "email": "bloom@alfea.com",
                                 "password": "Winx4ever!", "repeatPassword": "Winx4ever!"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users/me").with(jwt().jwt(token -> token.subject(keycloakId.toString()))))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.displayName").value("Bloom of Domino"),
                        jsonPath("$.email").value("bloom@alfea.com")
                );
        verify(keycloakUserService).updateProfile(keycloakId, "Bloom of Domino", "bloom@alfea.com");
        verify(keycloakUserService).updatePassword(keycloakId, "Winx4ever!");
    }
}