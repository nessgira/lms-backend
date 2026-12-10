package be.winx.lms_backend.course.api;

import be.winx.lms_backend.common.config.SecurityConfig;
import be.winx.lms_backend.common.security.CurrentUser;
import be.winx.lms_backend.course.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
@Import({SecurityConfig.class, CourseMapper.class, CurrentUser.class})
class CourseControllerTest {

    private static final String KEYCLOAK_ID = UUID.randomUUID().toString();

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
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    @Test
    void createCourse_asAdmin_returns403() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    @Test
    void createCourse_withBlankName_returns400() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_COACH")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "   "}
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$[0].field").value("name"));

        verifyNoInteractions(courseService);
    }

    @Test
    void createCourse_withNameLongerThan255Characters_returns400() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_COACH")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"" + "a".repeat(256) + "\"}"))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$[0].field").value("name"));

        verifyNoInteractions(courseService);
    }

    @Test
    void getCourses_asStudent_returns200() throws Exception {
        when(courseService.getCourses()).thenReturn(List.of());

        mockMvc.perform(get("/api/courses")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isOk());
    }

    @Test
    void getCourses_asCoach_returns200() throws Exception {
        when(courseService.getCourses()).thenReturn(List.of());

        mockMvc.perform(get("/api/courses")
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_COACH"))))
                .andExpect(status().isOk());
    }

    @Test
    void updateCourse_asStudent_returns403() throws Exception {
        mockMvc.perform(put("/api/courses/{id}", UUID.randomUUID())
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    @Test
    void updateCourse_withBlankName_returns400() throws Exception {
        mockMvc.perform(put("/api/courses/{id}", UUID.randomUUID())
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_COACH")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "   "}
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$[0].field").value("name"));

        verifyNoInteractions(courseService);
    }

    @Test
    void updateCourse_withNameLongerThan255Characters_returns400() throws Exception {
        mockMvc.perform(put("/api/courses/{id}", UUID.randomUUID())
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_COACH")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"" + "a".repeat(256) + "\"}"))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$[0].field").value("name"));

        verifyNoInteractions(courseService);
    }

    @Test
    void getCourseContent_notImplementedYet_returns501() throws Exception {
        mockMvc.perform(get("/api/courses/{id}/content", UUID.randomUUID())
                        .with(jwt().jwt(j -> j.subject(KEYCLOAK_ID)).authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpectAll(
                        status().isNotImplemented(),
                        jsonPath("$[0].message").value("Operation getCourseContent is in the API contract but not implemented yet."));

        verifyNoInteractions(courseService);
    }
}
