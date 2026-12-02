package be.winx.lms_backend.user.service;

import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void provisionUser_whenUserAlreadyExists_updatesProfileInsteadOfCreatingNewUser() {
        UUID keycloakId = UUID.randomUUID();
        User existing = new User(keycloakId, "Old name", "old@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(existing));

        ProvisionResult result = userService.provisionUser(keycloakId, "New name", "new@example.com", Role.STUDENT);

        assertThat(result.created()).isFalse();
        assertThat(result.user()).isSameAs(existing);
        assertThat(existing.getDisplayName()).isEqualTo("New name");
        assertThat(existing.getEmail()).isEqualTo("new@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void provisionUser_whenUserDoesNotExist_createsNewUser() {
        UUID keycloakId = UUID.randomUUID();
        User existing = new User(keycloakId, "New name", "new@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenReturn(existing);

        ProvisionResult result = userService.provisionUser(keycloakId, "New name", "new@example.com", Role.STUDENT);

        assertThat(result.created()).isTrue();
        assertThat(result.user()).isSameAs(existing);
        assertThat(existing.getDisplayName()).isEqualTo("New name");
        assertThat(existing.getEmail()).isEqualTo("new@example.com");
        verify(userRepository).save(any());
    }

    @Test
    void getUserByKeycloakId_whenUserAlreadyExists_returnsUser() {
        UUID keycloakId = UUID.randomUUID();
        User existing = new User(keycloakId, "New name", "new@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(existing));

        User foundUser = userService.getUserByKeycloakId(keycloakId);

        assertThat(foundUser)
                .usingRecursiveComparison()
                .isEqualTo(existing);
    }

    @Test
    void getUserByKeycloakId_whenUserDoesNotExist_throwNotFoundException() {
        UUID keycloakId = UUID.randomUUID();
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByKeycloakId(keycloakId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("User with keycloakId " + keycloakId + " not found.");
    }
}
