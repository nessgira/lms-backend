package be.winx.lms_backend.class_group;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import be.winx.lms_backend.class_group.repository.ClassGroupRepository;
import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

public class ClassGroupCreationE2ETest extends E2ETestBase {

    @Autowired
    private ClassGroupRepository classGroupRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        cleanDatabase();
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        classGroupRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void coach_canCreateClassGroup() throws Exception {
        User coach = userRepository.save(new User(UUID.randomUUID(),
                "Test Coach",
                "Test@Coach.test",
                Role.COACH));

        MvcResult result = mockMvc.perform(post("/api/class-groups")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(coach.getKeycloakId(), "coach"))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "JAVAFIN_2026_09" }
                                """))
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.id").isNotEmpty(),
                        jsonPath("$.name").value("JAVAFIN_2026_09")
                )
                .andReturn();

        UUID createdClassGroupId = UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));

        transactionTemplate.executeWithoutResult(status -> {
            ClassGroup savedClassGroup = classGroupRepository.findById(createdClassGroupId).orElseThrow();
            assertThat(savedClassGroup.getName()).isEqualTo("JAVAFIN_2026_09");
            assertThat(savedClassGroup.getCoaches()
                    .stream()
                    .map(User::getId))
                    .contains(coach.getId());
        });
    }
}
