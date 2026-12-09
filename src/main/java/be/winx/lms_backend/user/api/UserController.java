package be.winx.lms_backend.user.api;

import be.winx.lms_backend.common.exception.ForbiddenException;
import be.winx.lms_backend.common.exception.NotImplementedException;
import be.winx.lms_backend.common.security.CurrentUser;
import be.winx.lms_backend.generated.api.UsersApi;
import be.winx.lms_backend.generated.model.UpdateUserRequest;
import be.winx.lms_backend.generated.model.UserDto;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Implements {@link UsersApi}, which is generated from {@code lms-api.yml}.
 */
@RestController
public class UserController implements UsersApi {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private static final String DISPLAY_NAME_CLAIM = "display_name";
    private static final String EMAIL_CLAIM = "email";
    private static final String REALM_ACCESS_CLAIM = "realm_access";
    private static final String ROLES_KEY = "roles";

    private final UserService userService;
    private final UserMapper userMapper;
    private final CurrentUser currentUser;

    public UserController(UserService userService, UserMapper userMapper, CurrentUser currentUser) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.currentUser = currentUser;
    }

    @Override
    public UserDto provisionCurrentUser() {
        Jwt jwt = currentUser.jwt();
        log.info("POST /api/users/me called by keycloakId={}", jwt.getSubject());
        UUID keycloakId = currentUser.keycloakId();
        Role role = roleOf(jwt, keycloakId);
        return userMapper.toDto(userService.provisionUser(
                keycloakId,
                displayNameOf(jwt, keycloakId),
                jwt.getClaimAsString(EMAIL_CLAIM),
                role
        ).user());
    }

    @Override
    public UserDto getCurrentUser() {
        UUID keycloakId = currentUser.keycloakId();
        log.info("GET /api/users/me called by keycloakId={}", keycloakId);
        return userMapper.toDto(userService.getUserByKeycloakId(keycloakId));
    }

    @Override
    public UserDto updateCurrentUser(UpdateUserRequest updateUserRequest) {
        UUID keycloakId = currentUser.keycloakId();
        log.info("PUT /api/users/me called by keycloakId={}", keycloakId);
        return userMapper.toDto(userService.updateProfile(
                keycloakId,
                updateUserRequest.displayName(),
                updateUserRequest.email()
        ));
    }

    @Override
    public UserDto getUser(UUID userId) {
        log.info("GET /api/users/{} called by keycloakId={}", userId, currentUser.keycloakId());
        throw new NotImplementedException("getUser");
    }

    private static String displayNameOf(Jwt jwt, UUID keycloakId) {
        String displayName = jwt.getClaimAsString(DISPLAY_NAME_CLAIM);
        if (displayName == null || displayName.isBlank()) {
            throw new ForbiddenException("User with keycloakId " + keycloakId + " is missing a display name in the access token.");
        }
        return displayName.trim();
    }

    private static Role roleOf(Jwt jwt, UUID keycloakId) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap(REALM_ACCESS_CLAIM);
        if (realmAccess == null
                || !(realmAccess.get(ROLES_KEY) instanceof Collection<?> roles)) {
            throw new ForbiddenException("User with keycloakId " + keycloakId + " is missing fields in the access token.");
        }
        return roles.stream()
                .map(Object::toString)
                .map(name -> name.toUpperCase(Locale.ROOT))
                .flatMap(name -> Arrays.stream(Role.values())
                        .filter(role -> role.name().equals(name)))
                .max(Comparator.naturalOrder())
                .orElseThrow(() -> new ForbiddenException("User with keycloakId " + keycloakId + " is missing valid role."));
    }
}
