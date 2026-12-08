package be.winx.lms_backend.module.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

/**
 * Composite primary key of {@link CourseModule}: one module is linked to one course at most once.
 */
@Embeddable
public record CourseModuleId(
        @Column(name = "course_id")
        UUID courseId,

        @Column(name = "module_id")
        UUID moduleId
) implements Serializable {
}
