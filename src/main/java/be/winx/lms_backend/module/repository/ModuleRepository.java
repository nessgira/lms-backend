package be.winx.lms_backend.module.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import be.winx.lms_backend.module.domain.CourseModule;

import java.util.UUID;

public interface ModuleRepository extends JpaRepository<CourseModule, UUID> {
}
