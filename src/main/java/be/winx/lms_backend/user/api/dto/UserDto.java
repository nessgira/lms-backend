package be.winx.lms_backend.user.api.dto;

import be.winx.lms_backend.user.domain.Role;

import java.util.UUID;

public record UserDto(
        UUID id,
        String displayName,
        String email,
        Role role
) {
}