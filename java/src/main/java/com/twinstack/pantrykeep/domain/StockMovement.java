package com.twinstack.pantrykeep.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class StockMovement {
    public static final String CONSOLE_ACTOR = "chu-ho";

    private final String id;
    private final String itemId;
    private final String itemName;
    private final ItemUnit unit;
    private final MovementType type;
    private final BigDecimal quantityDelta;
    private final String reason;
    private final Instant createdAt;
    private final String createdBy;

    public StockMovement(
            Item item,
            MovementType type,
            BigDecimal quantityDelta,
            String reason) {
        this(
                UUID.randomUUID().toString(),
                item.getId(),
                item.getName(),
                item.getUnit(),
                type,
                quantityDelta,
                reason,
                Instant.now(),
                CONSOLE_ACTOR);
    }

    public static StockMovement restore(
            String id,
            String itemId,
            String itemName,
            ItemUnit unit,
            MovementType type,
            BigDecimal quantityDelta,
            String reason,
            Instant createdAt,
            String createdBy) {
        return new StockMovement(
                id, itemId, itemName, unit, type, quantityDelta, reason, createdAt, createdBy);
    }

    private StockMovement(
            String id,
            String itemId,
            String itemName,
            ItemUnit unit,
            MovementType type,
            BigDecimal quantityDelta,
            String reason,
            Instant createdAt,
            String createdBy) {
        this.id = Objects.requireNonNull(id, "id");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
        this.itemName = Objects.requireNonNull(itemName, "itemName");
        this.unit = Objects.requireNonNull(unit, "unit");
        this.type = Objects.requireNonNull(type, "type");
        if (quantityDelta == null || quantityDelta.signum() == 0) {
            throw new IllegalArgumentException("Biến động tồn phải khác 0.");
        }
        this.quantityDelta = quantityDelta.stripTrailingZeros();
        if (reason != null && reason.trim().length() > Item.NOTE_MAX) {
            throw new IllegalArgumentException("Lý do tối đa 200 ký tự.");
        }
        this.reason = reason == null || reason.isBlank() ? null : reason.trim();
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.createdBy = Objects.requireNonNull(createdBy, "createdBy");
    }

    public String getId() {
        return id;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public ItemUnit getUnit() {
        return unit;
    }

    public MovementType getType() {
        return type;
    }

    public BigDecimal getQuantityDelta() {
        return quantityDelta;
    }

    public String getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}
