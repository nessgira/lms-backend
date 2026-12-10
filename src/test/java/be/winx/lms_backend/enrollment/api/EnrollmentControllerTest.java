package be.winx.lms_backend.enrollment.api;

import be.winx.lms_backend.class_group.api.ClassGroupMapper;
import be.winx.lms_backend.common.config.SecurityConfig;
import be.winx.lms_backend.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EnrollmentController.class)
@Import({SecurityConfig.class, EnrollmentMapper.class, ClassGroupMapper.class})
class EnrollmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnrollmentService enrollmentService;

    private static final String ENROLLMENT_CREATION_URI = "/api/class-groups/{classGroupId}/enrollments";

    @Test
    void enroll_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(ENROLLMENT_CREATION_URI, UUID.randomUUID())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(enrollmentService);
    }

    @Test
    void enroll_notAsStudent_returns403() throws Exception {
        mockMvc.perform(post(ENROLLMENT_CREATION_URI, UUID.randomUUID())
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_COACH")))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verifyNoInteractions(enrollmentService);
    }
}