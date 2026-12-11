package be.winx.lms_backend.enrollment.api;

import be.winx.lms_backend.class_group.api.ClassGroupMapper;
import be.winx.lms_backend.class_group.api.dto.ClassGroupDto;
import be.winx.lms_backend.enrollment.service.EnrollmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api")
public class EnrollmentController {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);

    private final EnrollmentService enrollmentService;
    private final EnrollmentMapper enrollmentMapper;
    private final ClassGroupMapper classGroupMapper;

    public EnrollmentController(EnrollmentService enrollmentService, EnrollmentMapper enrollmentMapper, ClassGroupMapper classGroupMapper) {
        this.enrollmentService = enrollmentService;
        this.enrollmentMapper = enrollmentMapper;
        this.classGroupMapper = classGroupMapper;
    }

    @PostMapping(path = "/class-groups/{classGroupId}/enrollments", produces = "application/json")
    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentDto enrollStudentInClass(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID classGroupId) {
        UUID userKeycloakId = UUID.fromString(jwt.getSubject());

        log.info("POST /api/class-groups/{}/enrollments called by keycloakId={}", classGroupId, userKeycloakId);

        return enrollmentMapper.toDto(enrollmentService.enroll(userKeycloakId, classGroupId));
    }

    @GetMapping(path = "/users/me/class-groups", produces = "application/json")
    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public List<ClassGroupDto> getMyClassGroups(@AuthenticationPrincipal Jwt jwt) {
        UUID userKeycloakId = UUID.fromString(jwt.getSubject());

        log.info("GET /api/users/me/class-groups called by keycloakId={}", userKeycloakId);

        return enrollmentService.getMyClassGroups(userKeycloakId)
                .stream()
                .map(classGroupMapper::toDto)
                .toList();
    }
}