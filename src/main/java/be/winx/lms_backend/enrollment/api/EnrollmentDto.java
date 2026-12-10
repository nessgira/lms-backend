package be.winx.lms_backend.enrollment.api;

import be.winx.lms_backend.class_group.api.ClassGroupDto;

import java.util.UUID;

public record EnrollmentDto(UUID id, ClassGroupDto classGroup) {
}
