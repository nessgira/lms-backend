package be.winx.lms_backend.module;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
import be.winx.lms_backend.module.domain.CourseModule;
import be.winx.lms_backend.module.domain.LearningModule;
import be.winx.lms_backend.module.repository.CourseModuleRepository;
import be.winx.lms_backend.module.repository.ModuleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for MOD-2: a coach changes the name of a module,
 * and the course overview shows the new name when it is loaded again.
 */
class ModuleRenameE2ETest extends E2ETestBase {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CourseModuleRepository courseModuleRepository;

    @Test
    void coach_canRenameModule() throws Exception {
        Course course = courseRepository.save(new Course("Java"));
        LearningModule module = moduleRepository.save(new LearningModule("Java Fundamentals"));
        courseModuleRepository.save(new CourseModule(course, module, 0));
        String coach = bearerTokenFor(UUID.randomUUID(), "coach");

        mockMvc.perform(put("/api/modules/{id}", module.getId())
                        .header(HttpHeaders.AUTHORIZATION, coach)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Java Advanced"}
                                """))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.id").value(module.getId().toString()),
                        jsonPath("$.name").value("Java Advanced"));

        mockMvc.perform(get("/api/courses/{courseId}/modules", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, coach))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$[0].name").value("Java Advanced"));
    }
}