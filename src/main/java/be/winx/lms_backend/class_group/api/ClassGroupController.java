package be.winx.lms_backend.class_group.api;

import be.winx.lms_backend.class_group.api.dto.ClassGroupDto;
import be.winx.lms_backend.class_group.domain.request.CreateClassGroupRequest;
import be.winx.lms_backend.class_group.service.ClassGroupService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/class-groups")
public class ClassGroupController {

    private static final Logger log = LoggerFactory.getLogger(ClassGroupController.class);

    private final ClassGroupService classGroupService;
    private final ClassGroupMapper classGroupMapper;

    public ClassGroupController(ClassGroupService classGroupService, ClassGroupMapper classGroupMapper) {
        this.classGroupService = classGroupService;
        this.classGroupMapper = classGroupMapper;
    }

    private static UUID keycloakIdOf(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    @PreAuthorize("hasRole('COACH')")
    @PostMapping(consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ClassGroupDto createGroupClass(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateClassGroupRequest createClassGroupRequest) {
        log.info("POST /class-groups called by keycloakId={}", jwt.getSubject());

        return classGroupMapper.toDto(classGroupService.createClassGroup(keycloakIdOf(jwt), createClassGroupRequest));
    }

    @PreAuthorize("hasRole('COACH' || 'STUDENT')")
    @GetMapping(path = "{/id}")
    @ResponseStatus(HttpStatus.CREATED)
    public ClassGroupOverviewDto getGroupClassOverview(@AuthenticationPrincipal Jwt jwt, @Valid @PathVariable UUID classGroupId) {
        log.info("GET /class-groups/{} called by keycloakId={}", classGroupId, jwt.getSubject());

        return classGroupMapper.toDto(classGroupService.getClassGroupOverview(keycloakIdOf(jwt), classGroupId));
    }
}
