-- A composite key only serves lookups that start with its first column.

-- The unique constraint (student_id, class_group_id) serves lookups by student_id;
-- this index serves "which students are in class X".
CREATE INDEX idx_enrollments_class_group_id ON enrollments (class_group_id);

-- The primary key (class_group_id, user_id) serves lookups by class;
-- this index serves "which classes is coach X a coach of".
CREATE INDEX idx_class_group_coaches_user_id ON class_group_coaches (user_id);
