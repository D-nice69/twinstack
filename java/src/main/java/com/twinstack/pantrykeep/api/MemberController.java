package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.auth.AuthService;
import com.twinstack.pantrykeep.auth.PantryPrincipal;
import com.twinstack.pantrykeep.domain.PantryGroup;
import com.twinstack.pantrykeep.domain.TenantGroups;
import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserRole;
import com.twinstack.pantrykeep.domain.UserStatus;
import com.twinstack.pantrykeep.domain.UserStore;
import com.twinstack.pantrykeep.i18n.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {
    private static final Logger LOG = LoggerFactory.getLogger(MemberController.class);

    private final UserStore users;
    private final AuthService auth;

    public MemberController(UserStore users, AuthService auth) {
        this.users = users;
        this.auth = auth;
    }

    @GetMapping
    public PageResponse<MemberResponse> list(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        User actor = currentUser();
        List<MemberResponse> rows = users.all().stream()
                .filter(user -> actor.getRole().canSeeMember(user.getRole()))
                .filter(user -> TenantGroups.sameGroup(actor, user))
                .filter(user -> NameLike.matches(user.getDisplayName(), name))
                .map(user -> MemberResponse.from(user, users))
                .toList();
        return ListPages.slice(rows, page, size);
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@RequestBody CreateMemberRequest body) {
        User actor = currentUser();
        UserRole fallback = actor.getRole() == UserRole.SHOP_ADMIN
                ? UserRole.SHOP_MEMBER
                : UserRole.HOUSEHOLD_MEMBER;
        UserRole role = body.role() == null || body.role().isBlank()
                ? fallback
                : parseRole(body.role());
        User created = auth.createMember(
                body.displayName(),
                body.email(),
                body.password(),
                role,
                actor.getEmail());
        LOG.info("Thêm thành viên email={} role={}", created.getEmail(), created.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(MemberResponse.from(created, users));
    }

    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable("id") String id, @RequestBody UpdateMemberRequest body) {
        requireManageable(id);
        User updated = auth.updateMember(id, body.displayName(), body.email(), body.password());
        return MemberResponse.from(updated, users);
    }

    @PutMapping("/{id}/role")
    public MemberResponse assignRole(@PathVariable("id") String id, @RequestBody RoleRequest body) {
        User actor = currentUser();
        UserRole role = parseRole(body.role());
        User target = requireManageable(id);
        if (!actor.getRole().canAssign(role) || !actor.getRole().canSeeMember(target.getRole())) {
            throw new IllegalArgumentException(Messages.get(
                    actor.getRole().isShop() ? "error.user.role.createShop" : "error.user.role.create"));
        }
        User updated = users.assignRole(id, role, actor.getEmail());
        LOG.info("Gán vai email={} role={}", updated.getEmail(), updated.getRole());
        return MemberResponse.from(updated, users);
    }

    @PatchMapping("/{id}/status")
    public MemberResponse setStatus(@PathVariable("id") String id, @RequestBody StatusRequest body) {
        UserStatus status = parseStatus(body.status());
        User actor = currentUser();
        requireManageable(id);
        User updated = users.setStatus(id, status, actor.getId());
        return MemberResponse.from(updated, users);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") String id) {
        User actor = currentUser();
        User target = requireManageable(id);
        users.deleteMember(target.getId(), actor.getId());
        LOG.info("Xóa thành viên email={}", target.getEmail());
    }

    private User requireManageable(String id) {
        User actor = currentUser();
        User target = users.requireById(id);
        if (!actor.getRole().canSeeMember(target.getRole()) || !TenantGroups.sameGroup(actor, target)) {
            throw new IllegalArgumentException(Messages.get("error.user.notFound"));
        }
        return target;
    }

    private static UserRole parseRole(String raw) {
        try {
            return UserRole.valueOf(raw);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", Messages.get("field.role")));
        }
    }

    private static UserStatus parseStatus(String raw) {
        try {
            return UserStatus.valueOf(raw);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", Messages.get("field.status")));
        }
    }

    private static String currentEmail() {
        return currentUser().getEmail();
    }

    private static User currentUser() {
        return ((PantryPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).user();
    }

    public record CreateMemberRequest(String displayName, String email, String password, String role) {
    }

    public record UpdateMemberRequest(String displayName, String email, String password) {
    }

    public record RoleRequest(String role) {
    }

    public record StatusRequest(String status) {
    }

    public record MemberResponse(
            String id,
            String email,
            String displayName,
            String role,
            String status,
            Instant roleAssignedAt,
            String roleAssignedBy,
            boolean roleLocked,
            String groupId,
            String groupName,
            String ownerName) {
        static MemberResponse from(User user, UserStore users) {
            String groupId = TenantGroups.effectiveGroupId(user);
            PantryGroup group = groupId == null ? null : users.findGroup(groupId).orElse(null);
            String ownerName = null;
            if (group != null) {
                ownerName = users.findById(group.getOwnerUserId()).map(User::getDisplayName).orElse(null);
            }
            return new MemberResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getDisplayName(),
                    user.getRole().name(),
                    user.getStatus().name(),
                    user.getRoleAssignedAt(),
                    user.getRoleAssignedBy(),
                    user.roleLocked(),
                    groupId,
                    group == null ? null : group.getName(),
                    ownerName);
        }
    }
}
