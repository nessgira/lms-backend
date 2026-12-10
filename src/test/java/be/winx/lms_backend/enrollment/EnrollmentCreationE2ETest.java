package be.winx.lms_backend.enrollment;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import be.winx.lms_backend.class_group.repository.ClassGroupRepository;
import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.enrollment.domain.Enrollment;
import be.winx.lms_backend.enrollment.repository.EnrollmentRepository;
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

public class EnrollmentCreationE2ETest extends E2ETestBase {

    @Autowired
    private ClassGroupRepository classGroupRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @BeforeEach
    void setUp() {
        cleanDatabase();
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        enrollmentRepository.deleteAll();
        classGroupRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void student_canEnrollInClassGroup() throws Exception {
        User coach = userRepository.save(new User(UUID.randomUUID(), "testCoach", "coach@test.test", Role.COACH));
        User student = userRepository.save(new User(UUID.randomUUID(), "testStudent", "student@test.test", Role.STUDENT));
        ClassGroup classGroup = classGroupRepository.save(new ClassGroup("JAVAFIN_2026_09", coach));

        MvcResult result = mockMvc.perform(post("/api/class-groups/{classGroupId}/enrollments", classGroup.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(student.getKeycloakId(), "student"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.id").isNotEmpty(),
                        jsonPath("$.classGroup.id").value(classGroup.getId().toString()),
                        jsonPath("$.classGroup.name").value(classGroup.getName())
                )
                .andReturn();

        UUID enrollmentId = UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));

        transactionTemplate.executeWithoutResult(status -> {
            Enrollment savedEnrollment = enrollmentRepository.findById(enrollmentId).orElseThrow();
            assertThat(savedEnrollment.getClassGroup().getId())
                    .isEqualTo(classGroup.getId());
            assertThat(savedEnrollment.getClassGroup().getName())
                    .isEqualTo(classGroup.getName());
        });
    }
}
