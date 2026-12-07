package be.winx.lms_backend.module;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
import be.winx.lms_backend.module.domain.CourseModule;
import be.winx.lms_backend.module.repository.ModuleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for COU-3: a student gets an overview of all modules in a course.
 */
class ModuleOverviewE2ETest extends E2ETestBase {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Test
    void student_canGetModulesOfCourse_sortedByName() throws Exception {
        Course course = courseRepository.save(new Course("Java"));
        CourseModule spring = moduleRepository.save(new CourseModule("Spring Boot", course));
        CourseModule fundamentals = moduleRepository.save(new CourseModule("Java Fundamentals", course));

        mockMvc.perform(get("/api/courses/{courseId}/modules", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "student")))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.length()").value(2),
                        jsonPath("$[0].id").value(fundamentals.getId().toString()),
                        jsonPath("$[0].name").value("Java Fundamentals"),
                        jsonPath("$[0].courseId").value(course.getId().toString()),
                        jsonPath("$[1].id").value(spring.getId().toString()),
                        jsonPath("$[1].name").value("Spring Boot"));
    }
}
