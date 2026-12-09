package be.winx.lms_backend.submodule.api.dto;

import java.util.UUID;

public record SubmoduleDto(
        UUID id,
        String name
) {
}
