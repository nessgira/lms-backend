-- A submodule can belong to several modules, or to none (see docs/domain-rules.md §3).
-- The order is stored per module, on the link.

CREATE TABLE submodules
(
    id   UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE module_submodules
(
    module_id    UUID    NOT NULL,
    submodule_id UUID    NOT NULL,
    position     INTEGER NOT NULL,
    CONSTRAINT pk_module_submodules PRIMARY KEY (module_id, submodule_id),
    CONSTRAINT fk_module_submodules_module FOREIGN KEY (module_id) REFERENCES modules (id),
    CONSTRAINT fk_module_submodules_submodule FOREIGN KEY (submodule_id) REFERENCES submodules (id)
);

-- The primary key already serves lookups by module_id; this index serves lookups by submodule_id.
CREATE INDEX idx_module_submodules_submodule_id ON module_submodules (submodule_id);
