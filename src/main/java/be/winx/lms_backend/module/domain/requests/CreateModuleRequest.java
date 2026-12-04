package be.winx.lms_backend.module.domain.requests;

import jakarta.validation.constraints.NotBlank;

public record CreateModuleRequest(
        @NotBlank
        String name
) {
}
