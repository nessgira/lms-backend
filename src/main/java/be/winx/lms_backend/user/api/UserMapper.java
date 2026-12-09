package be.winx.lms_backend.user.api;

import be.winx.lms_backend.generated.model.Role;
import be.winx.lms_backend.generated.model.UserDto;
import be.winx.lms_backend.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getDisplayName(),
                user.getEmail(),
                Role.valueOf(user.getRole().name())
        );
    }
}
