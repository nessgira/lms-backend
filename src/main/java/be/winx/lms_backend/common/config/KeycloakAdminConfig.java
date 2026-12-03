package be.winx.lms_backend.common.config;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakAdminConfig {

    @Bean(destroyMethod = "close")
    Keycloak keycloakAdmin(@Value("${keycloak.server-url}") String serverUrl,
                           @Value("${keycloak.realm}") String realm,
                           @Value("${keycloak.admin-client.client-id}") String clientId,
                           @Value("${keycloak.admin-client.client-secret}") String clientSecret) {
        // The client only fetches a token on its first call, so check the secret at startup.
        if (clientSecret.isBlank()) {
            throw new IllegalStateException("keycloak.admin-client.client-secret is empty: set KEYCLOAK_BACKEND_SECRET");
        }
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .build();
    }

    @Bean
    RealmResource lmsRealm(Keycloak keycloakAdmin, @Value("${keycloak.realm}") String realm) {
        return keycloakAdmin.realm(realm);
    }
}