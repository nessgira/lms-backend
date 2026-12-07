package be.winx.lms_backend.user.service;

import jakarta.ws.rs.NotAuthorizedException;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Checks a user's password by logging in as that user with the password grant.
 * Needs "Direct access grants" enabled on the backend client in Keycloak.
 */
@Component
public class KeycloakPasswordVerifier {

    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeycloakPasswordVerifier(@Value("${keycloak.server-url}") String serverUrl,
                                    @Value("${keycloak.realm}") String realm,
                                    @Value("${keycloak.admin-client.client-id}") String clientId,
                                    @Value("${keycloak.admin-client.client-secret}") String clientSecret) {
        this.serverUrl = serverUrl;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public boolean matches(String username, String password) {
        try (Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .grantType(OAuth2Constants.PASSWORD)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .username(username)
                .password(password)
                .build()) {
            keycloak.tokenManager().grantToken();
            // Do not leave the session this check created open.
            keycloak.tokenManager().logout();
            return true;
        } catch (NotAuthorizedException e) {
            return false;
        }
    }
}
