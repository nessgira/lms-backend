package be.winx.lms_backend.class_group.api.dto;

import be.winx.lms_backend.class_group.api.ClassMemberDto;

import java.util.List;
import java.util.UUID;

public record ClassGroupOverviewDto(
        UUID id,
        String name,
        List<ClassMemberDto> coaches,
        List<ClassMemberDto> students
) {
}