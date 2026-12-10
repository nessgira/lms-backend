package be.winx.lms_backend.codelab.domain.requests;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCodelabRequest(
        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Size(max = 1000)
        String description,

        @Nullable
        @Size(max = 255)
        String url
) {
}
