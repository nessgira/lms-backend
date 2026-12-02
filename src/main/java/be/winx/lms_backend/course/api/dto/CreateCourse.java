package be.winx.lms_backend.course.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record CreateCourse(@Valid @NotBlank String name) {
}
