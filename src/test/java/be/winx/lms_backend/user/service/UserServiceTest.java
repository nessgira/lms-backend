package be.winx.lms_backend.user.service;

import be.winx.lms_backend.common.exception.BusinessException;
import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.service.KeycloakUserService;
import be.winx.lms_backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private KeycloakUserService keycloakUserService;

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

    private User existingUser(UUID keycloakId) {
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        when(userRepository.saveAndFlush(user)).thenReturn(user);
        return user;
    }

    @Test
    void updateProfile_newDisplayName_updatesKeycloakThenDatabase() {
        UUID keycloakId = UUID.randomUUID();
        User user = existingUser(keycloakId);

        User result = userService.updateProfile(keycloakId, " Ada Lovelace ", "ada@example.com", "", "");

        verify(keycloakUserService).updateProfile(keycloakId, "Ada Lovelace", "ada@example.com");
        verify(keycloakUserService, never()).updatePassword(any(), any());
        assertThat(result.getDisplayName()).isEqualTo("Ada Lovelace");
        verify(userRepository).saveAndFlush(user);
    }

    @Test
    void updateProfile_nothingChanged_doesNotCallKeycloak() {
        UUID keycloakId = UUID.randomUUID();
        User user = existingUser(keycloakId);

        userService.updateProfile(keycloakId, "Ada", "ada@example.com", null, null);

        verifyNoInteractions(keycloakUserService);
        verify(userRepository).saveAndFlush(user);
    }

    @Test
    void updateProfile_newEmail_updatesKeycloakAndDatabase() {
        UUID keycloakId = UUID.randomUUID();
        existingUser(keycloakId);

        User result = userService.updateProfile(keycloakId, "Ada", " New@Example.com ", null, null);

        verify(keycloakUserService).updateProfile(keycloakId, "Ada", "new@example.com");
        verify(keycloakUserService, never()).updatePassword(any(), any());
        assertThat(result.getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void updateProfile_matchingPasswords_resetsPasswordInKeycloak() {
        UUID keycloakId = UUID.randomUUID();
        existingUser(keycloakId);

        userService.updateProfile(keycloakId, "Ada", "ada@example.com", "s3cret!", "s3cret!");

        verify(keycloakUserService).updatePassword(keycloakId, "s3cret!");
        verify(keycloakUserService, never()).updateProfile(any(), any(), any());
    }

    @Test
    void updateProfile_passwordsDoNotMatch_throwsAndChangesNothing() {
        UUID keycloakId = UUID.randomUUID();

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "new@example.com", "one", "two"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("passwords do not match")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);

        verifyNoInteractions(keycloakUserService, userRepository);
    }

    @Test
    void updateProfile_emailAlreadyExistsInKeycloak_doesNotTouchDatabase() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        doThrow(new BusinessException("email", "email already exists", HttpStatus.CONFLICT))
                .when(keycloakUserService).updateProfile(keycloakId, "Other", "taken@example.com");

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Other", "taken@example.com", null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("email already exists");

        assertThat(user.getEmail()).isEqualTo("ada@example.com");
        assertThat(user.getDisplayName()).isEqualTo("Ada");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateProfile_databaseFailsAfterKeycloakUpdate_rethrows() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        when(userRepository.saveAndFlush(user)).thenThrow(new DataIntegrityViolationException("duplicate email"));

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "new@example.com", null, null))
                .isInstanceOf(DataIntegrityViolationException.class);

        verify(keycloakUserService).updateProfile(keycloakId, "Ada", "new@example.com");
    }

    @Test
    void updateProfile_userNotFound_throwsNotFoundException() {
        UUID keycloakId = UUID.randomUUID();
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "ada@example.com", null, null))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(keycloakUserService);
    }
}