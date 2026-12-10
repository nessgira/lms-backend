package be.winx.lms_backend.course;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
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
 * Happy path for COU-2: a coach changes the name of a course,
 * and the new name is what you get when you load the course again.
 */
class CourseRenameE2ETest extends E2ETestBase {

    @Autowired
    private CourseRepository courseRepository;

    @Test
    void coach_canRenameCourse() throws Exception {
        UUID id = courseRepository.save(new Course("Java Fundamentals")).getId();
        String coach = bearerTokenFor(UUID.randomUUID(), "coach");

        mockMvc.perform(put("/api/courses/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, coach)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Java Advanced"}
                                """))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.id").value(id.toString()),
                        jsonPath("$.name").value("Java Advanced"));

        mockMvc.perform(get("/api/courses/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, coach))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.name").value("Java Advanced"));
    }
}