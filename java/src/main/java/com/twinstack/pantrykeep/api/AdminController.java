package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.auth.AuthService;
import com.twinstack.pantrykeep.auth.PantryPrincipal;
import com.twinstack.pantrykeep.domain.Catalog;
import com.twinstack.pantrykeep.domain.PantryGroup;
import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserStatus;
import com.twinstack.pantrykeep.domain.UserStore;
import com.twinstack.pantrykeep.i18n.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private static final Logger LOG = LoggerFactory.getLogger(AdminController.class);

    private final UserStore users;
    private final AuthService auth;

    public AdminController(UserStore users, AuthService auth) {
        this.users = users;
        this.auth = auth;
    }

    @GetMapping("/groups")
    public PageResponse<GroupResponse> listGroups(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        List<GroupResponse> rows = new ArrayList<>();
        for (PantryGroup group : users.allGroups()) {
            if (NameLike.matches(group.getName(), name)) {
                rows.add(GroupResponse.from(group, users));
            }
        }
        return ListPages.slice(rows, page, size);
    }

    @PostMapping("/groups")
    public ResponseEntity<GroupResponse> createGroup(@RequestBody CreateGroupRequest body) {
        Catalog kind = parseKind(body.kind());
        User actor = currentUser();
        PantryGroup group = auth.createOwnedGroup(
                kind,
                body.groupName(),
                body.ownerName(),
                body.email(),
                body.password(),
                actor.getEmail());
        LOG.info("Tạo nhóm {} cho {}", group.getName(), body.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(GroupResponse.from(group, users));
    }

    @PatchMapping("/groups/{id}/owner-status")
    public GroupResponse setOwnerStatus(@PathVariable("id") String id, @RequestBody StatusRequest body) {
        PantryGroup group = users.requireGroup(id);
        UserStatus status = parseStatus(body.status());
        users.setStatus(group.getOwnerUserId(), status, currentUser().getId());
        return GroupResponse.from(group, users);
    }

    private static Catalog parseKind(String raw) {
        try {
            return Catalog.valueOf(raw);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", Messages.get("field.groupKind")));
        }
    }

    private static UserStatus parseStatus(String raw) {
        try {
            return UserStatus.valueOf(raw);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", Messages.get("field.status")));
        }
    }

    private static User currentUser() {
        return ((PantryPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).user();
    }

    public record CreateGroupRequest(
            String kind, String groupName, String ownerName, String email, String password) {
    }

    public record StatusRequest(String status) {
    }

    public record GroupResponse(
            String id,
            String kind,
            String name,
            String ownerUserId,
            String ownerEmail,
            String ownerName,
            String ownerStatus,
            int memberCount) {
        static GroupResponse from(PantryGroup group, UserStore users) {
            User owner = users.findById(group.getOwnerUserId()).orElse(null);
            int members = (int) users.all().stream()
                    .filter(user -> group.getId().equals(user.getGroupId()))
                    .count();
            return new GroupResponse(
                    group.getId(),
                    group.getKind().name(),
                    group.getName(),
                    group.getOwnerUserId(),
                    owner == null ? null : owner.getEmail(),
                    owner == null ? null : owner.getDisplayName(),
                    owner == null ? null : owner.getStatus().name(),
                    members);
        }
    }
}
