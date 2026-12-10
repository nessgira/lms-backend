package be.winx.lms_backend.codelab.api.dto;

import java.util.UUID;

public record CodelabDto(
        UUID id,
        String name,
        String description,
        String url
) {
}
