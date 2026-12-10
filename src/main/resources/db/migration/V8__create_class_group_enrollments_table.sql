CREATE TABLE enrollments (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL,
    class_group_id UUID NOT NULL,

    CONSTRAINT fk_enrollments_users FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_enrollments_class_groups FOREIGN KEY (class_group_id) REFERENCES class_groups(id),
    CONSTRAINT uq_enrollments_student_class_group UNIQUE (student_id, class_group_id)
)