CREATE TABLE codelabs
(
    id   UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    url VARCHAR(255) NOT NULL
);

CREATE TABLE submodule_codelabs
(
    submodule_id    UUID    NOT NULL,
    codelab_id UUID    NOT NULL,
    position     INTEGER NOT NULL,
    CONSTRAINT pk_submodule_codelabs PRIMARY KEY (submodule_id, codelab_id),
    CONSTRAINT fk_module_codelabs_submodules_module FOREIGN KEY (submodule_id) REFERENCES submodules (id),
    CONSTRAINT fk_module_codelabs_codelabs FOREIGN KEY (codelab_id) REFERENCES codelabs (id)
);


CREATE INDEX idx_module_codelabs_codelabs_id ON submodule_codelabs (codelab_id);
