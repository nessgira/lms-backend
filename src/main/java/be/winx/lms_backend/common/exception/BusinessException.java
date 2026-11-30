package be.winx.lms_backend.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final String field;
    private final HttpStatus status;

    public BusinessException(String message, HttpStatus status) {
        this(null, message, status);
    }

    public BusinessException(String field, String message, HttpStatus status) {
        super(message);
        this.field = field;
        this.status = status;
    }

    public String getField() { return field; }
    public HttpStatus getStatus() { return status; }
}