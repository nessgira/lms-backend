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

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ClassGroupFetchingE2ETest extends E2ETestBase {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private ClassGroupRepository classGroupRepository;

    @Autowired
    private UserRepository userRepository;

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
    void student_canGetAllClassGroups() throws Exception {
        User coach = userRepository.save(new User(UUID.randomUUID(), "testCoach", "coach@test.test", Role.COACH));
        classGroupRepository.save(new ClassGroup("JAVAFIN_2026_09", coach));
        classGroupRepository.save(new ClassGroup("JAVAFIN_2027_09", coach));

        List<ClassGroup> expected = classGroupRepository.findAll();

        mockMvc.perform(get("/api/class-groups")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "student"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(expected.size())))
                .andExpect(jsonPath("$[*].id", containsInAnyOrder(
                        expected.stream().map(ClassGroup::getId).map(UUID::toString).toArray()
                )))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder(
                        expected.stream().map(ClassGroup::getName).toArray()
                )));
    }
}