package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.auth.AccountDisabledException;
import com.twinstack.pantrykeep.auth.AuthFailedException;
import com.twinstack.pantrykeep.auth.AuthService;
import com.twinstack.pantrykeep.auth.PantryPrincipal;
import com.twinstack.pantrykeep.domain.PantryGroup;
import com.twinstack.pantrykeep.domain.TenantGroups;
import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserStore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth;
    private final UserStore users;
    private final boolean googleConfigured;

    public AuthController(
            AuthService auth,
            UserStore users,
            @Value("${pantrykeep.google.client-id:}") String googleClientId) {
        this.auth = auth;
        this.users = users;
        this.googleConfigured = googleClientId != null && !googleClientId.isBlank();
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of(
                "token", token.getToken(),
                "headerName", token.getHeaderName());
    }

    @GetMapping("/google-status")
    public Map<String, Boolean> googleStatus() {
        return Map.of("configured", googleConfigured);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest body,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            User user = auth.login(body.email(), body.password());
            establishSession(user, request, response);
            return ResponseEntity.ok(meOf(user));
        } catch (AuthFailedException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiError.of("AUTH_FAILED", ex.getMessage()));
        } catch (AccountDisabledException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiError.of("ACCOUNT_DISABLED", ex.getMessage()));
        }
    }

    @GetMapping("/me")
    public MeResponse me() {
        PantryPrincipal principal = (PantryPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return meOf(principal.user());
    }

    @PutMapping("/password")
    public MeResponse changePassword(@RequestBody PasswordChangeRequest body) {
        PantryPrincipal principal = (PantryPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User updated = auth.changeOwnPassword(principal.user(), body.currentPassword(), body.newPassword());
        return meOf(updated);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    private MeResponse meOf(User user) {
        String groupId = TenantGroups.effectiveGroupId(user);
        PantryGroup group = groupId == null ? null : users.findGroup(groupId).orElse(null);
        String ownerName = null;
        if (group != null) {
            ownerName = users.findById(group.getOwnerUserId()).map(User::getDisplayName).orElse(null);
        }
        return MeResponse.from(user, group, ownerName);
    }

    private static void establishSession(User user, HttpServletRequest request, HttpServletResponse response) {
        PantryPrincipal principal = new PantryPrincipal(user);
        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);
    }

    public record LoginRequest(String email, String password) {
    }

    public record PasswordChangeRequest(String currentPassword, String newPassword) {
    }

    public record MeResponse(
            String id,
            String email,
            String displayName,
            String role,
            String status,
            String groupId,
            String groupName,
            String ownerName) {
        static MeResponse from(User user, PantryGroup group, String ownerName) {
            return new MeResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getDisplayName(),
                    user.getRole().name(),
                    user.getStatus().name(),
                    group == null ? null : group.getId(),
                    group == null ? null : group.getName(),
                    ownerName);
        }
    }
}
