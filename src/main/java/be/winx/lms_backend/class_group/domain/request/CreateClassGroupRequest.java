package be.winx.lms_backend.class_group.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateClassGroupRequest(
        @NotBlank(message = "Name is a required field.")
        @Pattern(regexp = "^[A-Z]+_[0-9]{4}_(0[1-9]|1[0-2])$",
                message = "Name must follow the format <TOPIC>_YYYY_MM with uppercase letters, a 4-digit year, and a valid month (01-12).")
        String name
) {
}
