package be.winx.lms_backend.module.api;

import be.winx.lms_backend.module.api.dto.ModuleDto;
import be.winx.lms_backend.module.domain.requests.CreateModuleRequest;
import be.winx.lms_backend.module.service.ModuleService;
import jakarta.validation.Valid;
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
@RequestMapping(path = "")
public class ModuleController {

    private static final Logger log = LoggerFactory.getLogger(ModuleController.class);

    private final ModuleService moduleService;
    private final ModuleMapper moduleMapper;

    public ModuleController(ModuleService moduleService, ModuleMapper moduleMapper) {
        this.moduleService = moduleService;
        this.moduleMapper = moduleMapper;
    }

    @PostMapping(path = "/courses/{courseId}/modules")
    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleDto createModule(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid CreateModuleRequest createModuleRequest,
                                  @PathVariable UUID courseId) {
        log.info("POST /modules called by for courseID = {} & KeycloakId={}", courseId, jwt.getSubject());
        return moduleMapper.toDto(moduleService.createModule(createModuleRequest, courseId));
    }

    @GetMapping(path = "courses/{courseId}/modules")
    public List<ModuleDto> getModulesForCourse(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID courseId) {
        log.info("GET /courses/{}/modules called by keycloakId={}", courseId, jwt.getSubject());
        return moduleService.getModulesForCourse(courseId).stream()
                .map(moduleMapper::toDto)
                .toList();
    }


}
