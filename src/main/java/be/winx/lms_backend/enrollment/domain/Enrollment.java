package be.winx.lms_backend.enrollment.domain;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_group_id")
    private ClassGroup classGroup;

    protected Enrollment() {}

    public Enrollment(User student, ClassGroup classGroup) {
        if (student == null) throw new IllegalArgumentException("The provided student cannot be null.");
        if (classGroup == null) throw new IllegalArgumentException("The provided classGroup cannot be null.");
        if (!student.hasRole(Role.STUDENT)) throw new IllegalArgumentException("The provided user is not a student.");

        this.student = student;
        this.classGroup = classGroup;
    }

    public UUID getId() {
        return id;
    }

    public User getStudent() {
        return student;
    }

    public ClassGroup getClassGroup() {
        return classGroup;
    }
}
