package be.winx.lms_backend.class_group.api.dto;

import java.util.UUID;

public record ClassMemberDto(
        UUID id,
        String name,
        String email
) {
}
