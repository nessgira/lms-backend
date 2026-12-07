package be.winx.lms_backend.module.repository;

import be.winx.lms_backend.module.domain.LearningModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ModuleRepository extends JpaRepository<LearningModule, UUID> {

    List<LearningModule> findAllByOrderByNameAsc();

    @Query("""
            select cm.module
            from CourseModule cm
            where cm.course.id = :courseId
            order by cm.position
            """)
    List<LearningModule> findAllByCourseIdOrderByPosition(UUID courseId);
}
