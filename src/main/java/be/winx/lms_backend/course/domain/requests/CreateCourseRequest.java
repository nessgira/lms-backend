package be.winx.lms_backend.course.domain.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record CreateCourseRequest(@Valid @NotBlank String name) {
}
