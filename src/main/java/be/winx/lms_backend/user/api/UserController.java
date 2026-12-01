package be.winx.lms_backend.user.api;

import be.winx.lms_backend.user.service.ProvisionResult;
import be.winx.lms_backend.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private static final String DISPLAY_NAME_CLAIM = "display_name";
    private static final String EMAIL_CLAIM = "email";

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping("/me")
    public ResponseEntity<UserDto> provisionCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        log.info("POST /users/me called by keycloakId={}", jwt.getSubject());

        ProvisionResult result = userService.provisionUser(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString(DISPLAY_NAME_CLAIM),
                jwt.getClaimAsString(EMAIL_CLAIM)
        );
        UserDto body = userMapper.toDto(result.user());

        if (result.created()) {
            return ResponseEntity.created(URI.create("/users/me")).body(body);
        }
        return ResponseEntity.ok(body);
    }

    @GetMapping("/me")
    public UserDto getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        log.info("GET /users/me called by keycloakId={}", jwt.getSubject());

        return userMapper.toDto(userService.getUserByKeycloakId(UUID.fromString(jwt.getSubject())));
    }
}
