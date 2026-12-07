-- A module can now belong to several courses, or to none (see docs/domain-rules.md §3).
-- The link moves from modules.course_id to a join table that also stores the order per course.

CREATE TABLE course_modules
(
    course_id UUID    NOT NULL,
    module_id UUID    NOT NULL,
    position  INTEGER NOT NULL,
    CONSTRAINT pk_course_modules PRIMARY KEY (course_id, module_id),
    CONSTRAINT fk_course_modules_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_course_modules_module FOREIGN KEY (module_id) REFERENCES modules (id)
);

-- The primary key already serves lookups by course_id; this index serves lookups by module_id.
CREATE INDEX idx_course_modules_module_id ON course_modules (module_id);

-- Keep the existing links. Until now modules were listed by name, so that becomes their position.
INSERT INTO course_modules (course_id, module_id, position)
SELECT course_id,
       id,
       ROW_NUMBER() OVER (PARTITION BY course_id ORDER BY name) - 1
FROM modules;

ALTER TABLE modules DROP CONSTRAINT fk_modules_course;
DROP INDEX idx_modules_course_id;
ALTER TABLE modules DROP COLUMN course_id;
