package be.winx.lms_backend.codelab.api;

import be.winx.lms_backend.codelab.api.dto.CodelabDto;
import be.winx.lms_backend.codelab.service.CodelabService;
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
@RequestMapping(path = "/api/submodules/{submoduleId}/codelabs")
public class SubmoduleCodelabController {

    private static final Logger log = LoggerFactory.getLogger(SubmoduleCodelabController.class);

    private final CodelabMapper codelabMapper;
    private final CodelabService codelabService;


    public SubmoduleCodelabController(CodelabMapper codelabMapper, CodelabService codelabService) {
        this.codelabMapper = codelabMapper;
        this.codelabService = codelabService;
    }

    @GetMapping
    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus
    public List<CodelabDto> createCodelab(@AuthenticationPrincipal Jwt jwt,
                                          @PathVariable UUID submoduleId) {
        log.info("/api/submodules/{}/codelabs is called by keycloakId={}", submoduleId, jwt.getSubject());
        return codelabMapper.toDto(codelabService.getCodelabsForSubmodule(submoduleId));
    }

    @PutMapping(path = "/{codelabId}")
    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void linkCodelab(@AuthenticationPrincipal Jwt jwt,
                            @PathVariable UUID submoduleId,
                            @PathVariable UUID codelabId) {
        log.info("PUT /api/submodules/{}/codelabs/{} is called by keycloakId={}", submoduleId, codelabId, jwt.getSubject());
        codelabService.linkCodelabToSubmodule(submoduleId, codelabId);
    }

    @DeleteMapping(path = "/{codelabId}")
    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkCodelab(@AuthenticationPrincipal Jwt jwt,
                              @PathVariable UUID submoduleId,
                              @PathVariable UUID codelabId) {
        log.info("DELETE /api/submodules/{}/codelabs/{} is called by keycloakId={}", submoduleId, codelabId, jwt.getSubject());
        codelabService.unlinkCodelabFromSubmodule(submoduleId, codelabId);
    }

}
