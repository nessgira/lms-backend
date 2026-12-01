package be.winx.lms_backend.user.api;

import be.winx.lms_backend.user.service.ProvisionResult;
import be.winx.lms_backend.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/me")
    public ResponseEntity<UserDto> provisionCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        log.info("POST /users/me called by keycloakId={}", jwt.getSubject());

        ProvisionResult result = userService.provisionUser(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString(DISPLAY_NAME_CLAIM),
                jwt.getClaimAsString(EMAIL_CLAIM)
        );
        UserDto body = UserMapper.toDto(result.user());

        if (result.created()) {
            return ResponseEntity.created(URI.create("/users/me")).body(body);
        }
        return ResponseEntity.ok(body);
    }
}
