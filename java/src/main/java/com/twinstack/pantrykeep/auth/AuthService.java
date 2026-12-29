package com.twinstack.pantrykeep.auth;

import com.twinstack.pantrykeep.domain.Catalog;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.PantryGroup;
import com.twinstack.pantrykeep.domain.TenantGroups;
import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserRole;
import com.twinstack.pantrykeep.domain.UserStore;
import com.twinstack.pantrykeep.i18n.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final Logger LOG = LoggerFactory.getLogger(AuthService.class);

    private final UserStore users;
    private final ItemStore items;
    private final PasswordEncoder passwords;

    public AuthService(UserStore users, ItemStore items, PasswordEncoder passwords) {
        this.users = users;
        this.items = items;
        this.passwords = passwords;
    }

    public User login(String email, String password) {
        User.requirePassword(password);
        String normalized;
        try {
            normalized = User.normalizeEmail(email);
        } catch (IllegalArgumentException ex) {
            LOG.warn("Đăng nhập sai");
            throw new AuthFailedException();
        }
        User user = users.findByEmail(normalized).orElse(null);
        if (user == null || !user.passwordLoginAllowed() || !passwords.matches(password, user.getPasswordHash())) {
            LOG.warn("Đăng nhập sai");
            throw new AuthFailedException();
        }
        if (!user.getStatus().name().equals("ACTIVE")) {
            throw new AccountDisabledException();
        }
        LOG.info("Đăng nhập thành công email={}", user.getEmail());
        return user;
    }

    public User createMember(String displayName, String email, String password, UserRole role, String assignedBy) {
        User.requirePassword(password);
        String normalized = User.normalizeEmail(email);
        if (User.isReservedEmail(normalized)) {
            throw new IllegalArgumentException(Messages.get("error.user.email.reserved"));
        }
        User actor = users.findByEmail(assignedBy).orElse(null);
        if (actor == null || !actor.getRole().canCreate(role)) {
            throw new IllegalArgumentException(Messages.get(
                    actor != null && actor.getRole().isShop()
                            ? "error.user.role.createShop"
                            : "error.user.role.create"));
        }
        String groupId = TenantGroups.effectiveGroupId(actor);
        if (groupId == null) {
            throw new IllegalArgumentException(Messages.get("error.group.notFound"));
        }
        User user = User.createdByOwner(
                displayName, normalized, passwords.encode(password), role, assignedBy, groupId);
        users.insert(user);
        LOG.info("Chủ hộ thêm thành viên email={} role={}", user.getEmail(), user.getRole());
        return user;
    }

    public PantryGroup createOwnedGroup(
            Catalog kind,
            String groupName,
            String ownerName,
            String email,
            String password,
            String assignedBy) {
        User.requirePassword(password);
        PantryGroup group = users.createOwnedGroup(
                kind, groupName, ownerName, email, passwords.encode(password), assignedBy);
        items.ensureDefaultLookups(group.getId());
        LOG.info("Super admin tạo nhóm kind={} name={} owner={}", kind, group.getName(), email);
        return group;
    }

    public User updateMember(String userId, String displayName, String email, String password) {
        User updated = users.updateProfile(userId, displayName, email);
        if (password != null && !password.isBlank()) {
            User.requirePassword(password);
            updated = users.updatePassword(userId, passwords.encode(password));
        }
        LOG.info("Cập nhật thành viên email={}", updated.getEmail());
        return updated;
    }

    public User changeOwnPassword(User actor, String currentPassword, String newPassword) {
        User fresh = users.requireById(actor.getId());
        if (!fresh.passwordLoginAllowed()
                || currentPassword == null
                || !passwords.matches(currentPassword, fresh.getPasswordHash())) {
            throw new IllegalArgumentException(Messages.get("error.user.password.current"));
        }
        User.requirePassword(newPassword);
        User updated = users.updatePassword(fresh.getId(), passwords.encode(newPassword));
        LOG.info("Đổi mật khẩu email={}", updated.getEmail());
        return updated;
    }

    public User loginOrLinkGoogle(String subject, String email, String displayName) {
        String normalized = User.normalizeEmail(email);
        User bySubject = users.findByGoogleSubject(subject).orElse(null);
        if (bySubject != null) {
            return requireActive(bySubject);
        }
        User byEmail = users.findByEmail(normalized).orElse(null);
        if (byEmail != null) {
            User linked = byEmail.getGoogleSubject() == null ? users.linkGoogle(byEmail, subject) : byEmail;
            return requireActive(linked);
        }
        LOG.warn("Google chưa có tài khoản email={}", normalized);
        throw new AuthFailedException();
    }

    private static User requireActive(User user) {
        if (!user.getStatus().name().equals("ACTIVE")) {
            throw new AccountDisabledException();
        }
        return user;
    }
}
