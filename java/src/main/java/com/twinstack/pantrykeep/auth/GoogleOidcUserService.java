package com.twinstack.pantrykeep.auth;

import com.twinstack.pantrykeep.domain.User;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class GoogleOidcUserService extends OidcUserService {
    private final AuthService auth;

    public GoogleOidcUserService(AuthService auth) {
        this.auth = auth;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidc = super.loadUser(userRequest);
        String email = oidc.getEmail();
        String subject = oidc.getSubject();
        String name = oidc.getFullName();
        try {
            User user = auth.loginOrLinkGoogle(subject, email, name);
            return new PantryPrincipal(user, oidc);
        } catch (AuthFailedException | AccountDisabledException ex) {
            throw new OAuth2AuthenticationException("google_unknown");
        }
    }
}
