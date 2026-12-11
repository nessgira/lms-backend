package be.winx.lms_backend.enrollment.repository;

import be.winx.lms_backend.enrollment.domain.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    boolean existsByStudentIdAndClassGroupId(UUID studentId, UUID classGroupId);

    boolean existsByStudentIdAndClassGroupCourseId(UUID studentId, UUID courseId);
}
