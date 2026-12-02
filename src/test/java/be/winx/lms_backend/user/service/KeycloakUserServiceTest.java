package be.winx.lms_backend.user.keycloak;

import be.winx.lms_backend.common.exception.BusinessException;
import be.winx.lms_backend.user.service.KeycloakUserService;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeycloakUserServiceTest {

    private final UUID keycloakId = UUID.randomUUID();

    @Mock
    private RealmResource realm;
    @Mock
    private UsersResource users;
    @Mock
    private UserResource userResource;

    @InjectMocks
    private KeycloakUserService keycloakUserService;

    @BeforeEach
    void setUp() {
        when(realm.users()).thenReturn(users);
        when(users.get(keycloakId.toString())).thenReturn(userResource);
    }

    @Test
    void updateProfile_setsDisplayNameEmailAndUsername_andKeepsOtherAttributes() {
        UserRepresentation existing = new UserRepresentation();
        existing.singleAttribute("display_name", "Ada");
        existing.singleAttribute("other", "kept");
        when(userResource.toRepresentation()).thenReturn(existing);

        keycloakUserService.updateProfile(keycloakId, "Ada Lovelace", "new@example.com");

        ArgumentCaptor<UserRepresentation> captor = ArgumentCaptor.forClass(UserRepresentation.class);
        verify(userResource).update(captor.capture());
        assertThat(captor.getValue().firstAttribute("display_name")).isEqualTo("Ada Lovelace");
        assertThat(captor.getValue().firstAttribute("other")).isEqualTo("kept");
        assertThat(captor.getValue().getEmail()).isEqualTo("new@example.com");
        assertThat(captor.getValue().getUsername()).isEqualTo("new@example.com");
    }

    @Test
    void updateProfile_whenKeycloakAnswers409_throwsEmailAlreadyExists() {
        when(userResource.toRepresentation()).thenReturn(new UserRepresentation());
        doThrow(new ClientErrorException(Response.Status.CONFLICT)).when(userResource).update(any());

        assertThatThrownBy(() -> keycloakUserService.updateProfile(keycloakId, "Ada", "taken@example.com"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("email already exists")
                .extracting("status").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void updateProfile_whenKeycloakFailsOtherwise_rethrows() {
        when(userResource.toRepresentation()).thenReturn(new UserRepresentation());
        doThrow(new InternalServerErrorException()).when(userResource).update(any());

        assertThatThrownBy(() -> keycloakUserService.updateProfile(keycloakId, "Ada", "new@example.com"))
                .isInstanceOf(InternalServerErrorException.class);
    }

    @Test
    void updatePassword_resetsNonTemporaryPassword() {
        keycloakUserService.updatePassword(keycloakId, "s3cret!");

        ArgumentCaptor<CredentialRepresentation> captor = ArgumentCaptor.forClass(CredentialRepresentation.class);
        verify(userResource).resetPassword(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(CredentialRepresentation.PASSWORD);
        assertThat(captor.getValue().getValue()).isEqualTo("s3cret!");
        assertThat(captor.getValue().isTemporary()).isFalse();
    }

    @Test
    void updatePassword_whenPolicyRejectsPassword_throwsBadRequest() {
        doThrow(new ClientErrorException(Response.Status.BAD_REQUEST)).when(userResource).resetPassword(any());

        assertThatThrownBy(() -> keycloakUserService.updatePassword(keycloakId, "123"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("password does not meet the requirements")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void updatePassword_whenKeycloakFailsOtherwise_rethrows() {
        doThrow(new InternalServerErrorException()).when(userResource).resetPassword(any());

        assertThatThrownBy(() -> keycloakUserService.updatePassword(keycloakId, "s3cret!"))
                .isInstanceOf(InternalServerErrorException.class);
    }
}