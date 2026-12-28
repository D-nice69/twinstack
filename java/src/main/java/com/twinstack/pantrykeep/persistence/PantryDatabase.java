package com.twinstack.pantrykeep.persistence;

import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemCategory;
import com.twinstack.pantrykeep.domain.ItemLocation;
import com.twinstack.pantrykeep.domain.ItemUnit;
import com.twinstack.pantrykeep.domain.MovementType;
import com.twinstack.pantrykeep.domain.ShoppingItem;
import com.twinstack.pantrykeep.domain.ShoppingStatus;
import com.twinstack.pantrykeep.domain.StockMovement;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite file {@code data/pantry.db}. Phase 3 thêm movement và danh sách đi chợ.
 */
public final class PantryDatabase implements AutoCloseable {
    private final Connection connection;

    private PantryDatabase(Connection connection) {
        this.connection = connection;
    }

    public static PantryDatabase open(Path dbFile) {
        try {
            Path parent = dbFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
            PantryDatabase db = new PantryDatabase(connection);
            db.initSchema();
            return db;
        } catch (IOException | SQLException ex) {
            throw new IllegalStateException("Không mở được file kho data/pantry.db.", ex);
        }
    }

    public void inTransaction(Runnable work) {
        try {
            connection.setAutoCommit(false);
            work.run();
            connection.commit();
        } catch (RuntimeException ex) {
            rollbackQuietly();
            throw ex;
        } catch (SQLException ex) {
            rollbackQuietly();
            throw new IllegalStateException("Không ghi được thay đổi tồn kho.", ex);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                throw new IllegalStateException("Không kết thúc được transaction.", ex);
            }
        }
    }

    public List<Item> findAllNewestFirst() {
        String sql = """
                SELECT id, name, category, location, unit, quantity, reorder_threshold,
                       expiry_date, note, created_at
                FROM items
                ORDER BY created_at DESC
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Item> items = new ArrayList<>();
            while (rows.next()) {
                items.add(readItem(rows));
            }
            return items;
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đọc được danh sách món.", ex);
        }
    }

    public Optional<Item> findItemById(String id) {
        String sql = """
                SELECT id, name, category, location, unit, quantity, reorder_threshold,
                       expiry_date, note, created_at
                FROM items
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readItem(rows));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đọc được món.", ex);
        }
    }

    public void insertItem(Item item) {
        String sql = """
                INSERT INTO items (
                    id, name, category, location, unit, quantity, reorder_threshold,
                    expiry_date, note, created_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getId());
            statement.setString(2, item.getName());
            statement.setString(3, item.getCategory().name());
            statement.setString(4, item.getLocation().name());
            statement.setString(5, item.getUnit().name());
            statement.setString(6, item.getQuantity().toPlainString());
            statement.setString(7, item.getReorderThreshold().toPlainString());
            if (item.getExpiryDate() == null) {
                statement.setString(8, null);
            } else {
                statement.setString(8, item.getExpiryDate().toString());
            }
            statement.setString(9, item.getNote());
            statement.setString(10, item.getCreatedAt().toString());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không lưu được món.", ex);
        }
    }

    public void updateQuantity(String itemId, BigDecimal quantity) {
        String sql = "UPDATE items SET quantity = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, quantity.toPlainString());
            statement.setString(2, itemId);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("Không tìm thấy món.");
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Không cập nhật được tồn.", ex);
        }
    }

    public void insertMovement(StockMovement movement) {
        String sql = """
                INSERT INTO stock_movements (
                    id, item_id, item_name, unit, type, quantity_delta, reason, created_at, created_by
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, movement.getId());
            statement.setString(2, movement.getItemId());
            statement.setString(3, movement.getItemName());
            statement.setString(4, movement.getUnit().name());
            statement.setString(5, movement.getType().name());
            statement.setString(6, movement.getQuantityDelta().toPlainString());
            statement.setString(7, movement.getReason());
            statement.setString(8, movement.getCreatedAt().toString());
            statement.setString(9, movement.getCreatedBy());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không ghi được lịch sử tồn.", ex);
        }
    }

    public List<StockMovement> findMovementsByType(MovementType type) {
        String sql = """
                SELECT id, item_id, item_name, unit, type, quantity_delta, reason, created_at, created_by
                FROM stock_movements
                WHERE type = ?
                ORDER BY created_at DESC
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type.name());
            try (ResultSet rows = statement.executeQuery()) {
                List<StockMovement> movements = new ArrayList<>();
                while (rows.next()) {
                    movements.add(readMovement(rows));
                }
                return movements;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đọc được lịch sử tồn.", ex);
        }
    }

    public List<ShoppingItem> findAllShopping() {
        String sql = """
                SELECT id, item_id, suggested_qty, status, purchased_at, purchased_by
                FROM shopping_items
                ORDER BY status ASC, suggested_qty DESC
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<ShoppingItem> items = new ArrayList<>();
            while (rows.next()) {
                items.add(readShopping(rows));
            }
            return items;
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đọc được danh sách đi chợ.", ex);
        }
    }

    public Optional<ShoppingItem> findShoppingById(String id) {
        String sql = """
                SELECT id, item_id, suggested_qty, status, purchased_at, purchased_by
                FROM shopping_items
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readShopping(rows));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đọc được dòng đi chợ.", ex);
        }
    }

    public Optional<ShoppingItem> findOpenShoppingByItemId(String itemId) {
        String sql = """
                SELECT id, item_id, suggested_qty, status, purchased_at, purchased_by
                FROM shopping_items
                WHERE item_id = ? AND status = 'OPEN'
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readShopping(rows));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đọc được dòng đi chợ.", ex);
        }
    }

    public void insertShopping(ShoppingItem item) {
        String sql = """
                INSERT INTO shopping_items (id, item_id, suggested_qty, status, purchased_at, purchased_by)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindShopping(statement, item);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không lưu được dòng đi chợ.", ex);
        }
    }

    public void updateShopping(ShoppingItem item) {
        String sql = """
                UPDATE shopping_items
                SET suggested_qty = ?, status = ?, purchased_at = ?, purchased_by = ?
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getSuggestedQty().toPlainString());
            statement.setString(2, item.getStatus().name());
            statement.setString(3, item.getPurchasedAt() == null ? null : item.getPurchasedAt().toString());
            statement.setString(4, item.getPurchasedBy());
            statement.setString(5, item.getId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không cập nhật được dòng đi chợ.", ex);
        }
    }

    public void deleteOpenShoppingByItemId(String itemId) {
        String sql = "DELETE FROM shopping_items WHERE item_id = ? AND status = 'OPEN'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đóng được dòng đi chợ.", ex);
        }
    }

    public void deleteShoppingById(String id) {
        String sql = "DELETE FROM shopping_items WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không xóa được dòng đi chợ.", ex);
        }
    }

    public boolean hasActiveShoppingForItem(String itemId) {
        String sql = "SELECT 1 FROM shopping_items WHERE item_id = ? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đọc được dòng đi chợ.", ex);
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException ex) {
            throw new IllegalStateException("Không đóng được file kho.", ex);
        }
    }

    private void initSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS items (
                        id TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        location TEXT NOT NULL,
                        unit TEXT NOT NULL,
                        quantity TEXT NOT NULL,
                        reorder_threshold TEXT NOT NULL,
                        expiry_date TEXT,
                        note TEXT,
                        created_at TEXT NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS stock_movements (
                        id TEXT PRIMARY KEY NOT NULL,
                        item_id TEXT NOT NULL,
                        item_name TEXT NOT NULL,
                        unit TEXT NOT NULL,
                        type TEXT NOT NULL,
                        quantity_delta TEXT NOT NULL,
                        reason TEXT,
                        created_at TEXT NOT NULL,
                        created_by TEXT NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS shopping_items (
                        id TEXT PRIMARY KEY NOT NULL,
                        item_id TEXT NOT NULL,
                        suggested_qty TEXT NOT NULL,
                        status TEXT NOT NULL,
                        purchased_at TEXT,
                        purchased_by TEXT
                    )
                    """);
        }
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // giữ lỗi gốc
        }
    }

    private static void bindShopping(PreparedStatement statement, ShoppingItem item) throws SQLException {
        statement.setString(1, item.getId());
        statement.setString(2, item.getItemId());
        statement.setString(3, item.getSuggestedQty().toPlainString());
        statement.setString(4, item.getStatus().name());
        statement.setString(5, item.getPurchasedAt() == null ? null : item.getPurchasedAt().toString());
        statement.setString(6, item.getPurchasedBy());
    }

    private static Item readItem(ResultSet rows) throws SQLException {
        String expiryRaw = rows.getString("expiry_date");
        LocalDate expiry = expiryRaw == null || expiryRaw.isBlank() ? null : LocalDate.parse(expiryRaw);
        return Item.restore(
                rows.getString("id"),
                rows.getString("name"),
                ItemCategory.valueOf(rows.getString("category")),
                ItemLocation.valueOf(rows.getString("location")),
                ItemUnit.valueOf(rows.getString("unit")),
                new BigDecimal(rows.getString("quantity")),
                new BigDecimal(rows.getString("reorder_threshold")),
                expiry,
                rows.getString("note"),
                Instant.parse(rows.getString("created_at")));
    }

    private static StockMovement readMovement(ResultSet rows) throws SQLException {
        return StockMovement.restore(
                rows.getString("id"),
                rows.getString("item_id"),
                rows.getString("item_name"),
                ItemUnit.valueOf(rows.getString("unit")),
                MovementType.valueOf(rows.getString("type")),
                new BigDecimal(rows.getString("quantity_delta")),
                rows.getString("reason"),
                Instant.parse(rows.getString("created_at")),
                rows.getString("created_by"));
    }

    private static ShoppingItem readShopping(ResultSet rows) throws SQLException {
        String purchasedAt = rows.getString("purchased_at");
        return ShoppingItem.restore(
                rows.getString("id"),
                rows.getString("item_id"),
                new BigDecimal(rows.getString("suggested_qty")),
                ShoppingStatus.valueOf(rows.getString("status")),
                purchasedAt == null || purchasedAt.isBlank() ? null : Instant.parse(purchasedAt),
                rows.getString("purchased_by"));
    }
}
