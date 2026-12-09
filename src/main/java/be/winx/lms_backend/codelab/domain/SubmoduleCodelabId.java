package be.winx.lms_backend.codelab.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record SubmoduleCodelabId(
        @Column(name = "submodule_id")
        UUID submoduleId,

        @Column(name = "codelab_id")
        UUID codelabId
) implements Serializable {
}
