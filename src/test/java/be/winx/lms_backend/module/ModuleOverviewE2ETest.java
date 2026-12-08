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

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy paths for listing modules: the modules of a course (COU-3) and the coach's module library.
 */
class ModuleOverviewE2ETest extends E2ETestBase {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CourseModuleRepository courseModuleRepository;

    @Test
    void student_canGetModulesOfCourse_inCourseOrder() throws Exception {
        Course course = courseRepository.save(new Course("Java"));
        LearningModule spring = moduleRepository.save(new LearningModule("Spring Boot"));
        LearningModule fundamentals = moduleRepository.save(new LearningModule("Java Fundamentals"));
        courseModuleRepository.save(new CourseModule(course, spring, 0));
        courseModuleRepository.save(new CourseModule(course, fundamentals, 1));

        mockMvc.perform(get("/api/courses/{courseId}/modules", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "student")))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.length()").value(2),
                        jsonPath("$[0].id").value(spring.getId().toString()),
                        jsonPath("$[0].name").value("Spring Boot"),
                        jsonPath("$[1].id").value(fundamentals.getId().toString()),
                        jsonPath("$[1].name").value("Java Fundamentals"));
    }

    @Test
    void coach_canGetAllModules_includingUnlinkedOnes() throws Exception {
        LearningModule unlinked = moduleRepository.save(new LearningModule("Docker"));

        mockMvc.perform(get("/api/modules")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "coach")))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$[*].id", hasItem(unlinked.getId().toString())));
    }
}
