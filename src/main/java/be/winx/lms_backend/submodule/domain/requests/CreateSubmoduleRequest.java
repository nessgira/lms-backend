package be.winx.lms_backend.submodule.domain.requests;

import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * @param moduleId optional: the module to link the new submodule to right away
 */
public record CreateSubmoduleRequest(
        @NotBlank
        String name,

        @Nullable
        UUID moduleId
) {
}
