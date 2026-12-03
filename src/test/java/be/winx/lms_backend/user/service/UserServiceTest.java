package be.winx.lms_backend.user.service;

import be.winx.lms_backend.common.exception.BusinessException;
import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import be.winx.lms_backend.user.service.KeycloakUserService.ProfileSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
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
    void provisionUser_whenUserAlreadyExists_returnsItWithoutOverwritingFromToken() {
        UUID keycloakId = UUID.randomUUID();
        User existing = new User(keycloakId, "Current name", "current@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(existing));

        ProvisionResult result = userService.provisionUser(keycloakId, "Stale name", "stale@example.com", Role.STUDENT);

        assertThat(result.created()).isFalse();
        assertThat(result.user()).isSameAs(existing);
        assertThat(existing.getDisplayName()).isEqualTo("Current name");
        assertThat(existing.getEmail()).isEqualTo("current@example.com");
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

    private static final String CURRENT = "current-pass";

    private User existingUser(UUID keycloakId) {
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        when(userRepository.saveAndFlush(user)).thenReturn(user);
        return user;
    }

    @Test
    void updateProfile_newDisplayName_updatesKeycloakThenDatabase_withoutPasswordCheck() {
        UUID keycloakId = UUID.randomUUID();
        User user = existingUser(keycloakId);

        User result = userService.updateProfile(keycloakId, " Ada Lovelace ", "ada@example.com", null, "", "");

        verify(keycloakUserService).updateProfile(keycloakId, "Ada Lovelace", "ada@example.com");
        verify(keycloakUserService, never()).verifyCurrentPassword(any(), any());
        verify(keycloakUserService, never()).updatePassword(any(), any());
        assertThat(result.getDisplayName()).isEqualTo("Ada Lovelace");
        verify(userRepository).saveAndFlush(user);
    }

    @Test
    void updateProfile_nothingChanged_doesNotCallKeycloak() {
        UUID keycloakId = UUID.randomUUID();
        User user = existingUser(keycloakId);

        userService.updateProfile(keycloakId, "Ada", "ada@example.com", null, null, null);

        verifyNoInteractions(keycloakUserService);
        verify(userRepository).saveAndFlush(user);
    }

    @Test
    void updateProfile_newEmail_checksCurrentPasswordThenUpdatesKeycloakAndDatabase() {
        UUID keycloakId = UUID.randomUUID();
        existingUser(keycloakId);

        User result = userService.updateProfile(keycloakId, "Ada", " New@Example.com ", CURRENT, null, null);

        InOrder inOrder = inOrder(keycloakUserService);
        inOrder.verify(keycloakUserService).verifyCurrentPassword(keycloakId, CURRENT);
        inOrder.verify(keycloakUserService).updateProfile(keycloakId, "Ada", "new@example.com");
        verify(keycloakUserService, never()).updatePassword(any(), any());
        assertThat(result.getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void updateProfile_matchingPasswords_checksCurrentPasswordThenResetsPassword() {
        UUID keycloakId = UUID.randomUUID();
        existingUser(keycloakId);

        userService.updateProfile(keycloakId, "Ada", "ada@example.com", CURRENT, "s3cret!", "s3cret!");

        InOrder inOrder = inOrder(keycloakUserService);
        inOrder.verify(keycloakUserService).verifyCurrentPassword(keycloakId, CURRENT);
        inOrder.verify(keycloakUserService).updatePassword(keycloakId, "s3cret!");
        verify(keycloakUserService, never()).updateProfile(any(), any(), any());
    }

    @Test
    void updateProfile_passwordChangeWithoutCurrentPassword_throwsAndChangesNothing() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "ada@example.com", " ", "s3cret!", "s3cret!"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("current password is required")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);

        verifyNoInteractions(keycloakUserService);
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateProfile_wrongCurrentPassword_throwsAndChangesNothing() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        doThrow(new BusinessException("currentPassword", "current password is incorrect", HttpStatus.BAD_REQUEST))
                .when(keycloakUserService).verifyCurrentPassword(keycloakId, "wrong");

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "new@example.com", "wrong", null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("current password is incorrect");

        verify(keycloakUserService, never()).updateProfile(any(), any(), any());
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateProfile_passwordsDoNotMatch_throwsAndChangesNothing() {
        UUID keycloakId = UUID.randomUUID();

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "new@example.com", CURRENT, "one", "two"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("passwords do not match")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);

        verifyNoInteractions(keycloakUserService, userRepository);
    }

    @Test
    void updateProfile_emailTakenInDatabase_throwsConflictBeforeCallingKeycloak() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndKeycloakIdNot("taken@example.com", keycloakId)).thenReturn(true);

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "taken@example.com", CURRENT, null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("email already exists")
                .extracting("status").isEqualTo(HttpStatus.CONFLICT);

        verifyNoInteractions(keycloakUserService);
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateProfile_emailAlreadyExistsInKeycloak_doesNotTouchDatabase() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        doThrow(new BusinessException("email", "email already exists", HttpStatus.CONFLICT))
                .when(keycloakUserService).updateProfile(keycloakId, "Other", "taken@example.com");

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Other", "taken@example.com", CURRENT, null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("email already exists");

        assertThat(user.getEmail()).isEqualTo("ada@example.com");
        assertThat(user.getDisplayName()).isEqualTo("Ada");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateProfile_passwordRejectedAfterProfileUpdate_restoresKeycloakProfile() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        ProfileSnapshot previous = new ProfileSnapshot("Ada", "ada@example.com", true);
        when(keycloakUserService.updateProfile(keycloakId, "Bloom", "bloom@alfea.com")).thenReturn(previous);
        doThrow(new BusinessException("password", "password does not meet the requirements", HttpStatus.BAD_REQUEST))
                .when(keycloakUserService).updatePassword(keycloakId, "123");

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Bloom", "bloom@alfea.com", CURRENT, "123", "123"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("password does not meet the requirements");

        verify(keycloakUserService).restoreProfile(keycloakId, previous);
        assertThat(user.getEmail()).isEqualTo("ada@example.com");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateProfile_restoreFails_keepsOriginalErrorWithRestoreFailureSuppressed() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        ProfileSnapshot previous = new ProfileSnapshot("Ada", "ada@example.com", true);
        when(keycloakUserService.updateProfile(keycloakId, "Ada", "new@example.com")).thenReturn(previous);
        BusinessException rejected = new BusinessException("password", "password does not meet the requirements", HttpStatus.BAD_REQUEST);
        doThrow(rejected).when(keycloakUserService).updatePassword(keycloakId, "123");
        IllegalStateException restoreFailure = new IllegalStateException("Keycloak down");
        doThrow(restoreFailure).when(keycloakUserService).restoreProfile(keycloakId, previous);

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "new@example.com", CURRENT, "123", "123"))
                .isSameAs(rejected)
                .hasSuppressedException(restoreFailure);
    }

    @Test
    void updateProfile_emailConflictInDatabaseAfterKeycloakUpdate_restoresKeycloakAndThrowsConflict() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        ProfileSnapshot previous = new ProfileSnapshot("Ada", "ada@example.com", true);
        when(keycloakUserService.updateProfile(keycloakId, "Ada", "new@example.com")).thenReturn(previous);
        when(userRepository.saveAndFlush(user)).thenThrow(new DataIntegrityViolationException("duplicate email"));

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "new@example.com", CURRENT, null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("email already exists")
                .extracting("status").isEqualTo(HttpStatus.CONFLICT);

        verify(keycloakUserService).restoreProfile(keycloakId, previous);
    }

    @Test
    void updateProfile_databaseUnavailableAfterKeycloakUpdate_restoresKeycloakAndRethrows() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User(keycloakId, "Ada", "ada@example.com", Role.STUDENT);
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));
        ProfileSnapshot previous = new ProfileSnapshot("Ada", "ada@example.com", true);
        when(keycloakUserService.updateProfile(keycloakId, "Bloom", "ada@example.com")).thenReturn(previous);
        when(userRepository.saveAndFlush(user)).thenThrow(new QueryTimeoutException("db down"));

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Bloom", "ada@example.com", null, null, null))
                .isInstanceOf(QueryTimeoutException.class);

        verify(keycloakUserService).restoreProfile(keycloakId, previous);
    }

    @Test
    void updateProfile_userNotFound_throwsNotFoundException() {
        UUID keycloakId = UUID.randomUUID();
        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateProfile(keycloakId, "Ada", "ada@example.com", CURRENT, null, null))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(keycloakUserService);
    }
}
