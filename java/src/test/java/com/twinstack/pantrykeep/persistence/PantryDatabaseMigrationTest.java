package com.twinstack.pantrykeep.persistence;

import com.twinstack.pantrykeep.domain.Catalog;
import com.twinstack.pantrykeep.domain.Item;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PantryDatabaseMigrationTest {

    @TempDir
    Path tempDir;

    @Test
    void oldItemsBecomeHouseholdAndStayReadable() throws Exception {
        Path dbFile = tempDir.resolve("legacy.db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE items (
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
                    INSERT INTO items (
                        id, name, category, location, unit, quantity, reorder_threshold,
                        expiry_date, note, created_at
                    ) VALUES (
                        'milk-1', 'Sữa tươi', 'DO_UONG', 'TU_LANH', 'HOP', '2', '1',
                        NULL, NULL, '2026-12-01T00:00:00Z'
                    )
                    """);
            statement.execute("""
                    CREATE TABLE stock_movements (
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
                    CREATE TABLE shopping_items (
                        id TEXT PRIMARY KEY NOT NULL,
                        item_id TEXT NOT NULL,
                        suggested_qty TEXT NOT NULL,
                        status TEXT NOT NULL,
                        purchased_at TEXT,
                        purchased_by TEXT
                    )
                    """);
        }

        try (PantryDatabase db = PantryDatabase.open(dbFile)) {
            List<Item> items = db.findAllNewestFirst();
            assertEquals(1, items.size());
            assertEquals("Sữa tươi", items.get(0).getName());
            assertEquals(Catalog.HOUSEHOLD, items.get(0).getCatalog());
            assertEquals(0, items.get(0).getCostPrice());
            assertFalse(items.get(0).isDeleted());
        }
    }
}
