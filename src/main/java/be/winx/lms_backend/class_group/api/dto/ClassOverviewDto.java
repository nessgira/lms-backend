package be.winx.lms_backend.class_group.api.dto;

import java.util.List;
import java.util.UUID;

public record ClassOverviewDto(
        UUID id,
        String name,
        List<ClassMemberDto> coaches,
        List<ClassMemberDto> students
) {
}
