package be.winx.lms_backend.user.api;

import be.winx.lms_backend.user.domain.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getDisplayName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
