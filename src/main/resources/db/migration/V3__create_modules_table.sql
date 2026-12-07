CREATE TABLE modules
(
    id           UUID PRIMARY KEY,
    course_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    CONSTRAINT fk_modules_course FOREIGN KEY (course_id) REFERENCES courses (id)
);

CREATE INDEX idx_modules_course_id ON modules (course_id);