package be.winx.lms_backend;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private static final String ROLE_PREFIX = "ROLE_";

    /**
     * Returns the identity of the authenticated caller, read from the validated JWT.
     * Useful to check the whole Keycloak flow: login -> token -> bearer header -> signature
     * validation -> role mapping.
     */
    @GetMapping
    public MeResponse me(JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();

        // Authorities were built in SecurityConfig from resource_access.<client>.roles
        // (prefixed with ROLE_). We strip the prefix to show the same names as Keycloak / Angular.
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith(ROLE_PREFIX) ? a.substring(ROLE_PREFIX.length()) : a)
                .sorted()
                .toList();

        return new MeResponse(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("given_name"),
                jwt.getClaimAsString("family_name"),
                roles
        );
    }
}