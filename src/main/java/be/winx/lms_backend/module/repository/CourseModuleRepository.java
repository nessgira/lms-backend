package be.winx.lms_backend.module.repository;

import be.winx.lms_backend.module.domain.CourseModule;
import be.winx.lms_backend.module.domain.CourseModuleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface CourseModuleRepository extends JpaRepository<CourseModule, CourseModuleId> {

    @Query("""
            select coalesce(max(cm.position) + 1, 0)
            from CourseModule cm
            where cm.course.id = :courseId
            """)
    int findNextPositionForCourse(UUID courseId);
}
