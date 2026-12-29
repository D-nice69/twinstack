package com.twinstack.pantrykeep.persistence;

import com.twinstack.pantrykeep.domain.Catalog;
import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.LookupKind;
import com.twinstack.pantrykeep.domain.LookupValue;
import com.twinstack.pantrykeep.domain.MovementType;
import com.twinstack.pantrykeep.domain.ShoppingItem;
import com.twinstack.pantrykeep.domain.ShoppingStatus;
import com.twinstack.pantrykeep.domain.StockMovement;
import com.twinstack.pantrykeep.i18n.Messages;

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
            throw new IllegalStateException(Messages.get("error.storage.open"), ex);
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
            throw new IllegalStateException(Messages.get("error.storage.write"), ex);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                throw new IllegalStateException(Messages.get("error.storage.tx"), ex);
            }
        }
    }

    public List<Item> findAllNewestFirst() {
        return findItems(false);
    }

    public List<Item> findAllIncludingDeleted() {
        return findItems(true);
    }

    private List<Item> findItems(boolean includeDeleted) {
        String sql = includeDeleted
                ? """
                SELECT id, name, category, location, unit, quantity, reorder_threshold,
                       expiry_date, note, created_at, catalog, cost_price, sell_price, deleted, group_id
                FROM items
                ORDER BY created_at DESC
                """
                : """
                SELECT id, name, category, location, unit, quantity, reorder_threshold,
                       expiry_date, note, created_at, catalog, cost_price, sell_price, deleted, group_id
                FROM items
                WHERE deleted = 0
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
            throw new IllegalStateException(Messages.get("error.storage.readItems"), ex);
        }
    }

    public Optional<Item> findItemById(String id) {
        String sql = """
                SELECT id, name, category, location, unit, quantity, reorder_threshold,
                       expiry_date, note, created_at, catalog, cost_price, sell_price, deleted, group_id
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
            throw new IllegalStateException(Messages.get("error.storage.readItem"), ex);
        }
    }

    public void insertItem(Item item) {
        String sql = """
                INSERT INTO items (
                    id, name, category, location, unit, quantity, reorder_threshold,
                    expiry_date, note, created_at, catalog, cost_price, sell_price, deleted, group_id
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getId());
            statement.setString(2, item.getName());
            statement.setString(3, item.getCategory());
            statement.setString(4, item.getLocation());
            statement.setString(5, item.getUnit());
            statement.setString(6, item.getQuantity().toPlainString());
            statement.setString(7, item.getReorderThreshold().toPlainString());
            if (item.getExpiryDate() == null) {
                statement.setString(8, null);
            } else {
                statement.setString(8, item.getExpiryDate().toString());
            }
            statement.setString(9, item.getNote());
            statement.setString(10, item.getCreatedAt().toString());
            statement.setString(11, item.getCatalog().name());
            statement.setInt(12, item.getCostPrice());
            statement.setInt(13, item.getSellPrice());
            statement.setInt(14, item.isDeleted() ? 1 : 0);
            statement.setString(15, item.getGroupId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveItem"), ex);
        }
    }

    public void updateItem(Item item) {
        String sql = """
                UPDATE items
                SET name = ?, category = ?, location = ?, unit = ?, reorder_threshold = ?,
                    expiry_date = ?, note = ?, cost_price = ?, sell_price = ?, deleted = ?
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setString(2, item.getCategory());
            statement.setString(3, item.getLocation());
            statement.setString(4, item.getUnit());
            statement.setString(5, item.getReorderThreshold().toPlainString());
            if (item.getExpiryDate() == null) {
                statement.setString(6, null);
            } else {
                statement.setString(6, item.getExpiryDate().toString());
            }
            statement.setString(7, item.getNote());
            statement.setInt(8, item.getCostPrice());
            statement.setInt(9, item.getSellPrice());
            statement.setInt(10, item.isDeleted() ? 1 : 0);
            statement.setString(11, item.getId());
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(Messages.get("error.item.notFound"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveItem"), ex);
        }
    }

    public void deleteItem(String itemId) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(Messages.get("error.item.notFound"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.deleteItem"), ex);
        }
    }

    public void deleteShoppingByItemId(String itemId) {
        String sql = "DELETE FROM shopping_items WHERE item_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.deleteShopping"), ex);
        }
    }

    public void updateQuantity(String itemId, BigDecimal quantity) {
        updateStock(itemId, quantity, null, false);
    }

    public void updateStock(String itemId, BigDecimal quantity, LocalDate expiryDate) {
        updateStock(itemId, quantity, expiryDate, true);
    }

    private void updateStock(String itemId, BigDecimal quantity, LocalDate expiryDate, boolean writeExpiry) {
        String sql = writeExpiry
                ? "UPDATE items SET quantity = ?, expiry_date = ? WHERE id = ?"
                : "UPDATE items SET quantity = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, quantity.toPlainString());
            if (writeExpiry) {
                statement.setString(2, expiryDate == null ? null : expiryDate.toString());
                statement.setString(3, itemId);
            } else {
                statement.setString(2, itemId);
            }
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(Messages.get("error.item.notFound"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.updateQty"), ex);
        }
    }

    public void insertMovement(StockMovement movement) {
        String sql = """
                INSERT INTO stock_movements (
                    id, item_id, item_name, unit, type, quantity_delta, reason, created_at, created_by,
                    catalog, unit_cost_price, unit_sell_price, group_id
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, movement.getId());
            statement.setString(2, movement.getItemId());
            statement.setString(3, movement.getItemName());
            statement.setString(4, movement.getUnit());
            statement.setString(5, movement.getType().name());
            statement.setString(6, movement.getQuantityDelta().toPlainString());
            statement.setString(7, movement.getReason());
            statement.setString(8, movement.getCreatedAt().toString());
            statement.setString(9, movement.getCreatedBy());
            statement.setString(10, movement.getCatalog().name());
            if (movement.getUnitCostPrice() == null) {
                statement.setObject(11, null);
            } else {
                statement.setInt(11, movement.getUnitCostPrice());
            }
            if (movement.getUnitSellPrice() == null) {
                statement.setObject(12, null);
            } else {
                statement.setInt(12, movement.getUnitSellPrice());
            }
            statement.setString(13, movement.getGroupId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.writeMovement"), ex);
        }
    }

    public List<StockMovement> findMovementsByType(MovementType type) {
        String sql = """
                SELECT id, item_id, item_name, unit, type, quantity_delta, reason, created_at, created_by,
                       catalog, unit_cost_price, unit_sell_price, group_id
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
            throw new IllegalStateException(Messages.get("error.storage.readMovement"), ex);
        }
    }

    public List<StockMovement> findAllMovements() {
        String sql = """
                SELECT id, item_id, item_name, unit, type, quantity_delta, reason, created_at, created_by,
                       catalog, unit_cost_price, unit_sell_price, group_id
                FROM stock_movements
                ORDER BY created_at ASC
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<StockMovement> movements = new ArrayList<>();
            while (rows.next()) {
                movements.add(readMovement(rows));
            }
            return movements;
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readMovement"), ex);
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
            throw new IllegalStateException(Messages.get("error.storage.readShopping"), ex);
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
            throw new IllegalStateException(Messages.get("error.storage.readShoppingLine"), ex);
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
            throw new IllegalStateException(Messages.get("error.storage.readShoppingLine"), ex);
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
            throw new IllegalStateException(Messages.get("error.storage.saveShopping"), ex);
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
            throw new IllegalStateException(Messages.get("error.storage.updateShopping"), ex);
        }
    }

    public void deleteOpenShoppingByItemId(String itemId) {
        String sql = "DELETE FROM shopping_items WHERE item_id = ? AND status = 'OPEN'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.closeShopping"), ex);
        }
    }

    public void deleteShoppingById(String id) {
        String sql = "DELETE FROM shopping_items WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.deleteShopping"), ex);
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
            throw new IllegalStateException(Messages.get("error.storage.readShoppingLine"), ex);
        }
    }

    public List<LookupValue> findLookups(String groupId) {
        String sql = """
                SELECT id, group_id, kind, code, label, sort_order, fractional
                FROM lookup_values
                WHERE group_id = ?
                ORDER BY kind ASC, sort_order ASC, label ASC
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, groupId);
            try (ResultSet rows = statement.executeQuery()) {
                List<LookupValue> values = new ArrayList<>();
                while (rows.next()) {
                    values.add(readLookup(rows));
                }
                return values;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readLookups"), ex);
        }
    }

    public Optional<LookupValue> findLookupById(String id) {
        String sql = """
                SELECT id, group_id, kind, code, label, sort_order, fractional
                FROM lookup_values
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readLookup(rows));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readLookups"), ex);
        }
    }

    public void insertLookup(LookupValue value) {
        String sql = """
                INSERT INTO lookup_values (id, group_id, kind, code, label, sort_order, fractional)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value.id());
            statement.setString(2, value.groupId());
            statement.setString(3, value.kind().name());
            statement.setString(4, value.code());
            statement.setString(5, value.label());
            statement.setInt(6, value.sortOrder());
            statement.setInt(7, value.fractional() ? 1 : 0);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveLookup"), ex);
        }
    }

    public void updateLookupLabel(String id, String label) {
        String sql = "UPDATE lookup_values SET label = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, label);
            statement.setString(2, id);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(Messages.get("error.lookup.notFound"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveLookup"), ex);
        }
    }

    public void deleteLookup(String id) {
        String sql = "DELETE FROM lookup_values WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveLookup"), ex);
        }
    }

    public int countLookupUsage(String groupId, LookupKind kind, String code) {
        try {
            int items = switch (kind) {
                case CATEGORY -> countWhere("SELECT COUNT(*) FROM items WHERE group_id = ? AND category = ?", groupId, code);
                case LOCATION -> countWhere("SELECT COUNT(*) FROM items WHERE group_id = ? AND location = ?", groupId, code);
                case UNIT -> countWhere("SELECT COUNT(*) FROM items WHERE group_id = ? AND unit = ?", groupId, code);
            };
            if (kind == LookupKind.UNIT) {
                items += countWhere(
                        "SELECT COUNT(*) FROM stock_movements WHERE group_id = ? AND unit = ?", groupId, code);
            }
            return items;
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.readLookups"), ex);
        }
    }

    private int countWhere(String sql, String groupId, String code) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, groupId);
            statement.setString(2, code);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : 0;
            }
        }
    }

    private static LookupValue readLookup(ResultSet rows) throws SQLException {
        return new LookupValue(
                rows.getString("id"),
                rows.getString("group_id"),
                LookupKind.valueOf(rows.getString("kind")),
                rows.getString("code"),
                rows.getString("label"),
                rows.getInt("sort_order"),
                rows.getInt("fractional") != 0);
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.close"), ex);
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
                        created_at TEXT NOT NULL,
                        catalog TEXT NOT NULL DEFAULT 'HOUSEHOLD',
                        cost_price INTEGER NOT NULL DEFAULT 0,
                        sell_price INTEGER NOT NULL DEFAULT 0,
                        deleted INTEGER NOT NULL DEFAULT 0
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
                        created_by TEXT NOT NULL,
                        catalog TEXT NOT NULL DEFAULT 'HOUSEHOLD',
                        unit_cost_price INTEGER,
                        unit_sell_price INTEGER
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
            addColumnIfMissing(statement, "items", "catalog", "TEXT NOT NULL DEFAULT 'HOUSEHOLD'");
            addColumnIfMissing(statement, "items", "cost_price", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(statement, "items", "sell_price", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(statement, "items", "deleted", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(statement, "stock_movements", "catalog", "TEXT NOT NULL DEFAULT 'HOUSEHOLD'");
            addColumnIfMissing(statement, "stock_movements", "unit_cost_price", "INTEGER");
            addColumnIfMissing(statement, "stock_movements", "unit_sell_price", "INTEGER");
            addColumnIfMissing(statement, "items", "group_id", "TEXT");
            addColumnIfMissing(statement, "stock_movements", "group_id", "TEXT");
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS lookup_values (
                        id TEXT PRIMARY KEY NOT NULL,
                        group_id TEXT NOT NULL,
                        kind TEXT NOT NULL,
                        code TEXT NOT NULL,
                        label TEXT NOT NULL,
                        sort_order INTEGER NOT NULL,
                        fractional INTEGER NOT NULL DEFAULT 0,
                        UNIQUE(group_id, kind, code)
                    )
                    """);
            statement.execute("""
                    UPDATE stock_movements
                    SET unit_cost_price = (
                        SELECT items.cost_price FROM items WHERE items.id = stock_movements.item_id
                    )
                    WHERE type IN ('IN', 'CONSUME', 'DISCARD')
                      AND catalog = 'SHOP'
                      AND unit_cost_price IS NULL
                      AND EXISTS (
                        SELECT 1 FROM items WHERE items.id = stock_movements.item_id
                      )
                    """);
        }
    }

    public void backfillMissingGroup(Catalog catalog, String groupId) {
        if (groupId == null || groupId.isBlank()) {
            return;
        }
        try (PreparedStatement items = connection.prepareStatement(
                "UPDATE items SET group_id = ? WHERE group_id IS NULL AND catalog = ?");
             PreparedStatement movements = connection.prepareStatement(
                     "UPDATE stock_movements SET group_id = ? WHERE group_id IS NULL AND catalog = ?")) {
            items.setString(1, groupId);
            items.setString(2, catalog.name());
            items.executeUpdate();
            movements.setString(1, groupId);
            movements.setString(2, catalog.name());
            movements.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException(Messages.get("error.storage.saveItem"), ex);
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
        String catalogRaw = rows.getString("catalog");
        Catalog catalog = catalogRaw == null || catalogRaw.isBlank()
                ? Catalog.HOUSEHOLD
                : Catalog.valueOf(catalogRaw);
        return Item.restore(
                rows.getString("id"),
                rows.getString("name"),
                rows.getString("category"),
                rows.getString("location"),
                rows.getString("unit"),
                new BigDecimal(rows.getString("quantity")),
                new BigDecimal(rows.getString("reorder_threshold")),
                expiry,
                rows.getString("note"),
                Instant.parse(rows.getString("created_at")),
                catalog,
                rows.getInt("cost_price"),
                rows.getInt("sell_price"),
                rows.getInt("deleted") != 0,
                rows.getString("group_id"));
    }

    private static StockMovement readMovement(ResultSet rows) throws SQLException {
        String catalogRaw = rows.getString("catalog");
        Catalog catalog = catalogRaw == null || catalogRaw.isBlank()
                ? Catalog.HOUSEHOLD
                : Catalog.valueOf(catalogRaw);
        int cost = rows.getInt("unit_cost_price");
        Integer unitCost = rows.wasNull() ? null : cost;
        int sell = rows.getInt("unit_sell_price");
        Integer unitSell = rows.wasNull() ? null : sell;
        return StockMovement.restore(
                rows.getString("id"),
                rows.getString("item_id"),
                rows.getString("item_name"),
                rows.getString("unit"),
                MovementType.valueOf(rows.getString("type")),
                new BigDecimal(rows.getString("quantity_delta")),
                rows.getString("reason"),
                Instant.parse(rows.getString("created_at")),
                rows.getString("created_by"),
                catalog,
                unitCost,
                unitSell,
                rows.getString("group_id"));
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
