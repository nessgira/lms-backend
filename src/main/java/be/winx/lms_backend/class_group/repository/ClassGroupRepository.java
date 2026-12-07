package be.winx.lms_backend.class_group.repository;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClassGroupRepository extends JpaRepository<ClassGroup, UUID> {
    boolean existsByName(String name);
}
