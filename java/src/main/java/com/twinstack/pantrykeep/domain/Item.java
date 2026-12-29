package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Item {
    public static final int NAME_MAX = 80;
    public static final int NOTE_MAX = 200;
    public static final int QUANTITY_SCALE = 3;
    public static final BigDecimal QUANTITY_MAX = new BigDecimal("999999.999");

    private final String id;
    private final String name;
    private final String category;
    private final String location;
    private final String unit;
    private final BigDecimal quantity;
    private final BigDecimal reorderThreshold;
    private final LocalDate expiryDate;
    private final String note;
    private final Instant createdAt;
    private final Catalog catalog;
    private final int costPrice;
    private final int sellPrice;
    private final boolean deleted;
    private final String groupId;

    public Item(
            String name,
            ItemCategory category,
            ItemLocation location,
            ItemUnit unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note) {
        this(name, category.name(), location.name(), unit.name(), quantity, reorderThreshold, expiryDate, note);
    }

    public Item(
            String name,
            String category,
            String location,
            String unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note) {
        this(
                UUID.randomUUID().toString(),
                name,
                category,
                location,
                unit,
                quantity,
                reorderThreshold,
                expiryDate,
                note,
                Instant.now(),
                Catalog.HOUSEHOLD,
                0,
                0,
                false,
                null);
    }

    public static Item shop(
            String name,
            ItemCategory category,
            ItemLocation location,
            ItemUnit unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Integer costPrice,
            Integer sellPrice) {
        return shop(
                name, category.name(), location.name(), unit.name(), quantity, reorderThreshold, expiryDate, note,
                costPrice, sellPrice);
    }

    public static Item shop(
            String name,
            String category,
            String location,
            String unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Integer costPrice,
            Integer sellPrice) {
        return new Item(
                UUID.randomUUID().toString(),
                name,
                category,
                location,
                unit,
                quantity,
                reorderThreshold,
                expiryDate,
                note,
                Instant.now(),
                Catalog.SHOP,
                requirePrice(costPrice),
                requirePrice(sellPrice),
                false,
                null);
    }

    public static Item restore(
            String id,
            String name,
            String category,
            String location,
            String unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Instant createdAt) {
        return restore(
                id, name, category, location, unit, quantity, reorderThreshold, expiryDate, note, createdAt,
                Catalog.HOUSEHOLD, 0, 0, false, null);
    }

    public static Item restore(
            String id,
            String name,
            ItemCategory category,
            ItemLocation location,
            ItemUnit unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Instant createdAt) {
        return restore(
                id, name, category.name(), location.name(), unit.name(), quantity, reorderThreshold, expiryDate, note,
                createdAt);
    }

    public static Item restore(
            String id,
            String name,
            String category,
            String location,
            String unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Instant createdAt,
            Catalog catalog,
            int costPrice,
            int sellPrice,
            boolean deleted) {
        return restore(
                id, name, category, location, unit, quantity, reorderThreshold, expiryDate, note, createdAt,
                catalog, costPrice, sellPrice, deleted, null);
    }

    public static Item restore(
            String id,
            String name,
            String category,
            String location,
            String unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Instant createdAt,
            Catalog catalog,
            int costPrice,
            int sellPrice,
            boolean deleted,
            String groupId) {
        return new Item(
                id, name, category, location, unit, quantity, reorderThreshold, expiryDate, note, createdAt,
                catalog, costPrice, sellPrice, deleted, groupId);
    }

    private Item(
            String id,
            String name,
            String category,
            String location,
            String unit,
            BigDecimal quantity,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Instant createdAt,
            Catalog catalog,
            int costPrice,
            int sellPrice,
            boolean deleted,
            String groupId) {
        this.name = normalizeName(name);
        this.category = requireCode(category, Messages.get("error.item.category.blank"));
        this.location = requireCode(location, Messages.get("error.item.location.blank"));
        this.unit = requireCode(unit, Messages.get("error.item.unit.blank"));
        this.quantity = requireQuantity(quantity, Messages.get("field.quantity"));
        this.reorderThreshold = requireQuantity(reorderThreshold, Messages.get("field.threshold"));
        this.expiryDate = expiryDate;
        this.note = normalizeNote(note);
        this.id = Objects.requireNonNull(id, "id");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.catalog = catalog == null ? Catalog.HOUSEHOLD : catalog;
        this.costPrice = requirePrice(costPrice);
        this.sellPrice = requirePrice(sellPrice);
        this.deleted = deleted;
        this.groupId = groupId == null || groupId.isBlank() ? null : groupId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getReorderThreshold() {
        return reorderThreshold;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Catalog getCatalog() {
        return catalog;
    }

    public int getCostPrice() {
        return costPrice;
    }

    public int getSellPrice() {
        return sellPrice;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public String getGroupId() {
        return groupId;
    }

    public Item withCatalog(Catalog nextCatalog) {
        return restore(
                id, name, category, location, unit, quantity, reorderThreshold, expiryDate, note, createdAt,
                nextCatalog, costPrice, sellPrice, deleted, groupId);
    }

    public Item withGroupId(String nextGroupId) {
        return restore(
                id, name, category, location, unit, quantity, reorderThreshold, expiryDate, note, createdAt,
                catalog, costPrice, sellPrice, deleted, nextGroupId);
    }

    public Item withDetails(
            String name,
            String category,
            String location,
            String unit,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note) {
        return withDetails(name, category, location, unit, reorderThreshold, expiryDate, note, costPrice, sellPrice);
    }

    public Item withDetails(
            String name,
            String category,
            String location,
            String unit,
            BigDecimal reorderThreshold,
            LocalDate expiryDate,
            String note,
            Integer nextCostPrice,
            Integer nextSellPrice) {
        return restore(
                id,
                name,
                category,
                location,
                unit,
                quantity,
                reorderThreshold,
                expiryDate,
                note,
                createdAt,
                catalog,
                requirePrice(nextCostPrice),
                requirePrice(nextSellPrice),
                deleted,
                groupId);
    }

    public Item withDeleted(boolean nextDeleted) {
        return restore(
                id, name, category, location, unit, quantity, reorderThreshold, expiryDate, note, createdAt,
                catalog, costPrice, sellPrice, nextDeleted, groupId);
    }

    public Item withQuantity(BigDecimal newQuantity) {
        return withStock(newQuantity, expiryDate);
    }

    public Item withStock(BigDecimal newQuantity, LocalDate newExpiryDate) {
        return restore(
                id,
                name,
                category,
                location,
                unit,
                newQuantity,
                reorderThreshold,
                newExpiryDate,
                note,
                createdAt,
                catalog,
                costPrice,
                sellPrice,
                deleted,
                groupId);
    }

    public boolean belowOrAtThreshold() {
        return quantity.compareTo(reorderThreshold) <= 0;
    }

    public BigDecimal suggestedBuyQty() {
        return suggestedBuyQty(ItemUnit.G.name().equals(unit) || ItemUnit.ML.name().equals(unit));
    }

    public BigDecimal suggestedBuyQty(boolean fractional) {
        BigDecimal gap = reorderThreshold.subtract(quantity);
        if (gap.signum() <= 0) {
            return BigDecimal.ONE;
        }
        if (fractional) {
            return gap;
        }
        return gap.max(BigDecimal.ONE);
    }

    public boolean sameNameAndLocation(String otherName, ItemLocation otherLocation) {
        return otherLocation != null && sameNameAndLocation(otherName, otherLocation.name());
    }

    public boolean sameNameAndLocation(String otherName, String otherLocation) {
        if (otherLocation == null || !otherLocation.equals(location) || otherName == null) {
            return false;
        }
        return name.equalsIgnoreCase(otherName.trim());
    }

    private static String requireCode(String value, String blankMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(blankMessage);
        }
        return value.trim();
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.item.name.blank"));
        }
        String trimmed = name.trim();
        if (trimmed.length() > NAME_MAX) {
            throw new IllegalArgumentException(Messages.get("error.item.name.tooLong"));
        }
        return trimmed;
    }

    private static String normalizeNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }
        String trimmed = note.trim();
        if (trimmed.length() > NOTE_MAX) {
            throw new IllegalArgumentException(Messages.get("error.item.note.tooLong"));
        }
        return trimmed;
    }

    private static BigDecimal requireQuantity(BigDecimal value, String fieldLabel) {
        if (value == null) {
            throw new IllegalArgumentException(Messages.get("error.item.quantity.blank", fieldLabel));
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException(Messages.get("error.item.quantity.negative", fieldLabel));
        }
        BigDecimal normalized = value.stripTrailingZeros();
        if (normalized.scale() < 0) {
            normalized = normalized.setScale(0);
        }
        if (normalized.scale() > QUANTITY_SCALE) {
            throw new IllegalArgumentException(Messages.get("error.item.quantity.scale", fieldLabel));
        }
        if (normalized.compareTo(QUANTITY_MAX) > 0) {
            throw new IllegalArgumentException(Messages.get("error.item.quantity.max", fieldLabel));
        }
        return normalized;
    }

    public static int requirePrice(Integer value) {
        int price = value == null ? 0 : value;
        if (price < 0) {
            throw new IllegalArgumentException(Messages.get("error.item.price.negative"));
        }
        return price;
    }
}
