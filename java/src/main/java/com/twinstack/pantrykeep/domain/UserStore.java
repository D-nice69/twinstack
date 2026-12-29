package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;
import com.twinstack.pantrykeep.persistence.UserDatabase;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class UserStore implements AutoCloseable {
    private final UserDatabase database;

    private UserStore(UserDatabase database) {
        this.database = database;
    }

    public static UserStore open(Path dbFile) {
        return new UserStore(UserDatabase.open(dbFile));
    }

    public synchronized Optional<User> findByEmail(String email) {
        return database.findByEmail(User.normalizeEmail(email));
    }

    public synchronized Optional<User> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return database.findById(id);
    }

    public synchronized User requireById(String id) {
        return findById(id)
                .orElseThrow(() -> new IllegalArgumentException(Messages.get("error.user.notFound")));
    }

    public synchronized Optional<User> findByGoogleSubject(String subject) {
        if (subject == null || subject.isBlank()) {
            return Optional.empty();
        }
        return database.findByGoogleSubject(subject);
    }

    public synchronized List<User> all() {
        return database.findAll();
    }

    public synchronized void insert(User user) {
        if (database.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException(Messages.get("error.user.email.duplicate"));
        }
        database.insert(user);
    }

    public synchronized void seedOwnerIfMissing(String passwordHash) {
        if (database.findByEmail(User.SEED_EMAIL).isEmpty()) {
            database.insert(User.seedOwner(passwordHash));
        }
    }

    public synchronized void seedShopAdminIfMissing(String passwordHash) {
        if (database.findByEmail(User.SEED_SHOP_EMAIL).isEmpty()) {
            database.insert(User.seedShopAdmin(passwordHash));
        }
    }

    public synchronized void seedSuperAdminIfMissing(String passwordHash) {
        if (database.findByEmail(User.SEED_SUPER_EMAIL).isEmpty()) {
            database.insert(User.seedSuperAdmin(passwordHash));
        }
    }

    public synchronized Optional<PantryGroup> findGroup(String id) {
        return database.findGroupById(id);
    }

    public synchronized PantryGroup requireGroup(String id) {
        return findGroup(id)
                .orElseThrow(() -> new IllegalArgumentException(Messages.get("error.group.notFound")));
    }

    public synchronized List<PantryGroup> allGroups() {
        return database.findAllGroups();
    }

    public synchronized PantryGroup ensureSeedGroups() {
        User householdOwner = findByEmail(User.SEED_EMAIL).orElse(null);
        User shopAdmin = findByEmail(User.SEED_SHOP_EMAIL).orElse(null);
        PantryGroup household = householdOwner == null ? null : ensureGroup(
                householdOwner, Catalog.HOUSEHOLD, Messages.get("group.seed.household"));
        PantryGroup shop = shopAdmin == null ? null : ensureGroup(
                shopAdmin, Catalog.SHOP, Messages.get("group.seed.shop"));
        backfillUsers(household, shop);
        ActorContext.rememberSeedGroups(
                household == null ? null : household.getId(),
                shop == null ? null : shop.getId());
        return household;
    }

    public synchronized PantryGroup createOwnedGroup(
            Catalog kind,
            String groupName,
            String ownerName,
            String email,
            String passwordHash,
            String assignedBy) {
        String normalized = User.normalizeEmail(email);
        if (User.isReservedEmail(normalized)) {
            throw new IllegalArgumentException(Messages.get("error.user.email.reserved"));
        }
        if (database.findByEmail(normalized).isPresent()) {
            throw new IllegalArgumentException(Messages.get("error.user.email.duplicate"));
        }
        UserRole role = kind == Catalog.SHOP ? UserRole.SHOP_ADMIN : UserRole.HOUSEHOLD_OWNER;
        User draft = User.createdGroupOwner(ownerName, normalized, passwordHash, role, assignedBy, null);
        PantryGroup group = PantryGroup.create(kind, groupName, draft.getId());
        database.insert(draft.withGroupId(group.getId()));
        database.insertGroup(group);
        return group;
    }

    public synchronized User assignRole(String userId, UserRole role, String assignedBy) {
        User user = requireById(userId);
        if (user.roleLocked() && role != user.getRole()) {
            throw new IllegalArgumentException(Messages.get("error.user.admin.roleLocked"));
        }
        if (user.getRole() == UserRole.HOUSEHOLD_OWNER && role != UserRole.HOUSEHOLD_OWNER) {
            throw new IllegalArgumentException(Messages.get("error.user.lastOwner"));
        }
        if (user.getRole() == UserRole.SHOP_ADMIN && role != UserRole.SHOP_ADMIN) {
            throw new IllegalArgumentException(Messages.get("error.user.lastShopAdmin"));
        }
        if (role != user.getRole()
                && (role == UserRole.HOUSEHOLD_OWNER
                || role == UserRole.SHOP_ADMIN
                || role == UserRole.SUPER_ADMIN)) {
            throw new IllegalArgumentException(Messages.get(
                    user.getRole().isShop() ? "error.user.role.createShop" : "error.user.role.create"));
        }
        User updated = user.withRole(role, assignedBy);
        database.update(updated);
        return updated;
    }

    public synchronized void deleteMember(String userId, String actorId) {
        User user = requireById(userId);
        if (userId.equals(actorId)) {
            throw new IllegalArgumentException(Messages.get("error.user.deleteSelf"));
        }
        if (user.roleLocked()
                || user.getRole() == UserRole.HOUSEHOLD_OWNER
                || user.getRole() == UserRole.SHOP_ADMIN
                || user.getRole() == UserRole.SUPER_ADMIN) {
            throw new IllegalArgumentException(Messages.get("error.user.deleteOwner"));
        }
        database.delete(userId);
    }

    public synchronized User setStatus(String userId, UserStatus status, String actorId) {
        User user = requireById(userId);
        if (status == UserStatus.DISABLED && userId.equals(actorId)
                && (user.getRole() == UserRole.HOUSEHOLD_OWNER || user.getRole() == UserRole.SHOP_ADMIN
                || user.getRole() == UserRole.SUPER_ADMIN)) {
            throw new IllegalArgumentException(Messages.get(
                    user.getRole() == UserRole.SHOP_ADMIN
                            ? "error.user.lastShopAdmin"
                            : "error.user.lastOwner"));
        }
        User updated = user.withStatus(status);
        database.update(updated);
        return updated;
    }

    public synchronized User updateProfile(String userId, String displayName, String email) {
        User user = requireById(userId);
        String normalized = User.normalizeEmail(email);
        if (user.roleLocked() && !user.getEmail().equals(normalized)) {
            throw new IllegalArgumentException(Messages.get("error.user.admin.emailLocked"));
        }
        if (!user.roleLocked() && User.isReservedEmail(normalized)) {
            throw new IllegalArgumentException(Messages.get("error.user.email.reserved"));
        }
        findByEmail(normalized).ifPresent(existing -> {
            if (!existing.getId().equals(userId)) {
                throw new IllegalArgumentException(Messages.get("error.user.email.duplicate"));
            }
        });
        User updated = user.withProfile(displayName, normalized);
        database.update(updated);
        return updated;
    }

    public synchronized User updatePassword(String userId, String passwordHash) {
        User user = requireById(userId);
        User updated = user.withPasswordHash(passwordHash);
        database.update(updated);
        return updated;
    }

    public synchronized User linkGoogle(User user, String subject) {
        User updated = user.withGoogleSubject(subject);
        database.update(updated);
        return updated;
    }

    @Override
    public synchronized void close() {
        database.close();
    }

    private PantryGroup ensureGroup(User owner, Catalog kind, String name) {
        Optional<PantryGroup> existing = database.findGroupByOwner(owner.getId());
        PantryGroup group = existing.orElseGet(() -> {
            PantryGroup created = PantryGroup.create(kind, name, owner.getId());
            database.insertGroup(created);
            return created;
        });
        if (owner.getGroupId() == null || !group.getId().equals(owner.getGroupId())) {
            database.update(owner.withGroupId(group.getId()));
        }
        return group;
    }

    private void backfillUsers(PantryGroup household, PantryGroup shop) {
        for (User user : database.findAll()) {
            if (user.getGroupId() != null) {
                continue;
            }
            if (user.getRole().isHousehold() && household != null) {
                database.update(user.withGroupId(household.getId()));
            } else if (user.getRole().isShop() && shop != null) {
                database.update(user.withGroupId(shop.getId()));
            }
        }
    }
}
