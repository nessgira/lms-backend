package be.winx.lms_backend.class_group;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import be.winx.lms_backend.class_group.repository.ClassGroupRepository;
import be.winx.lms_backend.common.E2ETestBase;
import be.winx.lms_backend.enrollment.repository.EnrollmentRepository;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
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

    @Test
    void student_canGetAllClassGroups() throws Exception {
        User coach = userRepository.save(new User(UUID.randomUUID(), "testCoach", "coach-" + UUID.randomUUID() + "@test.test", Role.COACH));
        ClassGroup first = classGroupRepository.save(new ClassGroup("JAVAFIN_" + UUID.randomUUID(), coach));
        ClassGroup second = classGroupRepository.save(new ClassGroup("JAVAFIN_" + UUID.randomUUID(), coach));

        mockMvc.perform(get("/api/class-groups")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(UUID.randomUUID(), "student"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$[*].id", containsInAnyOrder(first.getId().toString(), second.getId().toString())),
                        jsonPath("$[*].name", containsInAnyOrder(first.getName(), second.getName())));
    }
}