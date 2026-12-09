package be.winx.lms_backend.common.exception;

/**
 * Thrown by a controller method that the API contract ({@code lms-api.yml}) already defines,
 * but that is not built yet. Returns 501, so the frontend can tell "not built yet" apart from a bug.
 */
public class NotImplementedException extends RuntimeException {

    public NotImplementedException(String operationId) {
        super("Operation " + operationId + " is in the API contract but not implemented yet.");
    }
}
