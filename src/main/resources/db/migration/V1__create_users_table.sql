CREATE TABLE users
(
    id           UUID PRIMARY KEY,
    keycloak_id  UUID         NOT NULL UNIQUE,
    display_name VARCHAR(255) NOT NULL,
    email        VARCHAR(255) NOT NULL UNIQUE,
    role         VARCHAR(20)  NOT NULL
);
