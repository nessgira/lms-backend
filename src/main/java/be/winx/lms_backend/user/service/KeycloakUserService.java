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
    private final KeycloakPasswordVerifier passwordVerifier;

    public KeycloakUserService(RealmResource realm, KeycloakPasswordVerifier passwordVerifier) {
        this.realm = realm;
        this.passwordVerifier = passwordVerifier;
    }

    /**
     * The profile fields as they were before {@link #updateProfile}, so a later failure can put them back.
     */
    public record ProfileSnapshot(String displayName, String email, Boolean emailVerified) {
    }

    /**
     * Updates the display name and email. The username is left alone: when the realm uses the email
     * as username, Keycloak keeps it in sync itself. A new email is no longer verified.
     */
    public ProfileSnapshot updateProfile(UUID keycloakId, String displayName, String email) {
        UserResource userResource = userResource(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        ProfileSnapshot previous = new ProfileSnapshot(
                user.firstAttribute(DISPLAY_NAME_ATTRIBUTE), user.getEmail(), user.isEmailVerified());

        user.singleAttribute(DISPLAY_NAME_ATTRIBUTE, displayName);
        if (!email.equalsIgnoreCase(user.getEmail())) {
            user.setEmail(email);
            user.setEmailVerified(false);
        }

        update(userResource, user);
        log.info("Profile updated in Keycloak for keycloakId={}", keycloakId);
        return previous;
    }

    /**
     * Puts back the profile fields saved by {@link #updateProfile}.
     */
    public void restoreProfile(UUID keycloakId, ProfileSnapshot previous) {
        UserResource userResource = userResource(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        if (previous.displayName() == null) {
            user.getAttributes().remove(DISPLAY_NAME_ATTRIBUTE);
        } else {
            user.singleAttribute(DISPLAY_NAME_ATTRIBUTE, previous.displayName());
        }
        user.setEmail(previous.email());
        user.setEmailVerified(previous.emailVerified());

        userResource.update(user);
        log.info("Profile restored in Keycloak for keycloakId={}", keycloakId);
    }

    /**
     * Throws when the given password is not the user's current password.
     */
    public void verifyCurrentPassword(UUID keycloakId, String currentPassword) {
        String username = userResource(keycloakId).toRepresentation().getUsername();
        if (!passwordVerifier.matches(username, currentPassword)) {
            throw new BusinessException("currentPassword", "current password is incorrect", HttpStatus.BAD_REQUEST);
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

    private void update(UserResource userResource, UserRepresentation user) {
        try {
            userResource.update(user);
        } catch (WebApplicationException e) {
            int status = e.getResponse().getStatus();
            if (status == HttpStatus.CONFLICT.value()) {
                throw new BusinessException("email", "email already exists", HttpStatus.CONFLICT);
            }
            if (status == HttpStatus.BAD_REQUEST.value()) {
                log.warn("Keycloak rejected the profile update: {}", e.getMessage());
                throw new BusinessException("profile could not be updated", HttpStatus.BAD_REQUEST);
            }
            throw e;
        }
    }

    private UserResource userResource(UUID keycloakId) {
        return realm.users().get(keycloakId.toString());
    }
}
