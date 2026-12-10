package be.winx.lms_backend.module.domain;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * A block of course content, e.g. "Java Fundamentals".
 * <p>
 * A module exists on its own: it can be linked to zero, one or several courses
 * through {@link CourseModule} (see docs/domain-rules.md §3).
 */
@Entity
@Table(name = "modules")
public class LearningModule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    protected LearningModule() {
    }

    public LearningModule(String name) {
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void rename(String name) {
        this.name = name;
    }
}
