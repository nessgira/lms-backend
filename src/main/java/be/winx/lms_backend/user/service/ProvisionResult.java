package be.winx.lms_backend.user.service;

import be.winx.lms_backend.user.domain.User;

public record ProvisionResult(User user, boolean created) {
}
