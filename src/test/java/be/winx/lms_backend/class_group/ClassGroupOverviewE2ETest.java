package be.winx.lms_backend.class_group;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import be.winx.lms_backend.class_group.repository.ClassGroupRepository;
import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.enrollment.domain.Enrollment;
import be.winx.lms_backend.enrollment.repository.EnrollmentRepository;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClassGroupOverviewE2ETest extends E2ETestBase {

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
    void studentOfClass_canViewClassOverview() throws Exception {
        User coach = userRepository.save(new User(UUID.randomUUID(), "Coach Carla", "carla@test.test", Role.COACH));
        User student = userRepository.save(new User(UUID.randomUUID(), "Student Sam", "sam@test.test", Role.STUDENT));
        User classmate = userRepository.save(new User(UUID.randomUUID(), "Student Alex", "alex@test.test", Role.STUDENT));
        ClassGroup classGroup = classGroupRepository.save(new ClassGroup("JAVAFIN_2026_09", coach));
        enrollmentRepository.save(new Enrollment(student, classGroup));
        enrollmentRepository.save(new Enrollment(classmate, classGroup));

        mockMvc.perform(get("/api/class-groups/{classGroupId}", classGroup.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(student.getKeycloakId(), "student"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.id").value(classGroup.getId().toString()),
                        jsonPath("$.name").value("JAVAFIN_2026_09"),
                        jsonPath("$.coaches", hasSize(1)),
                        jsonPath("$.coaches[0].id").value(coach.getId().toString()),
                        jsonPath("$.coaches[0].displayName").value("Coach Carla"),
                        jsonPath("$.coaches[0].email").value("carla@test.test"),
                        jsonPath("$.students", hasSize(2)),
                        jsonPath("$.students[0].displayName").value("Student Alex"),
                        jsonPath("$.students[1].displayName").value("Student Sam"),
                        jsonPath("$.students[1].email").value("sam@test.test"),
                        jsonPath("$.students[0].role").doesNotExist(),
                        jsonPath("$.students[0].keycloakId").doesNotExist()
                );
    }
}