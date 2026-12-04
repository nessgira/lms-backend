package be.winx.lms_backend.course.api;

import be.winx.lms_backend.common.config.SecurityConfig;
import be.winx.lms_backend.course.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
@Import({SecurityConfig.class, CourseMapper.class})
@TestPropertySource(properties = "keycloak.roles-client-id=test-client")
class CourseControllerTest {

    private static final String VALID_BODY = """
            {"name": "Java Fundamentals"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @Test
    void createCourse_asStudent_returns403() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    @Test
    void createCourse_asAdmin_returns403() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    @Test
    void createCourse_withBlankName_returns400() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_COACH")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "   "}
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$[0].field").value("name"));

        verifyNoInteractions(courseService);
    }
}
