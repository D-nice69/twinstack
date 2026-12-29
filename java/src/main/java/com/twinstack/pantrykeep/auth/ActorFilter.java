package com.twinstack.pantrykeep.auth;

import com.twinstack.pantrykeep.domain.ActorContext;
import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserStatus;
import com.twinstack.pantrykeep.domain.TenantGroups;
import com.twinstack.pantrykeep.domain.UserStore;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class ActorFilter extends OncePerRequestFilter {
    private final UserStore users;

    public ActorFilter(UserStore users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof PantryPrincipal principal) {
                User fresh = users.findById(principal.user().getId()).orElse(null);
                if (fresh == null || fresh.getStatus() != UserStatus.ACTIVE) {
                    SecurityContextHolder.clearContext();
                } else {
                    PantryPrincipal updated = new PantryPrincipal(fresh);
                    SecurityContextHolder.getContext().setAuthentication(
                            UsernamePasswordAuthenticationToken.authenticated(
                                    updated, authentication.getCredentials(), updated.getAuthorities()));
                    ActorContext.set(
                            fresh.getEmail(),
                            fresh.getRole().catalog(),
                            TenantGroups.effectiveGroupId(fresh));
                }
            }
            chain.doFilter(request, response);
        } finally {
            ActorContext.clear();
        }
    }
}
