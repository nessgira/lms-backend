package be.winx.lms_backend.submodule.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

/**
 * Composite primary key of {@link ModuleSubmodule}: one submodule is linked to one module at most once.
 */
@Embeddable
public record ModuleSubmoduleId(
        @Column(name = "module_id")
        UUID moduleId,

        @Column(name = "submodule_id")
        UUID submoduleId
) implements Serializable {
}
