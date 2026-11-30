package be.winx.lms_backend.user.service;

import be.winx.lms_backend.common.exception.ConflictException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public User createStudent(UUID keycloakId, String userName, String displayName, String email) {
        if (userRepository.existsByKeycloakId(keycloakId)) {
            throw ConflictException.userWithKeycloakIdAlreadyExists(keycloakId);
        }

        return userRepository.save(new User(keycloakId, userName, displayName, email, Role.STUDENT));
    }
}
