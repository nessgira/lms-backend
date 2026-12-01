package be.winx.lms_backend;

import java.util.List;

/**
 * What the backend "sees" about the caller, extracted from the Keycloak JWT.
 */
public record MeResponse(
        String keycloakId,
        String username,
        String email,
        String firstName,
        String lastName,
        List<String> roles
) {
}