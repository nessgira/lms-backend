package be.winx.lms_backend.module;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
import be.winx.lms_backend.module.domain.CourseModule;
import be.winx.lms_backend.module.domain.CourseModuleId;
import be.winx.lms_backend.module.domain.LearningModule;
import be.winx.lms_backend.module.repository.CourseModuleRepository;
import be.winx.lms_backend.module.repository.ModuleRepository;
import com.jayway.jsonpath.JsonPath;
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

/**
 * Happy path for MOD-1: a coach creates a module and links it to a course right away.
 */
class ModuleCreationE2ETest extends E2ETestBase {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CourseModuleRepository courseModuleRepository;

    @Test
    void coach_canCreateModuleLinkedToCourse() throws Exception {
        Course course = courseRepository.save(new Course("Java"));

        MvcResult result = mockMvc.perform(post("/api/modules")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Java Fundamentals", "courseId": "%s"}
                                """.formatted(course.getId())))
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.id").isNotEmpty(),
                        jsonPath("$.name").value("Java Fundamentals"))
                .andReturn();

        UUID moduleId = UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        LearningModule saved = moduleRepository.findById(moduleId).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Java Fundamentals");

        CourseModule link = courseModuleRepository.findById(new CourseModuleId(course.getId(), moduleId)).orElseThrow();
        assertThat(link.getPosition()).isZero();
    }
}
