CREATE TABLE class_groups
(
    id          UUID PRIMARY KEY,
    keycloak_id UUID         NOT NULL UNIQUE,
    name        VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE class_group_coaches
(
    class_group_id UUID NOT NULL,
    user_id        UUID NOT NULL,
    PRIMARY KEY (class_group_id, user_id),

    CONSTRAINT fk_class_group_coaches_class_groups
        FOREIGN KEY (class_group_id) REFERENCES class_groups (id),
    CONSTRAINT fk_class_group_coaches_users
        FOREIGN KEY (user_id) REFERENCES users (id)
);