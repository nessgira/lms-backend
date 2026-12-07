package be.winx.lms_backend.module.api.dto;

import java.util.UUID;

public record ModuleDto(
        UUID id,
        String name,
        UUID courseId
) {
}
