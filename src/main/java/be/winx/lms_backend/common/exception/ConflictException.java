package be.winx.lms_backend.common.exception;

import java.util.UUID;

public class ConflictException extends RuntimeException {
    private ConflictException(String message) {
        super(message);
    }

    public static ConflictException userWithKeycloakIdAlreadyExists(UUID keycloakId) {
        return new ConflictException("A user with keycloakId " + keycloakId + " already exists.");
    }
}
