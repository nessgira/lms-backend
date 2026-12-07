package be.winx.lms_backend.common;

import be.winx.lms_backend.user.service.KeycloakUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.when;

/**
 * Shared setup for all end-to-end tests: the whole application against an in-memory
 * database, with only the Keycloak signature check replaced by a mocked {@link JwtDecoder}.
 * <p>
 * Because every subclass has exactly the same configuration, Spring starts the application
 * context once and reuses it for all end-to-end tests. Do not add configuration
 * (e.g. {@code @MockitoBean}, {@code @TestPropertySource}, {@code @DirtiesContext}) to a subclass:
 * that creates a separate context and undoes the reuse.
 * <p>
 * The database is shared between tests, so never assume a table is empty: use random ids
 * and look data up by id.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "keycloak.roles-client-id=" + E2ETestBase.CLIENT_ID)
public abstract class E2ETestBase {

    protected static final String CLIENT_ID = "test-client";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected TransactionTemplate transactionTemplate;

    // Only one JwtDecoder exists at runtime (issuer-uri); IntelliJ does not evaluate @Conditional.
    @SuppressWarnings("SpringTestingOverridenBeanResolveInspection")
    @MockitoBean
    protected JwtDecoder jwtDecoder;

    @MockitoBean
    protected KeycloakUserService keycloakUserService;

    /**
     * Makes the mocked decoder accept a token for the given user with the given Keycloak role,
     * in the same shape Keycloak issues it, and returns the matching Authorization header value.
     */
    protected String bearerTokenFor(UUID keycloakId, String role) {
        String tokenValue = "token-" + keycloakId;
        Jwt jwt = Jwt.withTokenValue(tokenValue)
                .header("alg", "none")
                .subject(keycloakId.toString())
                .claim("resource_access", Map.of(CLIENT_ID, Map.of("roles", List.of(role))))
                .build();

        when(jwtDecoder.decode(tokenValue)).thenReturn(jwt);
        return "Bearer " + tokenValue;
    }
}
