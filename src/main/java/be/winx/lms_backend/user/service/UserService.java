package be.winx.lms_backend.user.service;

import be.winx.lms_backend.common.exception.BusinessException;
import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final KeycloakUserService keycloakUserService;

    public UserService(UserRepository userRepository, KeycloakUserService keycloakUserService) {
        this.userRepository = userRepository;
        this.keycloakUserService = keycloakUserService;
    }

    @Transactional
    public ProvisionResult provisionUser(UUID keycloakId, String displayName, String email, Role role) {
        log.info("provisionUser called for keycloakId={}", keycloakId);

        return userRepository.findByKeycloakId(keycloakId)
                .map(existing -> {
                    existing.updateProfile(displayName, email);
                    log.info("Existing user {} updated from token", existing.getId());
                    return new ProvisionResult(existing, false);
                })
                .orElseGet(() -> {
                    User created = userRepository.save(new User(keycloakId, displayName, email, role));
                    log.info("New user {} created with role {}", created.getId(), created.getRole());
                    return new ProvisionResult(created, true);
                });
    }

    public User getUserByKeycloakId(UUID keycloakId) {
        log.info("getUserByKeycloakId called for keycloakId={}", keycloakId);

        return userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> NotFoundException.userNotFound(keycloakId));
    }

    @Transactional
    public User updateProfile(UUID keycloakId, String displayName, String email, String password, String repeatPassword) {
        log.info("updateUserByKeycloakId called for keycloakId={}", keycloakId);

        boolean passwordChange = password != null && !password.isBlank();
        if (passwordChange && !password.equals(repeatPassword)) {
            throw new BusinessException("repeatPassword", "passwords do not match", HttpStatus.BAD_REQUEST);
        }

        User user = getUserByKeycloakId(keycloakId);
        String newDisplayName = displayName.trim();
        String newEmail = email.trim().toLowerCase(Locale.ROOT);

        // Keycloak is the source of truth, so it goes first: if it refuses (e.g. email already exists),
        // nothing has changed yet. Our users table keeps a copy for queries such as course participants.
        if (!newDisplayName.equals(user.getDisplayName()) || !newEmail.equals(user.getEmail())) {
            keycloakUserService.updateProfile(keycloakId, newDisplayName, newEmail);
        }
        if (passwordChange) {
            keycloakUserService.updatePassword(keycloakId, password);
        }

        user.updateProfile(newDisplayName, newEmail);
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataAccessException e) {
            log.error("Keycloak was updated but saving user {} (keycloakId={}) in the database failed."
                    + "Keycloak and the database are now out of sync.", user.getId(), keycloakId, e);
            throw e;
        }
    }
}
