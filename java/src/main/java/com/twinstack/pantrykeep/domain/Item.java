package com.twinstack.pantrykeep.domain;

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
    private final ItemCategory category;
    private final ItemLocation location;
    private final ItemUnit unit;
    private final BigDecimal quantity;
    private final BigDecimal reorderThreshold;
    private final LocalDate expiryDate;
    private final String note;
    private final Instant createdAt;

    public Item(
            String name,
            ItemCategory category,
            ItemLocation location,
            ItemUnit unit,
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
                Instant.now());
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
        return new Item(
                id, name, category, location, unit, quantity, reorderThreshold, expiryDate, note, createdAt);
    }

    Item(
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
        this.name = normalizeName(name);
        this.category = Objects.requireNonNull(category, "Nhóm món không được để trống.");
        this.location = Objects.requireNonNull(location, "Vị trí không được để trống.");
        this.unit = Objects.requireNonNull(unit, "Đơn vị không được để trống.");
        this.quantity = requireQuantity(quantity, "Số lượng");
        this.reorderThreshold = requireQuantity(reorderThreshold, "Ngưỡng đi chợ");
        this.expiryDate = expiryDate;
        this.note = normalizeNote(note);
        this.id = Objects.requireNonNull(id, "id");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public ItemLocation getLocation() {
        return location;
    }

    public ItemUnit getUnit() {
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

    public Item withQuantity(BigDecimal newQuantity) {
        return restore(
                id,
                name,
                category,
                location,
                unit,
                newQuantity,
                reorderThreshold,
                expiryDate,
                note,
                createdAt);
    }

    public boolean belowOrAtThreshold() {
        return quantity.compareTo(reorderThreshold) <= 0;
    }

    public BigDecimal suggestedBuyQty() {
        BigDecimal gap = reorderThreshold.subtract(quantity);
        if (gap.signum() <= 0) {
            return BigDecimal.ONE;
        }
        if (unit == ItemUnit.G || unit == ItemUnit.ML) {
            return gap;
        }
        return gap.max(BigDecimal.ONE);
    }

    public boolean sameNameAndLocation(String otherName, ItemLocation otherLocation) {
        if (otherLocation != location || otherName == null) {
            return false;
        }
        return name.equalsIgnoreCase(otherName.trim());
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tên món không được để trống.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > NAME_MAX) {
            throw new IllegalArgumentException("Tên món tối đa 80 ký tự.");
        }
        return trimmed;
    }

    private static String normalizeNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }
        String trimmed = note.trim();
        if (trimmed.length() > NOTE_MAX) {
            throw new IllegalArgumentException("Ghi chú tối đa 200 ký tự.");
        }
        return trimmed;
    }

    private static BigDecimal requireQuantity(BigDecimal value, String fieldLabel) {
        if (value == null) {
            throw new IllegalArgumentException(fieldLabel + " không được để trống.");
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException(fieldLabel + " phải lớn hơn hoặc bằng 0.");
        }
        BigDecimal normalized = value.stripTrailingZeros();
        if (normalized.scale() < 0) {
            normalized = normalized.setScale(0);
        }
        if (normalized.scale() > QUANTITY_SCALE) {
            throw new IllegalArgumentException(fieldLabel + " tối đa 3 chữ số thập phân.");
        }
        if (normalized.compareTo(QUANTITY_MAX) > 0) {
            throw new IllegalArgumentException(fieldLabel + " tối đa 999999.999.");
        }
        return normalized;
    }
}
