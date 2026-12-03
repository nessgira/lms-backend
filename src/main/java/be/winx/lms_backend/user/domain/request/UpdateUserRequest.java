package be.winx.lms_backend.user.domain.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "display name is required")
        @Size(max = 255, message = "display name is too long")
        String displayName,

        @NotBlank(message = "email is required")
        @Email(message = "email is not valid")
        String email,

        // Required when the email or password changes.
        String currentPassword,
        String password,
        String repeatPassword
) {}
