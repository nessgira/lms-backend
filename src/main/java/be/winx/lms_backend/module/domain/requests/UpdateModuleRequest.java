package be.winx.lms_backend.module.domain.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code PUT /api/modules/{id}}: the new name of the module.
 * The maximum is the length of the {@code modules.name} column.
 */
public record UpdateModuleRequest(
        @NotBlank
        @Size(max = 255)
        String name
) {
}