package be.winx.lms_backend.module.domain;

import be.winx.lms_backend.course.domain.Course;
import jakarta.persistence.*;

/**
 * The link between a {@link Course} and a {@link LearningModule}.
 * <p>
 * The position of the module is stored here, on the link, because the same module can have a
 * different position in every course it belongs to (see docs/domain-rules.md §3).
 */
@Entity
@Table(name = "course_modules")
public class CourseModule {

    @EmbeddedId
    private CourseModuleId id;

    @MapsId("courseId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    @MapsId("moduleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "module_id")
    private LearningModule module;

    @Column(nullable = false)
    private int position;

    protected CourseModule() {
    }

    public CourseModule(Course course, LearningModule module, int position) {
        this.id = new CourseModuleId(course.getId(), module.getId());
        this.course = course;
        this.module = module;
        this.position = position;
    }

    public CourseModuleId getId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }

    public LearningModule getModule() {
        return module;
    }

    public int getPosition() {
        return position;
    }
}
