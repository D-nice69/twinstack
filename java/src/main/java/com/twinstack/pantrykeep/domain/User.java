package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class User {
    public static final String SEED_EMAIL = "admin@local";
    public static final String SEED_SHOP_EMAIL = "shop.admin@local";
    public static final String SEED_SUPER_EMAIL = "super@local";
    public static final int EMAIL_MAX = 254;
    public static final int NAME_MAX = 80;
    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 72;

    private final String id;
    private final String email;
    private final String displayName;
    private final String passwordHash;
    private final String googleSubject;
    private final UserRole role;
    private final UserStatus status;
    private final Instant createdAt;
    private final Instant roleAssignedAt;
    private final String roleAssignedBy;
    private final String groupId;

    public static User register(String displayName, String email, String passwordHash) {
        return new User(
                UUID.randomUUID().toString(),
                email,
                displayName,
                passwordHash,
                null,
                UserRole.PENDING,
                UserStatus.ACTIVE,
                Instant.now(),
                null,
                null,
                null);
    }

    public static User googleNew(String displayName, String email, String googleSubject) {
        return new User(
                UUID.randomUUID().toString(),
                email,
                displayName,
                null,
                googleSubject,
                UserRole.PENDING,
                UserStatus.ACTIVE,
                Instant.now(),
                null,
                null,
                null);
    }

    public static User createdByOwner(
            String displayName,
            String email,
            String passwordHash,
            UserRole role,
            String assignedBy) {
        return createdByOwner(displayName, email, passwordHash, role, assignedBy, null);
    }

    public static User createdByOwner(
            String displayName,
            String email,
            String passwordHash,
            UserRole role,
            String assignedBy,
            String groupId) {
        if (role != UserRole.HOUSEHOLD_MEMBER && role != UserRole.SHOP_MEMBER) {
            throw new IllegalArgumentException(Messages.get(
                    role != null && role.isShop() ? "error.user.role.createShop" : "error.user.role.create"));
        }
        Instant now = Instant.now();
        return new User(
                UUID.randomUUID().toString(),
                email,
                displayName,
                passwordHash,
                null,
                role,
                UserStatus.ACTIVE,
                now,
                now,
                assignedBy,
                groupId);
    }

    public static User createdGroupOwner(
            String displayName,
            String email,
            String passwordHash,
            UserRole role,
            String assignedBy,
            String groupId) {
        if (role != UserRole.HOUSEHOLD_OWNER && role != UserRole.SHOP_ADMIN) {
            throw new IllegalArgumentException(Messages.get("error.user.role.createOwner"));
        }
        Instant now = Instant.now();
        return new User(
                UUID.randomUUID().toString(),
                email,
                displayName,
                passwordHash,
                null,
                role,
                UserStatus.ACTIVE,
                now,
                now,
                assignedBy,
                groupId);
    }

    public boolean roleLocked() {
        return SEED_EMAIL.equals(email) || SEED_SHOP_EMAIL.equals(email) || SEED_SUPER_EMAIL.equals(email);
    }

    public boolean emailReserved() {
        return SEED_EMAIL.equals(email) || SEED_SHOP_EMAIL.equals(email) || SEED_SUPER_EMAIL.equals(email);
    }

    public static boolean isReservedEmail(String email) {
        return SEED_EMAIL.equals(email) || SEED_SHOP_EMAIL.equals(email) || SEED_SUPER_EMAIL.equals(email);
    }

    public static User seedOwner(String passwordHash) {
        Instant now = Instant.now();
        return new User(
                UUID.randomUUID().toString(),
                SEED_EMAIL,
                Messages.get("user.seed.displayName"),
                passwordHash,
                null,
                UserRole.HOUSEHOLD_OWNER,
                UserStatus.ACTIVE,
                now,
                now,
                "seed",
                null);
    }

    public static User seedShopAdmin(String passwordHash) {
        Instant now = Instant.now();
        return new User(
                UUID.randomUUID().toString(),
                SEED_SHOP_EMAIL,
                Messages.get("user.seed.shopDisplayName"),
                passwordHash,
                null,
                UserRole.SHOP_ADMIN,
                UserStatus.ACTIVE,
                now,
                now,
                "seed",
                null);
    }

    public static User seedSuperAdmin(String passwordHash) {
        Instant now = Instant.now();
        return new User(
                UUID.randomUUID().toString(),
                SEED_SUPER_EMAIL,
                Messages.get("user.seed.superDisplayName"),
                passwordHash,
                null,
                UserRole.SUPER_ADMIN,
                UserStatus.ACTIVE,
                now,
                now,
                "seed",
                null);
    }

    public static User restore(
            String id,
            String email,
            String displayName,
            String passwordHash,
            String googleSubject,
            UserRole role,
            UserStatus status,
            Instant createdAt,
            Instant roleAssignedAt,
            String roleAssignedBy) {
        return restore(
                id, email, displayName, passwordHash, googleSubject, role, status,
                createdAt, roleAssignedAt, roleAssignedBy, null);
    }

    public static User restore(
            String id,
            String email,
            String displayName,
            String passwordHash,
            String googleSubject,
            UserRole role,
            UserStatus status,
            Instant createdAt,
            Instant roleAssignedAt,
            String roleAssignedBy,
            String groupId) {
        return new User(
                id, email, displayName, passwordHash, googleSubject, role, status,
                createdAt, roleAssignedAt, roleAssignedBy, groupId);
    }

    private User(
            String id,
            String email,
            String displayName,
            String passwordHash,
            String googleSubject,
            UserRole role,
            UserStatus status,
            Instant createdAt,
            Instant roleAssignedAt,
            String roleAssignedBy,
            String groupId) {
        this.id = Objects.requireNonNull(id, "id");
        this.email = normalizeEmail(email);
        this.displayName = normalizeName(displayName);
        this.passwordHash = blankToNull(passwordHash);
        this.googleSubject = blankToNull(googleSubject);
        this.role = Objects.requireNonNull(role, "role");
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.roleAssignedAt = roleAssignedAt;
        this.roleAssignedBy = blankToNull(roleAssignedBy);
        this.groupId = blankToNull(groupId);
        if (this.passwordHash == null && this.googleSubject == null) {
            throw new IllegalArgumentException(Messages.get("error.user.loginMethod"));
        }
    }

    public User withRole(UserRole newRole, String assignedBy) {
        return restore(
                id, email, displayName, passwordHash, googleSubject, newRole, status,
                createdAt, Instant.now(), assignedBy, groupId);
    }

    public User withStatus(UserStatus newStatus) {
        return restore(
                id, email, displayName, passwordHash, googleSubject, role, newStatus,
                createdAt, roleAssignedAt, roleAssignedBy, groupId);
    }

    public User withProfile(String displayName, String email) {
        return restore(
                id, email, displayName, passwordHash, googleSubject, role, status,
                createdAt, roleAssignedAt, roleAssignedBy, groupId);
    }

    public User withPasswordHash(String newPasswordHash) {
        return restore(
                id, email, displayName, newPasswordHash, googleSubject, role, status,
                createdAt, roleAssignedAt, roleAssignedBy, groupId);
    }

    public User withGoogleSubject(String subject) {
        return restore(
                id, email, displayName, passwordHash, subject, role, status,
                createdAt, roleAssignedAt, roleAssignedBy, groupId);
    }

    public User withGroupId(String nextGroupId) {
        return restore(
                id, email, displayName, passwordHash, googleSubject, role, status,
                createdAt, roleAssignedAt, roleAssignedBy, nextGroupId);
    }

    public boolean passwordLoginAllowed() {
        return passwordHash != null;
    }

    public static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.user.email.blank"));
        }
        String trimmed = email.trim().toLowerCase(Locale.ROOT);
        if (trimmed.length() < 3 || trimmed.length() > EMAIL_MAX || !trimmed.contains("@") || trimmed.contains(" ")) {
            throw new IllegalArgumentException(Messages.get("error.user.email.invalid"));
        }
        return trimmed;
    }

    public static void requirePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.user.password.blank"));
        }
        if (password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX) {
            throw new IllegalArgumentException(Messages.get("error.user.password.length"));
        }
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.user.name.blank"));
        }
        String trimmed = name.trim();
        if (trimmed.length() > NAME_MAX) {
            throw new IllegalArgumentException(Messages.get("error.user.name.tooLong"));
        }
        return trimmed;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getGoogleSubject() {
        return googleSubject;
    }

    public UserRole getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getRoleAssignedAt() {
        return roleAssignedAt;
    }

    public String getRoleAssignedBy() {
        return roleAssignedBy;
    }

    public String getGroupId() {
        return groupId;
    }
}
