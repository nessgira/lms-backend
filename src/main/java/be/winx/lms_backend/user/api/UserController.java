package be.winx.lms_backend.user.api;

import be.winx.lms_backend.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(path = "/users")
public class UserController {

    private final UserService userService;
    Logger log = LoggerFactory.getLogger(UserController.class);

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(path = "/me", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto registerCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        return UserMapper.toDto(userService.createStudent(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString("user_name"),
                jwt.getClaimAsString("display_name"),
                jwt.getClaimAsString("email")
        ));
    }

}
