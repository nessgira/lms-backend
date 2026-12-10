package be.winx.lms_backend.class_group.api.dto;

import java.util.UUID;

/**
 * A coach or student as shown in the class overview.
 * Only the fields every member of the class may see (docs/domain-rules.md §5).
 */
public record ClassMemberDto(
        UUID id,
        String displayName,
        String email
) {
}