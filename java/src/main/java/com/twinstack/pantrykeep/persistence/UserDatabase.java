package com.twinstack.pantrykeep.persistence;

import com.twinstack.pantrykeep.domain.Catalog;
import com.twinstack.pantrykeep.domain.PantryGroup;
import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserRole;
import com.twinstack.pantrykeep.domain.UserStatus;
import com.twinstack.pantrykeep.i18n.Messages;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Bảng {@code users} và {@code pantry_groups} trên cùng file SQLite với kho.
 */
public final class UserDatabase implements AutoCloseable {
    private final Connection connection;

    private UserDatabase(Connection connection) {
        this.connection = connection;
    }

    public static UserDatabase open(Path dbFile) {
        try {
            Path parent = dbFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
            UserDatabase db = new UserDatabase(connection);
            db.initSchema();
            return db;
        } catch (IOException | SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.open"), ex);
        }
    }

    public Optional<User> findByEmail(String email) {
        return findOne("SELECT * FROM users WHERE email = ?", email);
    }

    public Optional<User> findById(String id) {
        return findOne("SELECT * FROM users WHERE id = ?", id);
    }

    public Optional<User> findByGoogleSubject(String subject) {
        return findOne("SELECT * FROM users WHERE google_subject = ?", subject);
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY created_at ASC";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (rows.next()) {
                users.add(readUser(rows));
            }
            return users;
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readUsers"), ex);
        }
    }

    public void insert(User user) {
        String sql = """
                INSERT INTO users (
                    id, email, display_name, password_hash, google_subject, role, status,
                    created_at, role_assigned_at, role_assigned_by, group_id
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, user);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveUser"), ex);
        }
    }

    public void update(User user) {
        String sql = """
                UPDATE users
                SET email = ?, display_name = ?, password_hash = ?, google_subject = ?,
                    role = ?, status = ?, role_assigned_at = ?, role_assigned_by = ?, group_id = ?
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getDisplayName());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getGoogleSubject());
            statement.setString(5, user.getRole().name());
            statement.setString(6, user.getStatus().name());
            statement.setString(7, user.getRoleAssignedAt() == null ? null : user.getRoleAssignedAt().toString());
            statement.setString(8, user.getRoleAssignedBy());
            statement.setString(9, user.getGroupId());
            statement.setString(10, user.getId());
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(Messages.get("error.user.notFound"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveUser"), ex);
        }
    }

    public void delete(String userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, userId);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(Messages.get("error.user.notFound"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveUser"), ex);
        }
    }

    public void insertGroup(PantryGroup group) {
        String sql = "INSERT INTO pantry_groups (id, kind, name, owner_user_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, group.getId());
            statement.setString(2, group.getKind().name());
            statement.setString(3, group.getName());
            statement.setString(4, group.getOwnerUserId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveGroup"), ex);
        }
    }

    public void updateGroup(PantryGroup group) {
        String sql = "UPDATE pantry_groups SET kind = ?, name = ?, owner_user_id = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, group.getKind().name());
            statement.setString(2, group.getName());
            statement.setString(3, group.getOwnerUserId());
            statement.setString(4, group.getId());
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(Messages.get("error.group.notFound"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveGroup"), ex);
        }
    }

    public Optional<PantryGroup> findGroupById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id, kind, name, owner_user_id FROM pantry_groups WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readGroup(rows));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readGroups"), ex);
        }
    }

    public Optional<PantryGroup> findGroupByOwner(String ownerUserId) {
        String sql = "SELECT id, kind, name, owner_user_id FROM pantry_groups WHERE owner_user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ownerUserId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readGroup(rows));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readGroups"), ex);
        }
    }

    public List<PantryGroup> findAllGroups() {
        String sql = "SELECT id, kind, name, owner_user_id FROM pantry_groups ORDER BY kind ASC, name ASC";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<PantryGroup> groups = new ArrayList<>();
            while (rows.next()) {
                groups.add(readGroup(rows));
            }
            return groups;
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readGroups"), ex);
        }
    }

    public int countActiveOwners() {
        return countActiveRole("HOUSEHOLD_OWNER");
    }

    public int countActiveShopAdmins() {
        return countActiveRole("SHOP_ADMIN");
    }

    public int countActiveInGroup(String groupId, String role) {
        if (groupId == null || groupId.isBlank()) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM users WHERE group_id = ? AND role = ? AND status = 'ACTIVE'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, groupId);
            statement.setString(2, role);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readUsers"), ex);
        }
    }

    private int countActiveRole(String role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ? AND status = 'ACTIVE'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readUsers"), ex);
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.close"), ex);
        }
    }

    private Optional<User> findOne(String sql, String value) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readUser(rows));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readUsers"), ex);
        }
    }

    private void initSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id TEXT PRIMARY KEY NOT NULL,
                        email TEXT NOT NULL UNIQUE,
                        display_name TEXT NOT NULL,
                        password_hash TEXT,
                        google_subject TEXT UNIQUE,
                        role TEXT NOT NULL,
                        status TEXT NOT NULL,
                        created_at TEXT NOT NULL,
                        role_assigned_at TEXT,
                        role_assigned_by TEXT,
                        group_id TEXT
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS pantry_groups (
                        id TEXT PRIMARY KEY NOT NULL,
                        kind TEXT NOT NULL,
                        name TEXT NOT NULL,
                        owner_user_id TEXT NOT NULL
                    )
                    """);
            addColumnIfMissing(statement, "users", "group_id", "TEXT");
        }
    }

    private void addColumnIfMissing(Statement statement, String table, String column, String definition)
            throws SQLException {
        try (ResultSet rows = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rows.next()) {
                if (column.equalsIgnoreCase(rows.getString("name"))) {
                    return;
                }
            }
        }
        statement.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
    }

    private static void bind(PreparedStatement statement, User user) throws SQLException {
        statement.setString(1, user.getId());
        statement.setString(2, user.getEmail());
        statement.setString(3, user.getDisplayName());
        statement.setString(4, user.getPasswordHash());
        statement.setString(5, user.getGoogleSubject());
        statement.setString(6, user.getRole().name());
        statement.setString(7, user.getStatus().name());
        statement.setString(8, user.getCreatedAt().toString());
        statement.setString(9, user.getRoleAssignedAt() == null ? null : user.getRoleAssignedAt().toString());
        statement.setString(10, user.getRoleAssignedBy());
        statement.setString(11, user.getGroupId());
    }

    private static User readUser(ResultSet rows) throws SQLException {
        String assignedAt = rows.getString("role_assigned_at");
        String groupId = null;
        try {
            groupId = rows.getString("group_id");
        } catch (SQLException ignored) {
            groupId = null;
        }
        return User.restore(
                rows.getString("id"),
                rows.getString("email"),
                rows.getString("display_name"),
                rows.getString("password_hash"),
                rows.getString("google_subject"),
                UserRole.valueOf(rows.getString("role")),
                UserStatus.valueOf(rows.getString("status")),
                Instant.parse(rows.getString("created_at")),
                assignedAt == null || assignedAt.isBlank() ? null : Instant.parse(assignedAt),
                rows.getString("role_assigned_by"),
                groupId);
    }

    private static PantryGroup readGroup(ResultSet rows) throws SQLException {
        return PantryGroup.restore(
                rows.getString("id"),
                Catalog.valueOf(rows.getString("kind")),
                rows.getString("name"),
                rows.getString("owner_user_id"));
    }
}
