package be.winx.lms_backend.user;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for ACC-1: a user who just registered in Keycloak calls POST /api/users/me
 * and gets a local profile. Runs the whole application against an in-memory database;
 * only Keycloak is replaced by a fake token.
 */
class UserProvisioningE2ETest extends E2ETestBase {

    @Autowired
    private UserRepository userRepository;

    @Test
    void newlyRegisteredUser_getsLocalStudentProfile() throws Exception {
        UUID keycloakId = UUID.randomUUID();

        mockMvc.perform(post("/api/users/me")
                        .with(jwt().jwt(token -> token
                                .subject(keycloakId.toString())
                                .claim("display_name", "Ada")
                                .claim("resource_access",
                                        Map.of(CLIENT_ID, Map.of("roles", List.of("student"))))
                                .claim("email", "ada@example.com"))))
                .andExpectAll(
                        status().isCreated(),
                        header().string("Location", "/api/users/me"),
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
    void userRegisteredThroughKeycloakPage_withoutDisplayNameClaim_getsProfileWithFullName() throws Exception {
        UUID keycloakId = UUID.randomUUID();
        String email = "grace-" + keycloakId + "@example.com";

        // Shape of a token right after the Keycloak registration page: no display_name claim
        mockMvc.perform(post("/api/users/me")
                        .with(jwt().jwt(token -> token
                                .subject(keycloakId.toString())
                                .claim("name", "Grace Hopper")
                                .claim("given_name", "Grace")
                                .claim("family_name", "Hopper")
                                .claim("preferred_username", email)
                                .claim("email", email)
                                .claim("resource_access",
                                        Map.of(CLIENT_ID, Map.of("roles", List.of("STUDENT")))))))
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.displayName").value("Grace Hopper"),
                        jsonPath("$.role").value("STUDENT")
                );

        User saved = userRepository.findByKeycloakId(keycloakId).orElseThrow();
        assertThat(saved.getDisplayName()).isEqualTo("Grace Hopper");
        assertThat(saved.getEmail()).isEqualTo(email);
        assertThat(saved.getRole()).isEqualTo(Role.STUDENT);
    }

    @Test
    void loggedInUser_getsLocalStudentProfile() throws Exception {
        UUID keycloakId = UUID.randomUUID();
        User saved = userRepository.save(new User(keycloakId, "existing", "existing@example.com", Role.STUDENT));

        mockMvc.perform(get("/api/users/me")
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

        mockMvc.perform(put("/api/users/me")
                        .with(jwt().jwt(token -> token.subject(keycloakId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName": "Bloom of Domino", "email": "bloom@alfea.com",
                                "currentPassword": "MYSTICWRAP!", "password": "Winx4ever!", "repeatPassword": "Winx4ever!"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users/me").with(jwt().jwt(token -> token.subject(keycloakId.toString()))))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.displayName").value("Bloom of Domino"),
                        jsonPath("$.email").value("bloom@alfea.com")
                );
        verify(keycloakUserService).updateProfile(keycloakId, "Bloom of Domino", "bloom@alfea.com");
        verify(keycloakUserService).updatePassword(keycloakId, "Winx4ever!");
    }
}
