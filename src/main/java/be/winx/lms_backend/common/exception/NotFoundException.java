package be.winx.lms_backend.common.exception;

import java.util.UUID;

public class NotFoundException extends RuntimeException {
    private NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException userNotFound(UUID keycloakId) {
        return new NotFoundException("User with keycloakId " + keycloakId + " not found.");
    }
}
