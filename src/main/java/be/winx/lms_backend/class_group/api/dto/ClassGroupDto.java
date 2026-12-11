package be.winx.lms_backend.class_group.api.dto;

import java.util.UUID;

public record ClassGroupDto(
        UUID id,
        String name
) {
}