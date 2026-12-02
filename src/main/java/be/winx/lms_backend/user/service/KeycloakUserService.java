package be.winx.lms_backend.user.service;

import be.winx.lms_backend.common.exception.BusinessException;
import jakarta.ws.rs.WebApplicationException;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KeycloakUserService {

    private static final Logger log = LoggerFactory.getLogger(KeycloakUserService.class);

    // Same name as the "display_name" claim in the access token.
    static final String DISPLAY_NAME_ATTRIBUTE = "display_name";
    private final RealmResource realm;

    public KeycloakUserService(RealmResource realm) {
        this.realm = realm;
    }

    public void updateProfile(UUID keycloakId, String displayName, String email) {
        UserResource userResource = userResource(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        user.singleAttribute(DISPLAY_NAME_ATTRIBUTE, displayName);
        user.setEmail(email);
        user.setUsername(email);

        try {
            userResource.update(user);
            log.info("Profile updated in Keycloak for keycloakId={}", keycloakId);
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == HttpStatus.CONFLICT.value()) {
                throw new BusinessException("email", "email already exists", HttpStatus.CONFLICT);
            }
            throw e;
        }
    }

    public void updatePassword(UUID keycloakId, String newPassword) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(newPassword);
        credential.setTemporary(false);
        
        try {
            userResource(keycloakId).resetPassword(credential);
            log.info("Password reset in Keycloak for keycloakId={}", keycloakId);
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == HttpStatus.BAD_REQUEST.value()) {
                throw new BusinessException("password", "password does not meet the requirements", HttpStatus.BAD_REQUEST);
            }
            throw e;
        }
    }

    private UserResource userResource(UUID keycloakId) {
        return realm.users().get(keycloakId.toString());
    }
}