package be.winx.lms_backend.module.api;

import be.winx.lms_backend.module.api.dto.ModuleDto;
import be.winx.lms_backend.module.domain.requests.CreateModuleRequest;
import be.winx.lms_backend.module.domain.requests.UpdateModuleRequest;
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

/**
 * Modules as standalone items: the coach's module library.
 * Linking modules to courses is done in {@link CourseModuleController}.
 */
@RestController
@RequestMapping(path = "/api/modules")
public class ModuleController {

    private static final Logger log = LoggerFactory.getLogger(ModuleController.class);

    private final ModuleService moduleService;
    private final ModuleMapper moduleMapper;

    public ModuleController(ModuleService moduleService, ModuleMapper moduleMapper) {
        this.moduleService = moduleService;
        this.moduleMapper = moduleMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleDto createModule(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid CreateModuleRequest request) {
        log.info("POST /api/modules called by keycloakId={}", jwt.getSubject());
        return moduleMapper.toDto(moduleService.createModule(request.name(), request.courseId()));
    }

    @GetMapping
    @PreAuthorize("hasRole('COACH')")
    public List<ModuleDto> getAllModules(@AuthenticationPrincipal Jwt jwt) {
        log.info("GET /api/modules called by keycloakId={}", jwt.getSubject());
        return moduleService.getAllModules().stream()
                .map(moduleMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ModuleDto getModule(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        log.info("GET /api/modules/{} called by keycloakId={}", id, jwt.getSubject());
        return moduleMapper.toDto(moduleService.getModule(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ModuleDto updateModule(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                  @RequestBody @Valid UpdateModuleRequest request) {
        log.info("PUT /api/modules/{} called by keycloakId={}", id, jwt.getSubject());
        return moduleMapper.toDto(moduleService.renameModule(id, request.name()));
    }
}
