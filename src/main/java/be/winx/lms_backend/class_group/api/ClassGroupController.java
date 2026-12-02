package be.winx.lms_backend.class_group.api;

import be.winx.lms_backend.class_group.domain.request.CreateGroupClassRequest;
import be.winx.lms_backend.class_group.service.ClassGroupService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(path = "/class-groups")
public class ClassGroupController {

    private static final Logger log = LoggerFactory.getLogger(ClassGroupController.class);

    private final ClassGroupService classGroupService;
    private final ClassGroupMapper classGroupMapper;
    private final String rolesClientId;

    public ClassGroupController(ClassGroupService classGroupService, ClassGroupMapper classGroupMapper, @Value("${keycloak.roles-client-id}") String rolesClientId) {
        this.classGroupService = classGroupService;
        this.classGroupMapper = classGroupMapper;
        this.rolesClientId = rolesClientId;
    }

    private static UUID keycloakIdOf(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    @PreAuthorize("hasRole('COACH')")
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ClassGroupDto createGroupClass(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateGroupClassRequest createGroupClassRequest) {
        log.info("POST /class-groups called by keycloakId={}", jwt.getSubject());

        return classGroupMapper.toDto(classGroupService.createClassGroup(keycloakIdOf(jwt), createGroupClassRequest));
    }
}
