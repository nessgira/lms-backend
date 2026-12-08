package be.winx.lms_backend.course.domain.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCourseRequest(@Valid @NotBlank @Size(max = 255) String name) {
}
