package be.winx.lms_backend.user.api;

import be.winx.lms_backend.common.exception.ForbiddenException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.request.UpdateUserRequest;
import be.winx.lms_backend.user.service.ProvisionResult;
import be.winx.lms_backend.user.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private static final String DISPLAY_NAME_CLAIM = "display_name";
    private static final String NAME_CLAIM = "name";
    private static final String GIVEN_NAME_CLAIM = "given_name";
    private static final String FAMILY_NAME_CLAIM = "family_name";
    private static final String USERNAME_CLAIM = "preferred_username";
    private static final String EMAIL_CLAIM = "email";
    private static final String RESOURCE_ACCESS_CLAIM = "resource_access";
    private static final String ROLES_KEY = "roles";

    private final UserService userService;
    private final UserMapper userMapper;
    private final String rolesClientId;

    public UserController(UserService userService, UserMapper userMapper, @Value("${keycloak.roles-client-id}") String rolesClientId) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.rolesClientId = rolesClientId;
    }

    private static UUID keycloakIdOf(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    @PostMapping("/me")
    public ResponseEntity<UserDto> provisionCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        log.info("POST /api/users/me called by keycloakId={}", jwt.getSubject());

        Role role = roleOf(jwt);
        ProvisionResult result = userService.provisionUser(
                keycloakIdOf(jwt),
                displayNameOf(jwt),
                jwt.getClaimAsString(EMAIL_CLAIM),
                role
        );
        UserDto body = userMapper.toDto(result.user());

        if (result.created()) {
            return ResponseEntity.created(URI.create("/api/users/me")).body(body);
        }
        return ResponseEntity.ok(body);
    }

    /**
     * Users who registered through the Keycloak registration page have no {@code display_name} claim,
     * only first and last name: fall back to {@code name}, then first + last name, then the username.
     */
    private static String displayNameOf(Jwt jwt) {
        String fullName = Stream.of(jwt.getClaimAsString(GIVEN_NAME_CLAIM), jwt.getClaimAsString(FAMILY_NAME_CLAIM))
                .filter(UserController::hasText)
                .map(String::trim)
                .collect(Collectors.joining(" "));

        return Stream.of(
                        jwt.getClaimAsString(DISPLAY_NAME_CLAIM),
                        jwt.getClaimAsString(NAME_CLAIM),
                        fullName,
                        jwt.getClaimAsString(USERNAME_CLAIM))
                .filter(UserController::hasText)
                .map(String::trim)
                .findFirst()
                .orElseThrow(() -> new ForbiddenException("User with keycloakId " + keycloakIdOf(jwt) + " is missing a name in the access token."));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private Role roleOf(Jwt jwt) {
        Map<String, Object> resourceAccess = jwt.getClaimAsMap(RESOURCE_ACCESS_CLAIM);
        if (resourceAccess == null
                || !(resourceAccess.get(rolesClientId) instanceof Map<?, ?> client)
                || !(client.get(ROLES_KEY) instanceof Collection<?> roles)) {
            throw new ForbiddenException("User with keycloakId " + keycloakIdOf(jwt) + " is missing fields in the access token.");
        }

        return roles.stream()
                .map(Object::toString)
                .map(name -> name.toUpperCase(Locale.ROOT))
                .flatMap(name -> Arrays.stream(Role.values())
                        .filter(role -> role.name().equals(name)))
                .max(Comparator.naturalOrder())
                .orElseThrow(() -> new ForbiddenException("User with keycloakId " + keycloakIdOf(jwt) + " is missing valid role."));
    }

    @GetMapping("/me")
    public UserDto getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        log.info("GET /api/users/me called by keycloakId={}", jwt.getSubject());

        return userMapper.toDto(userService.getUserByKeycloakId(UUID.fromString(jwt.getSubject())));
    }

    @PutMapping("/me")
    public UserDto updateCurrentUser(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateUserRequest updateUserRequest) {
        log.info("PUT /api/users/me called by keycloakId={}", jwt.getSubject());

        return userMapper.toDto(userService.updateProfile(
                keycloakIdOf(jwt),
                updateUserRequest.displayName(),
                updateUserRequest.email(),
                updateUserRequest.currentPassword(),
                updateUserRequest.password(),
                updateUserRequest.repeatPassword()
        ));
    }
}