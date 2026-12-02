package be.winx.lms_backend.course;

import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for COU-1: a coach creates a course.
 * Runs the whole application against an in-memory database, including the real
 * security filter chain and role converter; only the Keycloak signature check is replaced.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "keycloak.roles-client-id=" + CourseCreationE2ETest.CLIENT_ID)
class CourseCreationE2ETest {

    static final String CLIENT_ID = "test-client";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    @SuppressWarnings("SpringTestingOverridenBeanResolveInspection")
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void coach_canCreateCourse() throws Exception {
        givenCoachToken("coach-token", UUID.randomUUID());

        MvcResult result = mockMvc.perform(post("/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer coach-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Java Fundamentals"}
                                """))
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.id").isNotEmpty(),
                        jsonPath("$.name").value("Java Fundamentals"))
                .andReturn();

        UUID id = UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        Course saved = courseRepository.findById(id).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Java Fundamentals");
    }

    /**
     * Makes the mocked decoder accept the given token value as an access token
     * of a coach, in the same shape Keycloak issues it.
     */
    private void givenCoachToken(String tokenValue, UUID keycloakId) {
        Jwt jwt = Jwt.withTokenValue(tokenValue)
                .header("alg", "none")
                .subject(keycloakId.toString())
                .claim("resource_access", Map.of(CLIENT_ID, Map.of("roles", List.of("coach"))))
                .build();

        when(jwtDecoder.decode(tokenValue)).thenReturn(jwt);
    }
}
