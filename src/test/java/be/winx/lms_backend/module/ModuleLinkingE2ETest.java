package be.winx.lms_backend.module;

import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
import be.winx.lms_backend.module.domain.CourseModule;
import be.winx.lms_backend.module.domain.CourseModuleId;
import be.winx.lms_backend.module.domain.LearningModule;
import be.winx.lms_backend.module.repository.CourseModuleRepository;
import be.winx.lms_backend.module.repository.ModuleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Happy path for shared modules (docs/domain-rules.md §3): a coach links a module to a second
 * course and unlinks it from the first one; the module itself stays.
 */
class ModuleLinkingE2ETest extends E2ETestBase {

    private static final String LINK_PATH = "/api/courses/{courseId}/modules/{moduleId}";

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CourseModuleRepository courseModuleRepository;

    @Test
    void coach_canLinkModuleToAnotherCourse_andUnlinkItFromTheFirst() throws Exception {
        Course java = courseRepository.save(new Course("Java"));
        Course spring = courseRepository.save(new Course("Spring"));
        LearningModule springBoot = moduleRepository.save(new LearningModule("Spring Boot"));
        LearningModule fundamentals = moduleRepository.save(new LearningModule("Java Fundamentals"));
        courseModuleRepository.save(new CourseModule(spring, springBoot, 0));
        courseModuleRepository.save(new CourseModule(java, fundamentals, 0));
        String coachToken = bearerTokenFor(UUID.randomUUID(), "coach");

        mockMvc.perform(put(LINK_PATH, spring.getId(), fundamentals.getId())
                        .header(HttpHeaders.AUTHORIZATION, coachToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete(LINK_PATH, java.getId(), fundamentals.getId())
                        .header(HttpHeaders.AUTHORIZATION, coachToken))
                .andExpect(status().isNoContent());

        CourseModule newLink = courseModuleRepository
                .findById(new CourseModuleId(spring.getId(), fundamentals.getId())).orElseThrow();
        assertThat(newLink.getPosition()).isEqualTo(1);
        assertThat(courseModuleRepository.existsById(new CourseModuleId(java.getId(), fundamentals.getId()))).isFalse();
        assertThat(moduleRepository.existsById(fundamentals.getId())).isTrue();
    }
}
