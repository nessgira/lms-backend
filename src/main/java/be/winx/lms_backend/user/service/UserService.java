package be.winx.lms_backend.user.service;

import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
}
