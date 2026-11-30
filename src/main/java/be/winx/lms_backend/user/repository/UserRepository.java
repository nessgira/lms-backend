package be.winx.lms_backend.user.repository;

import be.winx.lms_backend.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByKeycloakId(UUID keycloakId);
}
