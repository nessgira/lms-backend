-- A class is linked to at most one course, and a course can be used by several classes
-- (see docs/domain-rules.md §4). The course is optional when a class is created, and existing
-- classes have none yet, so the column is nullable.

ALTER TABLE class_groups ADD COLUMN course_id UUID;

ALTER TABLE class_groups
    ADD CONSTRAINT fk_class_groups_course FOREIGN KEY (course_id) REFERENCES courses (id);

-- PostgreSQL does not index foreign keys automatically; this serves "which classes use course X".
CREATE INDEX idx_class_groups_course_id ON class_groups (course_id);
