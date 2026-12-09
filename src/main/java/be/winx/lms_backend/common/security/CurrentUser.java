package be.winx.lms_backend.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * The caller of the current request, read from the Keycloak access token.
 * <p>
 * Controllers that implement a generated API interface can't take an
 * {@code @AuthenticationPrincipal Jwt} parameter, because the interface defines the
 * signature. They inject this bean instead.
 */
@Component
public class CurrentUser {

    /**
     * @return the caller's Keycloak id (the token's {@code sub} claim)
     * @throws IllegalStateException when the request has no JWT, which security config prevents
     */
    public UUID keycloakId() {
        return UUID.fromString(jwt().getSubject());
    }

    public Jwt jwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No JWT in the security context.");
        }
        return jwt;
    }
}
