package be.winx.lms_backend.module.domain;

import be.winx.lms_backend.course.domain.Course;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "modules")
public class CourseModule {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @JoinColumn(name = "course_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Course course;

    protected CourseModule() {
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Course getCourse() {
        return course;
    }

    public CourseModule(String name, Course course) {
        this.name = name;
        this.course = course;
    }
}
