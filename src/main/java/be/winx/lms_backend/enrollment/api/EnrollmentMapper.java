package be.winx.lms_backend.enrollment.api;

import be.winx.lms_backend.class_group.api.ClassGroupMapper;
import be.winx.lms_backend.enrollment.domain.Enrollment;
import org.springframework.stereotype.Component;

@Component
public class EnrollmentMapper {

    private final ClassGroupMapper classGroupMapper;

    public EnrollmentMapper(ClassGroupMapper classGroupMapper) {
        this.classGroupMapper = classGroupMapper;
    }

    public EnrollmentDto toDto(Enrollment enrollment) {
        return new EnrollmentDto(
                enrollment.getId(),
                classGroupMapper.toDto(enrollment.getClassGroup())
        );
    }
}
