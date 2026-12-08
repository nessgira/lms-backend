package be.winx.lms_backend.module.domain.requests;

import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * @param courseId optional: the course to link the new module to right away
 */
public record CreateModuleRequest(
        @NotBlank
        String name,

        @Nullable
        UUID courseId
) {
}
